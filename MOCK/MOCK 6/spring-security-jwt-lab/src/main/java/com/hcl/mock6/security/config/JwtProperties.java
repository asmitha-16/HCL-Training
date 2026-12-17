package com.hcl.mock6.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Externalized JWT signing and validation settings.
 */
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(
        String secret,
        String issuer,
        String audience,
        long expirationSeconds
) {
}
