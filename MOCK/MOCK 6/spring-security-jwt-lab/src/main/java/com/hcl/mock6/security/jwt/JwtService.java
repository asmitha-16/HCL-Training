package com.hcl.mock6.security.jwt;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.mock6.security.config.JwtProperties;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Issues, validates, and inspects HMAC-SHA256 JSON Web Tokens without logging sensitive token values.
 */
@Service
public class JwtService {

    private static final String HMAC_ALG = "HmacSHA256";
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final JwtProperties properties;
    private final ObjectMapper objectMapper;

    public JwtService(JwtProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public String generateToken(String username, List<String> roles) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(properties.expirationSeconds());

        Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", username);
        payload.put("roles", roles);
        payload.put("iss", properties.issuer());
        payload.put("aud", properties.audience());
        payload.put("iat", now.getEpochSecond());
        payload.put("exp", expiresAt.getEpochSecond());

        try {
            String encodedHeader = encodeJson(header);
            String encodedPayload = encodeJson(payload);
            String signingInput = encodedHeader + "." + encodedPayload;
            String signature = sign(signingInput);
            return signingInput + "." + signature;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate JWT", ex);
        }
    }

    public JwtClaims validateAndParse(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Missing token");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("JWT must contain header, payload, and signature");
        }

        try {
            Map<String, Object> header = decodeJson(parts[0]);
            if (!"HS256".equals(header.get("alg"))) {
                throw new IllegalArgumentException("Unsupported JWT algorithm");
            }

            String expectedSignature = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                throw new IllegalArgumentException("Invalid JWT signature");
            }

            Map<String, Object> payload = decodeJson(parts[1]);
            String issuer = asString(payload.get("iss"));
            String audience = asString(payload.get("aud"));
            String subject = asString(payload.get("sub"));
            long expEpoch = asLong(payload.get("exp"));
            long iatEpoch = asLong(payload.get("iat"));

            if (!properties.issuer().equals(issuer)) {
                throw new IllegalArgumentException("Invalid JWT issuer");
            }
            if (!properties.audience().equals(audience)) {
                throw new IllegalArgumentException("Invalid JWT audience");
            }
            if (subject == null || subject.isBlank()) {
                throw new IllegalArgumentException("Missing JWT subject");
            }
            if (Instant.now().getEpochSecond() >= expEpoch) {
                throw new IllegalArgumentException("JWT expired");
            }

            List<String> roles = extractRoles(payload.get("roles"));
            return new JwtClaims(subject, roles, issuer, audience, iatEpoch, expEpoch);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Malformed JWT", ex);
        }
    }

    /**
     * Decodes Base64URL header and payload segments for classroom inspection without trusting the signature.
     */
    public InspectedJwt inspectPartsWithoutSecret(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Token must have 3 dot-separated segments");
        }
        String headerJson = new String(URL_DECODER.decode(parts[0]), StandardCharsets.UTF_8);
        String payloadJson = new String(URL_DECODER.decode(parts[1]), StandardCharsets.UTF_8);
        return new InspectedJwt(headerJson, payloadJson, parts[2]);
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
                properties.secret().getBytes(StandardCharsets.UTF_8), HMAC_ALG);
        mac.init(keySpec);
        byte[] signatureBytes = mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
        return URL_ENCODER.encodeToString(signatureBytes);
    }

    private String asString(Object value) {
        return value != null ? value.toString() : null;
    }

    private long asLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        throw new IllegalArgumentException("Missing numeric timestamp claim");
    }

    private List<String> extractRoles(Object rolesObj) {
        if (rolesObj instanceof List<?> rawList) {
            return rawList.stream().map(String::valueOf).toList();
        }
        return List.of();
    }

    public record JwtClaims(
            String subject,
            List<String> roles,
            String issuer,
            String audience,
            long issuedAt,
            long expiresAt
    ) {
    }

    public record InspectedJwt(
            String headerJson,
            String payloadJson,
            String signatureSegment
    ) {
    }
}
