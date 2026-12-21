package com.hcl.assignment7.security.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.nio.charset.StandardCharsets;

/**
 * Externalized JWT settings validated at application startup.
 */
@Validated
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(
        @NotBlank @Size(min = 32, message = "JWT secret must be at least 32 characters (256 bits for HS256)")
        String secret,
        @NotBlank String issuer,
        @NotBlank String audience,
        @Min(60) long expirationSeconds,
        @Min(0) long clockSkewSeconds
) {
    public JwtProperties {
        if (secret != null && secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 UTF-8 bytes for HS256");
        }
    }
}
