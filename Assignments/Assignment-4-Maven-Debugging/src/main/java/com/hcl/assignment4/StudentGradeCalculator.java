package com.hcl.assignment4;

import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * Assignment 4: Maven, IDE, and Debugging.
 *
 * Uses Apache Commons Lang ({@link StringUtils}) for null-safe string normalization
 * and demonstrates the corrected average calculation logic.
 */
public class StudentGradeCalculator {

    public static void main(String[] args) {
        String rawName = "   Asmitha   B   ";
        String cleanName = normalizeStudentName(rawName);
        List<Integer> marks = List.of(85, 90, 78, 92);

        double average = calculateAverageMarks(marks);
        System.out.println("============================================================");
        System.out.println("  ASSIGNMENT 4: MAVEN GRADE CALCULATOR");
        System.out.println("============================================================");
        System.out.println("Raw Input Name  : \"" + rawName + "\"");
        System.out.println("Normalized Name : \"" + cleanName + "\"");
        System.out.println("Marks           : " + marks);
        System.out.printf("Average Marks   : %.2f%n", average);
    }

    /**
     * Normalizes whitespace in a student name using Apache Commons Lang.
     */
    public static String normalizeStudentName(String rawName) {
        if (StringUtils.isBlank(rawName)) {
            throw new IllegalArgumentException("Student name must not be null or blank.");
        }
        return StringUtils.normalizeSpace(rawName);
    }

    /**
     * Calculates the arithmetic mean of marks without integer-division truncation.
     */
    public static double calculateAverageMarks(List<Integer> marks) {
        if (marks == null || marks.isEmpty()) {
            throw new IllegalArgumentException("Marks list must not be null or empty.");
        }
        int sum = 0;
        for (int mark : marks) {
            if (mark < 0 || mark > 100) {
                throw new IllegalArgumentException("Mark out of range (0-100): " + mark);
            }
            sum += mark;
        }
        // Corrected: cast sum to double before dividing to prevent integer division truncation.
        return (double) sum / marks.size();
    }
}
