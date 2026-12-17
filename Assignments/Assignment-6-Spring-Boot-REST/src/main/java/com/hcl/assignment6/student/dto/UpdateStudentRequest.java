package com.hcl.assignment6.student.dto;

import com.hcl.assignment6.student.entity.StudentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for full replacement of an existing student record via PUT.
 */
@Schema(description = "Payload for full update (replacement) of an existing student record")
public record UpdateStudentRequest(
        @Schema(description = "Unique student code", example = "STU-001")
        @NotBlank(message = "Student code is required")
        @Pattern(
                regexp = "^[A-Z]{2,5}-\\d{3,6}$",
                message = "Student code must match format like STU-001 (2-5 uppercase letters, hyphen, 3-6 digits)"
        )
        String studentCode,

        @Schema(description = "Full name of the student", example = "Aarav Sharma")
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 80, message = "Full name must be between 2 and 80 characters")
        String fullName,

        @Schema(description = "Unique university email address", example = "aarav.sharma@hcl.edu")
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Schema(description = "Academic department", example = "Data Science")
        @NotBlank(message = "Department is required")
        @Size(min = 2, max = 50, message = "Department must be between 2 and 50 characters")
        String department,

        @Schema(description = "Year of enrollment (2020-2030)", example = "2024")
        @NotNull(message = "Enrollment year is required")
        @Min(value = 2020, message = "Enrollment year must be at least 2020")
        @Max(value = 2030, message = "Enrollment year must not exceed 2030")
        Integer enrollmentYear,

        @Schema(description = "Assessment marks (0-100)", example = "95")
        @NotNull(message = "Marks are required")
        @Min(value = 0, message = "Marks must be at least 0")
        @Max(value = 100, message = "Marks must not exceed 100")
        Integer marks,

        @Schema(description = "Student lifecycle status", example = "ACTIVE")
        @NotNull(message = "Status is required for full update")
        StudentStatus status
) {
}
