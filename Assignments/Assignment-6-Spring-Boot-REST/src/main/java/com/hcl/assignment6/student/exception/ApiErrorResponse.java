package com.hcl.assignment6.student.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

/**
 * Standardized error payload returned by centralized @ControllerAdvice handlers.
 */
@Schema(description = "Standardized API error payload")
public record ApiErrorResponse(
        @Schema(description = "UTC timestamp when the error occurred")
        Instant timestamp,

        @Schema(description = "HTTP status code", example = "400")
        int status,

        @Schema(description = "HTTP reason phrase", example = "Bad Request")
        String error,

        @Schema(description = "Human-readable error summary", example = "Validation failed for one or more fields")
        String message,

        @Schema(description = "Request path that produced the error", example = "/api/v1/students")
        String path,

        @Schema(description = "Field-level validation errors, if applicable")
        Map<String, String> fieldErrors
) {
}
