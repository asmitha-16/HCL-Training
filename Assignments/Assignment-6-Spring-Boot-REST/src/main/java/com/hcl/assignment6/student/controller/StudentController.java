package com.hcl.assignment6.student.controller;

import com.hcl.assignment6.student.dto.CreateStudentRequest;
import com.hcl.assignment6.student.dto.PatchStudentRequest;
import com.hcl.assignment6.student.dto.StudentResponse;
import com.hcl.assignment6.student.dto.UpdateStudentRequest;
import com.hcl.assignment6.student.entity.StudentStatus;
import com.hcl.assignment6.student.exception.ApiErrorResponse;
import com.hcl.assignment6.student.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST controller exposing CRUD and search endpoints for student records.
 */
@RestController
@RequestMapping("/api/v1/students")
@Validated
@Tag(name = "Students", description = "Operations for managing student records")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @Operation(
            summary = "List or filter student records",
            description = "Retrieves all students, optionally filtered by department, lifecycle status, minimum marks, or search keyword."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Students retrieved successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = StudentResponse.class)))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid filter parameter",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public ResponseEntity<List<StudentResponse>> getAllStudents(
            @Parameter(description = "Filter by exact department name (case-insensitive)", example = "Computer Science")
            @RequestParam(required = false) String department,
            @Parameter(description = "Filter by lifecycle status", example = "ACTIVE")
            @RequestParam(required = false) StudentStatus status,
            @Parameter(description = "Filter by minimum marks (0-100)", example = "80")
            @RequestParam(required = false)
            @Min(value = 0, message = "minMarks must be at least 0")
            @Max(value = 100, message = "minMarks must not exceed 100") Integer minMarks,
            @Parameter(description = "Search keyword matched against studentCode, fullName, or email", example = "Aarav")
            @RequestParam(required = false) String keyword
    ) {
        return ResponseEntity.ok(studentService.getAllStudents(department, status, minMarks, keyword));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student by database ID", description = "Fetches a single student record by its numeric identifier.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Student found",
                    content = @Content(schema = @Schema(implementation = StudentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid ID format or value",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public ResponseEntity<StudentResponse> getStudentById(
            @Parameter(description = "Numeric database ID of the student", example = "1")
            @PathVariable @Min(value = 1, message = "Student ID must be at least 1") Long id
    ) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @GetMapping("/code/{studentCode}")
    @Operation(summary = "Get a student by student code", description = "Fetches a single student record by its unique student code (case-insensitive).")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Student found",
                    content = @Content(schema = @Schema(implementation = StudentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Blank student code",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public ResponseEntity<StudentResponse> getStudentByCode(
            @Parameter(description = "Unique student code", example = "STU-001")
            @PathVariable @NotBlank(message = "Student code must not be blank") String studentCode
    ) {
        return ResponseEntity.ok(studentService.getStudentByCode(studentCode));
    }

    @PostMapping
    @Operation(summary = "Create a new student record", description = "Validates and persists a new student record, returning 201 Created with Location header.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Student created successfully",
                    headers = @Header(name = "Location", description = "URI of the newly created student resource", schema = @Schema(type = "string")),
                    content = @Content(schema = @Schema(implementation = StudentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bean Validation failure or malformed JSON payload",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Duplicate studentCode or email",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        StudentResponse created = studentService.createStudent(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Fully replace an existing student record", description = "Validates all required fields and replaces the full state of the student record.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Student updated successfully",
                    content = @Content(schema = @Schema(implementation = StudentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error or invalid ID",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Updated studentCode or email belongs to another student",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public ResponseEntity<StudentResponse> updateStudent(
            @Parameter(description = "Numeric database ID of the student", example = "1")
            @PathVariable @Min(value = 1, message = "Student ID must be at least 1") Long id,
            @Valid @RequestBody UpdateStudentRequest request
    ) {
        return ResponseEntity.ok(studentService.updateStudent(id, request));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a student record", description = "Updates only the non-null fields provided in the request payload.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Student partially updated",
                    content = @Content(schema = @Schema(implementation = StudentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error, empty PATCH payload, or invalid ID",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Updated email belongs to another student",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public ResponseEntity<StudentResponse> patchStudent(
            @Parameter(description = "Numeric database ID of the student", example = "1")
            @PathVariable @Min(value = 1, message = "Student ID must be at least 1") Long id,
            @Valid @RequestBody PatchStudentRequest request
    ) {
        return ResponseEntity.ok(studentService.patchStudent(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student record", description = "Deletes the student record matching the given ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Student deleted successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid ID",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public ResponseEntity<Void> deleteStudent(
            @Parameter(description = "Numeric database ID of the student", example = "1")
            @PathVariable @Min(value = 1, message = "Student ID must be at least 1") Long id
    ) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
