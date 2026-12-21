package com.hcl.assignment7.security.dto;

import java.time.Instant;
import java.util.List;

/**
 * Response returned after successful authentication with a signed Bearer JWT.
 */
public record LoginResponse(
        String tokenType,
        String accessToken,
        long expiresInSeconds,
        Instant expiresAt,
        String username,
        List<String> roles
) {
}
