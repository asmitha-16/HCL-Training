package com.hcl.assignment7.security.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Login request payload using test credentials only.
 */
public record LoginRequest(
        @NotBlank(message = "Username is required") String username,
        @NotBlank(message = "Password is required") String password
) {
}
