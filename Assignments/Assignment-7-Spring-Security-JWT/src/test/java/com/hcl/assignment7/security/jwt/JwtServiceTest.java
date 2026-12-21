package com.hcl.assignment7.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.assignment7.security.config.JwtProperties;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String TEST_SECRET = "unit-test-only-hmac-sha256-secret-key-32bytes!";
    private static final Instant BASE_TIME = Instant.parse("2026-12-21T04:00:00Z");

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JwtProperties properties = new JwtProperties(
            TEST_SECRET,
            "hcl-assignment7-auth",
            "hcl-campus-portal-api",
            900,
            30
    );

    @Test
    void generatesAndValidatesValidToken() {
        Clock clock = Clock.fixed(BASE_TIME, ZoneOffset.UTC);
        JwtService service = new JwtService(properties, objectMapper, clock);

        JwtService.IssuedToken issued = service.generateToken("student.test", List.of("ROLE_STUDENT"));
        JwtClaims claims = service.validateAndParse(issued.token());

        assertThat(claims.tokenId()).isNotBlank();
        assertThat(claims.subject()).isEqualTo("student.test");
        assertThat(claims.roles()).containsExactly("ROLE_STUDENT");
        assertThat(claims.issuer()).isEqualTo("hcl-assignment7-auth");
        assertThat(claims.audience()).isEqualTo("hcl-campus-portal-api");
        assertThat(claims.issuedAt()).isEqualTo(BASE_TIME.getEpochSecond());
        assertThat(claims.expiresAt()).isEqualTo(BASE_TIME.plusSeconds(900).getEpochSecond());
    }

    @Test
    void rejectsExpiredToken() {
        JwtService issuer = new JwtService(properties, objectMapper, Clock.fixed(BASE_TIME, ZoneOffset.UTC));
        JwtService verifier = new JwtService(
                properties, objectMapper, Clock.fixed(BASE_TIME.plusSeconds(931), ZoneOffset.UTC));

        String token = issuer.generateToken("student.test", List.of("ROLE_STUDENT")).token();

        assertThatThrownBy(() -> verifier.validateAndParse(token))
                .isInstanceOf(JwtValidationException.class)
                .hasMessageContaining("expired");
    }

    @Test
    void rejectsTamperedPayload() {
        JwtService service = new JwtService(properties, objectMapper, Clock.fixed(BASE_TIME, ZoneOffset.UTC));
        String token = service.generateToken("student.test", List.of("ROLE_STUDENT")).token();

        String[] parts = token.split("\\.");
        String forgedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(
                new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8)
                        .replace("ROLE_STUDENT", "ROLE_ADMIN")
                        .getBytes(StandardCharsets.UTF_8)
        );
        String tamperedToken = parts[0] + "." + forgedPayload + "." + parts[2];

        assertThatThrownBy(() -> service.validateAndParse(tamperedToken))
                .isInstanceOf(JwtValidationException.class)
                .hasMessageContaining("signature");
    }

    @Test
    void rejectsUnsignedAlgNoneToken() {
        JwtService service = new JwtService(properties, objectMapper, Clock.fixed(BASE_TIME, ZoneOffset.UTC));
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"none\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"admin.test\",\"roles\":[\"ROLE_ADMIN\"]}".getBytes(StandardCharsets.UTF_8));

        String forged = header + "." + payload + ".ignored";

        assertThatThrownBy(() -> service.validateAndParse(forged))
                .isInstanceOf(JwtValidationException.class)
                .hasMessageContaining("algorithm");
    }

    @Test
    void rejectsWrongAudienceOrIssuer() {
        JwtService issuer = new JwtService(properties, objectMapper, Clock.fixed(BASE_TIME, ZoneOffset.UTC));
        String token = issuer.generateToken("student.test", List.of("ROLE_STUDENT")).token();

        JwtProperties differentAudience = new JwtProperties(
                TEST_SECRET, "hcl-assignment7-auth", "other-api", 900, 30);
        JwtService verifier = new JwtService(differentAudience, objectMapper, Clock.fixed(BASE_TIME, ZoneOffset.UTC));

        assertThatThrownBy(() -> verifier.validateAndParse(token))
                .isInstanceOf(JwtValidationException.class)
                .hasMessageContaining("audience");

        JwtProperties differentIssuer = new JwtProperties(
                TEST_SECRET, "other-issuer", "hcl-campus-portal-api", 900, 30);
        JwtService wrongIssuerVerifier = new JwtService(
                differentIssuer, objectMapper, Clock.fixed(BASE_TIME, ZoneOffset.UTC));

        assertThatThrownBy(() -> wrongIssuerVerifier.validateAndParse(token))
                .isInstanceOf(JwtValidationException.class)
                .hasMessageContaining("issuer");
    }

    @Test
    void rejectsShortJwtSecretAtConfigurationConstruction() {
        assertThatThrownBy(() -> new JwtProperties("too-short", "iss", "aud", 900, 30))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("32 UTF-8 bytes");
    }
}
