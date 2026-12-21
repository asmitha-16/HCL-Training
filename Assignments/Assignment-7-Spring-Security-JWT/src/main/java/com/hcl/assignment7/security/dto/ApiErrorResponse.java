package com.hcl.assignment7.security.dto;

import java.time.Instant;

/**
 * Consistent JSON error format returned for security and validation failures.
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
