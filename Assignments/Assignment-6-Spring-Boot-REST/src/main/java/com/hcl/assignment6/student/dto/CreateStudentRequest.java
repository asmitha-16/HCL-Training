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
 * Request DTO for creating a new student record via POST.
 */
@Schema(description = "Payload for creating a new student record")
public record CreateStudentRequest(
        @Schema(description = "Unique student code (e.g., STU-101)", example = "STU-101")
        @NotBlank(message = "Student code is required")
        @Pattern(
                regexp = "^[A-Z]{2,5}-\\d{3,6}$",
                message = "Student code must match format like STU-001 (2-5 uppercase letters, hyphen, 3-6 digits)"
        )
        String studentCode,

        @Schema(description = "Full name of the student", example = "Priya Sundaram")
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 80, message = "Full name must be between 2 and 80 characters")
        String fullName,

        @Schema(description = "Unique university email address", example = "priya.sundaram@hcl.edu")
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Schema(description = "Academic department", example = "Computer Science")
        @NotBlank(message = "Department is required")
        @Size(min = 2, max = 50, message = "Department must be between 2 and 50 characters")
        String department,

        @Schema(description = "Year of enrollment (2020-2030)", example = "2025")
        @NotNull(message = "Enrollment year is required")
        @Min(value = 2020, message = "Enrollment year must be at least 2020")
        @Max(value = 2030, message = "Enrollment year must not exceed 2030")
        Integer enrollmentYear,

        @Schema(description = "Assessment marks (0-100)", example = "91")
        @NotNull(message = "Marks are required")
        @Min(value = 0, message = "Marks must be at least 0")
        @Max(value = 100, message = "Marks must not exceed 100")
        Integer marks,

        @Schema(description = "Optional status; defaults to ACTIVE when omitted", example = "ACTIVE")
        StudentStatus status
) {
}
