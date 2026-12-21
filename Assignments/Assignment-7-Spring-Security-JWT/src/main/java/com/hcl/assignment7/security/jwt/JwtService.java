package com.hcl.assignment7.security.jwt;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.assignment7.security.config.JwtProperties;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Issues and verifies HMAC-SHA256 (HS256) JSON Web Tokens with strict algorithm pinning,
 * constant-time signature comparison, issuer/audience checks, and bounded clock skew.
 */
@Service
public class JwtService {

    private static final String HMAC_ALG = "HmacSHA256";
    private static final String EXPECTED_ALG = "HS256";
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final JwtProperties properties;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public JwtService(JwtProperties properties, ObjectMapper objectMapper, Clock clock) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public IssuedToken generateToken(String username, List<String> roles) {
        Instant now = Instant.now(clock);
        Instant expiresAt = now.plusSeconds(properties.expirationSeconds());
        String tokenId = UUID.randomUUID().toString();

        Map<String, Object> header = Map.of(
                "alg", EXPECTED_ALG,
                "typ", "JWT"
        );

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("jti", tokenId);
        payload.put("sub", username);
        payload.put("roles", roles);
        payload.put("iss", properties.issuer());
        payload.put("aud", properties.audience());
        payload.put("iat", now.getEpochSecond());
        payload.put("nbf", now.getEpochSecond());
        payload.put("exp", expiresAt.getEpochSecond());

        try {
            String signingInput = encodeJson(header) + "." + encodeJson(payload);
            String signature = sign(signingInput);
            return new IssuedToken(signingInput + "." + signature, expiresAt, properties.expirationSeconds());
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate JWT", ex);
        }
    }

    public JwtClaims validateAndParse(String token) {
        if (token == null || token.isBlank()) {
            throw new JwtValidationException("Missing JWT token");
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3 || parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()) {
            throw new JwtValidationException("JWT must contain non-empty header, payload, and signature segments");
        }

        try {
            Map<String, Object> header = decodeJson(parts[0]);
            Object alg = header.get("alg");
            if (!EXPECTED_ALG.equals(alg)) {
                throw new JwtValidationException("Unsupported JWT algorithm");
            }

            // Constant-time comparison defends against timing side-channel attacks on HMAC signatures
            String expectedSignature = sign(parts[0] + "." + parts[1]);
            boolean validSignature = MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8)
            );
            if (!validSignature) {
                throw new JwtValidationException("Invalid JWT signature");
            }

            Map<String, Object> payload = decodeJson(parts[1]);
            String tokenId = asNonBlankString(payload.get("jti"), "jti");
            String subject = asNonBlankString(payload.get("sub"), "sub");
            String issuer = asNonBlankString(payload.get("iss"), "iss");
            String audience = asNonBlankString(payload.get("aud"), "aud");
            long issuedAt = asLong(payload.get("iat"), "iat");
            long notBefore = asLong(payload.get("nbf"), "nbf");
            long expiresAt = asLong(payload.get("exp"), "exp");

            if (!properties.issuer().equals(issuer)) {
                throw new JwtValidationException("Invalid JWT issuer");
            }
            if (!properties.audience().equals(audience)) {
                throw new JwtValidationException("Invalid JWT audience");
            }

            long nowEpoch = Instant.now(clock).getEpochSecond();
            long skew = properties.clockSkewSeconds();
            if (nowEpoch + skew < notBefore) {
                throw new JwtValidationException("JWT is not yet valid");
            }
            if (nowEpoch - skew >= expiresAt) {
                throw new JwtValidationException("JWT has expired");
            }

            List<String> roles = extractRoles(payload.get("roles"));
            return new JwtClaims(tokenId, subject, roles, issuer, audience, issuedAt, notBefore, expiresAt);
        } catch (JwtValidationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new JwtValidationException("Malformed JWT", ex);
        }
    }

    private String encodeJson(Map<String, Object> value) throws Exception {
        byte[] jsonBytes = objectMapper.writeValueAsBytes(value);
        return URL_ENCODER.encodeToString(jsonBytes);
    }

    private Map<String, Object> decodeJson(String base64UrlSegment) throws Exception {
        byte[] jsonBytes = URL_DECODER.decode(base64UrlSegment);
        return objectMapper.readValue(jsonBytes, new TypeReference<>() {
        });
    }

    private String sign(String signingInput) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALG);
        SecretKeySpec keySpec = new SecretKeySpec(
                properties.secret().getBytes(StandardCharsets.UTF_8),
                HMAC_ALG
        );
        mac.init(keySpec);
        byte[] signatureBytes = mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
        return URL_ENCODER.encodeToString(signatureBytes);
    }

    private String asNonBlankString(Object value, String claimName) {
        if (value instanceof String str && !str.isBlank()) {
            return str;
        }
        throw new JwtValidationException("Missing or blank claim: " + claimName);
    }

    private long asLong(Object value, String claimName) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        throw new JwtValidationException("Missing or invalid numeric claim: " + claimName);
    }

    private List<String> extractRoles(Object rolesObj) {
        if (rolesObj instanceof List<?> rawList) {
            return rawList.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .filter(role -> !role.isBlank())
                    .toList();
        }
        return List.of();
    }

    public record IssuedToken(String token, Instant expiresAt, long expiresInSeconds) {
    }
}
