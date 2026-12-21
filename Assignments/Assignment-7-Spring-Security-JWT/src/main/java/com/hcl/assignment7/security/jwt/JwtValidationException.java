package com.hcl.assignment7.security.jwt;

/**
 * Raised when an incoming JWT fails structural, signature, claim, or time-window validation.
 */
public class JwtValidationException extends RuntimeException {

    public JwtValidationException(String message) {
        super(message);
    }

    public JwtValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
