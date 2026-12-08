package com.hcl.assignment2;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Assignment 2: Modern Java (8-21)
 *
 * Demonstrates:
 * 1. Stream pipelines for pass count, highest mark, and average mark.
 * 2. Optional for null-safe student lookup by ID.
 * 3. Java Text Blocks and switch expressions for grade mapping and reporting.
 */
public class StudentAnalyticsApp {

    private static final int PASS_THRESHOLD = 50;

    public static void main(String[] args) {
        List<Student> students = createSampleStudents();

        // 1. Stream pipeline metrics
        long passedCount = students.stream()
                .filter(s -> s.marks() >= PASS_THRESHOLD)
                .count();

        int highestMark = students.stream()
                .mapToInt(Student::marks)
                .max()
                .orElse(0);

        double averageMark = students.stream()
                .mapToInt(Student::marks)
                .average()
                .orElse(0.0);

        String topScorerLabel = students.stream()
                .max(Comparator.comparingInt(Student::marks))
                .map(s -> s.name() + " (" + s.studentId() + ", " + s.marks() + ")")
                .orElse("N/A");

        // 2. Safe Optional searches (hit + miss)
        String foundStudentResult = formatSearchResult("STU-104", findStudentById(students, "STU-104"));
        String missingStudentResult = formatSearchResult("STU-999", findStudentById(students, "STU-999"));

        // 3. Switch expression mapping marks -> grades inside a Stream
        String studentGradeRows = students.stream()
                .map(s -> String.format("  %-8s | %-18s | %3d   | %s",
                        s.studentId(), s.name(), s.marks(), mapMarksToGrade(s.marks())))
                .collect(Collectors.joining(System.lineSeparator()));

        // 4. Text-block formatted report
        String report = """
                ========================================================================
                  ASSIGNMENT 2: MODERN JAVA (8-21) - STUDENT ANALYTICS REPORT
                ========================================================================
                Summary Statistics (Stream Pipeline)
                ------------------------------------------------------------------------
                  Total Students   : %d
                  Passed (>= %d)   : %d
                  Highest Mark     : %d
                  Average Mark     : %.2f
                  Top Scorer       : %s

                Student Grade Breakdown (Switch Expression)
                ------------------------------------------------------------------------
                  ID       | Name               | Marks | Grade
                  ---------+--------------------+-------+-------------------------
                %s

                Optional Search Results
                ------------------------------------------------------------------------
                  %s
                  %s
                ========================================================================
                """.formatted(
                students.size(),
                PASS_THRESHOLD,
                passedCount,
                highestMark,
                averageMark,
                topScorerLabel,
                studentGradeRows,
                foundStudentResult,
                missingStudentResult
        );

        System.out.print(report);
    }

    /**
     * Safely searches for a student by ID (case-insensitive).
     *
     * @param students  collection to search
     * @param studentId target student ID
     * @return an {@link Optional} containing the matching student, or empty if not found
     */
    static Optional<Student> findStudentById(List<Student> students, String studentId) {
        if (studentId == null || studentId.isBlank()) {
            return Optional.empty();
        }
        String normalizedId = studentId.strip();
        return students.stream()
                .filter(s -> s.studentId().equalsIgnoreCase(normalizedId))
                .findFirst();
    }

    /**
     * Maps numeric marks (0-100) to a letter grade using a Java switch expression.
     */
    static String mapMarksToGrade(int marks) {
        return switch (marks / 10) {
            case 10, 9 -> "A+ (Outstanding)";
            case 8 -> "A  (Distinction)";
            case 7 -> "B+ (First Class)";
            case 6 -> "B  (Second Class)";
            case 5 -> "C  (Pass)";
            default -> "F  (Fail)";
        };
    }

    private static String formatSearchResult(String queryId, Optional<Student> result) {
        return result
                .map(s -> String.format("Lookup %-8s -> FOUND: %s (%d marks, Grade: %s)",
                        queryId, s.name(), s.marks(), mapMarksToGrade(s.marks())))
                .orElse(String.format("Lookup %-8s -> NOT FOUND: No student record matches ID '%s'.",
                        queryId, queryId));
    }

    static List<Student> createSampleStudents() {
        return List.of(
                new Student("STU-101", "Aarav Sharma", 92),
                new Student("STU-102", "Diya Nair", 48),
                new Student("STU-103", "Karthik Rajan", 50),
                new Student("STU-104", "Meera Krishnan", 76),
                new Student("STU-105", "Rohan Verma", 35),
                new Student("STU-106", "Sneha Iyer", 84),
                new Student("STU-107", "Vikram Menon", 49),
                new Student("STU-108", "Ananya Gupta", 61),
                new Student("STU-109", "Pranav Patel", 95),
                new Student("STU-110", "Kavya Reddy", 53),
                new Student("STU-111", "Siddharth Das", 67),
                new Student("STU-112", "Nithya Balaji", 42)
        );
    }
}
