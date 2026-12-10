package com.college.analytics;

import com.college.analytics.model.Student;
import com.college.analytics.service.StudentAnalyticsService;
import com.college.analytics.util.ReportFormatter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;

/**
 * Entry point demonstrating the Student Performance Analytics and Management System.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Create an immutable seed list of 12 student records (minimum 10 required)
        List<Student> initialRecords = List.of(
                new Student("STU101", "Aarav Sharma", "CSE", 5, 92, 88, 95),
                new Student("STU102", "Diya Nair", "CSE", 5, 78, 82, 80),
                new Student("STU103", "Rohan Verma", "CSE", 3, 64, 70, 68),
                new Student("STU104", "Ananya Iyer", "ECE", 5, 89, 91, 86),
                new Student("STU105", "Karthik Reddy", "ECE", 3, 72, 68, 74),
                new Student("STU106", "Meera Krishnan", "ECE", 7, 95, 93, 96),
                new Student("STU107", "Vikram Patel", "IT", 5, 81, 79, 85),
                new Student("STU108", "Sneha Kulkarni", "IT", 3, 58, 62, 60),
                new Student("STU109", "Aditya Joshi", "IT", 7, 88, 84, 90),
                new Student("STU110", "Pooja Deshmukh", "MECH", 5, 76, 78, 75),
                new Student("STU111", "Siddharth Rao", "MECH", 3, 52, 55, 49),
                new Student("STU112", "Neha Gupta", "MECH", 7, 84, 80, 82)
        );

        StudentAnalyticsService service = new StudentAnalyticsService(initialRecords);

        // 2. Display all student details
        ReportFormatter.printSectionHeader("1. ALL STUDENT RECORDS (Total: " + service.getAllStudents().size() + ")");
        ReportFormatter.printStudentList(service.getAllStudents());

        // 3. Filter students scoring > 75% using Predicate and Streams
        Predicate<Student> scoredAbove75 = student -> student.getPercentage() > 75.0;
        List<Student> highScorers = service.filterStudents(scoredAbove75);
        ReportFormatter.printSectionHeader("2. STUDENTS SCORING ABOVE 75% (Predicate + Streams)");
        ReportFormatter.printStudentList(highScorers);

        // 4. Calculate average marks using mapToDouble() and average()
        ReportFormatter.printSectionHeader("3. CLASS AVERAGE MARKS (mapToDouble + average)");
        double avgTotal = service.calculateAverageTotalMarks().orElse(0.0);
        double avgPercentage = service.calculateAveragePercentage().orElse(0.0);
        System.out.printf("  Overall Average Total Marks : %.2f / 300.0%n", avgTotal);
        System.out.printf("  Overall Average Percentage  : %.2f%%%n", avgPercentage);

        // 5. Identify student with highest total marks & toppers list
        ReportFormatter.printSectionHeader("4. HIGHEST TOTAL MARKS & TOPPERS LIST");
        service.findHighestScoringStudent().ifPresentOrElse(
                topper -> System.out.println("  Top Scorer: " + topper),
                () -> System.out.println("  No student records available."));
        System.out.println("\n  Top 3 Students:");
        ReportFormatter.printStudentList(service.getToppers(3));

        // 6. Group students by department using Collectors.groupingBy()
        ReportFormatter.printSectionHeader("5. STUDENTS GROUPED BY DEPARTMENT (Collectors.groupingBy)");
        Map<String, List<Student>> byDepartment = service.groupByDepartment();
        ReportFormatter.printDepartmentGrouping(byDepartment);

        System.out.println("\n  Department-wise Average Percentage:");
        service.getDepartmentAveragePercentages()
                .forEach((dept, avg) -> System.out.printf("    %-6s -> %.2f%%%n", dept, avg));

        // 7. Sort students based on total marks using Comparator
        ReportFormatter.printSectionHeader("6. STUDENTS SORTED BY TOTAL MARKS (DESCENDING)");
        List<Student> sortedStudents = service.sortStudents(StudentAnalyticsService.BY_TOTAL_MARKS_DESC);
        ReportFormatter.printStudentList(sortedStudents);

        // 8. Use Optional to handle unavailable student records
        ReportFormatter.printSectionHeader("7. OPTIONAL LOOKUP HANDLING (Available vs Unavailable Records)");
        demonstrateOptionalLookup(service, "STU104");
        demonstrateOptionalLookup(service, "STU999");

        // 9. Asynchronous report generation using CompletableFuture
        ReportFormatter.printSectionHeader("8. ASYNCHRONOUS PERFORMANCE REPORT (CompletableFuture)");
        ExecutorService executor = Executors.newFixedThreadPool(4);
        try {
            System.out.println("  Submitting asynchronous report generation task from thread: "
                    + Thread.currentThread().getName());

            CompletableFuture<Void> reportTask = service.generatePerformanceReportAsync(executor)
                    .thenAccept(ReportFormatter::printPerformanceReport)
                    .exceptionally(ex -> {
                        System.err.println("  Failed to generate performance report: " + ex.getMessage());
                        return null;
                    });

            reportTask.join();
        } finally {
            executor.shutdown();
        }
    }

    private static void demonstrateOptionalLookup(StudentAnalyticsService service, String studentId) {
        Optional<Student> maybeStudent = service.findStudentById(studentId);
        maybeStudent.ifPresentOrElse(
                student -> System.out.println("  Found [" + studentId + "]: " + student),
                () -> System.out.println("  Lookup [" + studentId + "]: Student record is unavailable."));

        String summary = maybeStudent
                .map(s -> s.getName() + " (" + String.format("%.2f%%", s.getPercentage()) + ")")
                .orElse("Fallback: No record for ID " + studentId);
        System.out.println("    -> Summary via Optional.map/orElse: " + summary);
    }
}
