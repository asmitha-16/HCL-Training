package com.hcl.assignment7.security.jwt;

import java.util.List;

/**
 * Verified JWT claims extracted only after signature, algorithm, issuer, audience, and time checks succeed.
 */
public record JwtClaims(
        String tokenId,
        String subject,
        List<String> roles,
        String issuer,
        String audience,
        long issuedAt,
        long notBefore,
        long expiresAt
) {
}
