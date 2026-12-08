package com.hcl.assignment1;

/**
 * Immutable record representing a student and their assessment marks.
 *
 * @param studentId unique student identifier (non-blank)
 * @param name      full name of the student (non-blank)
 * @param marks     score obtained in the range 0 to 100
 */
public record Student(String studentId, String name, int marks) {

    public Student {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID must not be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be null or blank.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100, got: " + marks);
        }
        studentId = studentId.strip();
        name = name.strip();
    }
}
