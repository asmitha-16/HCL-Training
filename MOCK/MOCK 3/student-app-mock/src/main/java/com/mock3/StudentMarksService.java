package com.mock3;

import java.util.List;
import java.util.Objects;

/**
 * Service for normalizing student names, filtering passing marks,
 * and computing average marks.
 */
public class StudentMarksService {

    public static final int PASS_MARK = 50;

    /**
     * Normalizes a student name by trimming whitespace and collapsing blank inputs.
     */
    public String normalizeName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            return "Unknown";
        }
        return rawName.trim();
    }

    /**
     * Counts how many marks meet or exceed the passing threshold (50).
     */
    public long countPassed(List<Integer> marks) {
        Objects.requireNonNull(marks, "Marks list must not be null");
        return marks.stream()
                .filter(Objects::nonNull)
                .filter(mark -> mark >= PASS_MARK)
                .count();
    }

    /**
     * Calculates the arithmetic average of marks.
     * Throws IllegalArgumentException if marks is null or empty.
     */
    public double calculateAverage(List<Integer> marks) {
        if (marks == null || marks.isEmpty()) {
            throw new IllegalArgumentException("Marks list must not be null or empty");
        }
        int sum = 0;
        for (Integer mark : marks) {
            if (mark == null || mark < 0 || mark > 100) {
                throw new IllegalArgumentException("Invalid mark value: " + mark);
            }
            sum += mark;
        }
        return (double) sum / marks.size();
    }

    public static void main(String[] args) {
        StudentMarksService service = new StudentMarksService();
        List<Integer> sampleMarks = List.of(42, 67, 81, 49, 90);
        System.out.println("Student: " + service.normalizeName("  Asha  "));
        System.out.println("Passed count: " + service.countPassed(sampleMarks));
        System.out.printf("Average mark: %.2f%n", service.calculateAverage(sampleMarks));
    }
}
