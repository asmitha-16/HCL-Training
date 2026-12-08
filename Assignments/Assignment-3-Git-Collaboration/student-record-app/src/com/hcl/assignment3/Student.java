package com.hcl.assignment3;

/**
 * Student record used in Assignment 3 (Git Fundamentals & Collaboration).
 *
 * @param studentId unique student ID
 * @param name      student full name
 * @param marks     assessment marks (0-100)
 */
public record Student(String studentId, String name, int marks) {

    public Student {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID cannot be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be blank.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
    }

    public String status() {
        return marks >= 50 ? "PASS" : "FAIL";
    }
}
