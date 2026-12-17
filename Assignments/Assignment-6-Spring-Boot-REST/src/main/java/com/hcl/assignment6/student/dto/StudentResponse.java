package com.hcl.assignment6.student.dto;

import com.hcl.assignment6.student.entity.StudentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * Response DTO returned by student API endpoints.
 */
@Schema(description = "Student record representation returned by the API")
public record StudentResponse(
        @Schema(description = "Database identifier", example = "1")
        Long id,

        @Schema(description = "Unique student code", example = "STU-001")
        String studentCode,

        @Schema(description = "Full name of the student", example = "Aarav Sharma")
        String fullName,

        @Schema(description = "University email address", example = "aarav.sharma@hcl.edu")
        String email,

        @Schema(description = "Academic department", example = "Computer Science")
        String department,

        @Schema(description = "Enrollment year", example = "2024")
        Integer enrollmentYear,

        @Schema(description = "Assessment marks (0-100)", example = "88")
        Integer marks,

        @Schema(description = "Computed letter grade based on marks", example = "A")
        String grade,

        @Schema(description = "Student lifecycle status", example = "ACTIVE")
        StudentStatus status,

        @Schema(description = "Record creation timestamp (UTC)")
        Instant createdAt,

        @Schema(description = "Record last-updated timestamp (UTC)")
        Instant updatedAt
) {
}
