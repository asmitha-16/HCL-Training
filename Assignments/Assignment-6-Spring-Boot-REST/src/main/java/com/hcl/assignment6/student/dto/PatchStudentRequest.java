package com.hcl.assignment6.student.dto;

import com.hcl.assignment6.student.entity.StudentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for partial update of a student record via PATCH.
 * Null fields are ignored; non-null fields are validated against domain rules.
 */
@Schema(description = "Payload for partial update of a student record (only provided fields are updated)")
public record PatchStudentRequest(
        @Schema(description = "Updated full name (optional)", example = "Aarav K. Sharma", nullable = true)
        @Pattern(regexp = ".*\\S.*", message = "Full name must not be blank when provided")
        @Size(min = 2, max = 80, message = "Full name must be between 2 and 80 characters")
        String fullName,

        @Schema(description = "Updated email address (optional)", example = "aarav.k@hcl.edu", nullable = true)
        @Pattern(regexp = ".*\\S.*", message = "Email must not be blank when provided")
        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Schema(description = "Updated academic department (optional)", example = "Artificial Intelligence", nullable = true)
        @Pattern(regexp = ".*\\S.*", message = "Department must not be blank when provided")
        @Size(min = 2, max = 50, message = "Department must be between 2 and 50 characters")
        String department,

        @Schema(description = "Updated enrollment year (optional, 2020-2030)", example = "2025", nullable = true)
        @Min(value = 2020, message = "Enrollment year must be at least 2020")
        @Max(value = 2030, message = "Enrollment year must not exceed 2030")
        Integer enrollmentYear,

        @Schema(description = "Updated marks (optional, 0-100)", example = "96", nullable = true)
        @Min(value = 0, message = "Marks must be at least 0")
        @Max(value = 100, message = "Marks must not exceed 100")
        Integer marks,

        @Schema(description = "Updated student status (optional)", example = "GRADUATED", nullable = true)
        StudentStatus status
) {
    public boolean hasNoUpdates() {
        return fullName == null
                && email == null
                && department == null
                && enrollmentYear == null
                && marks == null
                && status == null;
    }
}
