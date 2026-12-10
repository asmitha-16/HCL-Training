package com.college.analytics.util;

import com.college.analytics.model.DepartmentStats;
import com.college.analytics.model.PerformanceReport;
import com.college.analytics.model.Student;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Formats student records, analytics tables, and performance reports for console display.
 */
public final class ReportFormatter {

    private static final String LINE = "=".repeat(98);
    private static final String SUB_LINE = "-".repeat(98);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ReportFormatter() {
    }

    public static void printSectionHeader(String title) {
        System.out.println();
        System.out.println(LINE);
        System.out.println("  " + title);
        System.out.println(LINE);
    }

    public static void printStudentList(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("  (No student records found.)");
            return;
        }
        students.forEach(s -> System.out.println("  " + s));
    }

    public static void printDepartmentGrouping(Map<String, List<Student>> grouped) {
        grouped.forEach((dept, deptStudents) -> {
            System.out.printf("%n  [Department: %s | Count: %d]%n", dept, deptStudents.size());
            System.out.println("  " + SUB_LINE.substring(2));
            deptStudents.forEach(s -> System.out.println("    " + s));
        });
    }

    public static void printPerformanceReport(PerformanceReport report) {
        String header = """
                
                ==================================================================================================
                  COMPREHENSIVE PERFORMANCE REPORT (Generated via CompletableFuture)
                ==================================================================================================
                  Generated At     : %s
                  Worker Thread    : %s
                  Execution Time   : %d ms
                  Total Students   : %d
                  Class Avg Total  : %.2f / 300.0
                  Class Avg %%      : %.2f%%
                """.formatted(
                report.generatedAt().format(TIME_FMT),
                report.generatedByThread(),
                report.generationTimeMillis(),
                report.totalStudents(),
                report.overallAverageTotal(),
                report.overallAveragePercentage());

        System.out.print(header);

        report.overallTopper().ifPresentOrElse(
                topper -> System.out.printf("  Overall Topper   : %s (%s) - %.1f/300 (%.2f%%)%n",
                        topper.getName(), topper.getStudentId(), topper.getTotalMarks(), topper.getPercentage()),
                () -> System.out.println("  Overall Topper   : Unavailable"));

        System.out.println(SUB_LINE);
        System.out.println("  TOP 3 PERFORMERS:");
        List<Student> topThree = report.topThreeStudents();
        for (int i = 0; i < topThree.size(); i++) {
            Student s = topThree.get(i);
            System.out.printf("    #%d -> %-20s | %-4s | Total: %5.1f | %.2f%%%n",
                    i + 1, s.getName(), s.getDepartment(), s.getTotalMarks(), s.getPercentage());
        }

        System.out.println(SUB_LINE);
        System.out.printf("  HIGH SCORERS (> 75%%) : %d student(s)%n", report.highScorersAbove75().size());
        report.highScorersAbove75().forEach(s ->
                System.out.printf("    - %-20s (%s, %-4s): %.2f%%%n",
                        s.getName(), s.getStudentId(), s.getDepartment(), s.getPercentage()));

        System.out.println(SUB_LINE);
        System.out.println("  DEPARTMENT-WISE PERFORMANCE SUMMARY:");
        System.out.printf("  %-6s | %-5s | %-10s | %-8s | %-8s | %-8s | %-6s | %-20s%n",
                "Dept", "Count", "Avg Total", "Avg %", "Highest", "Lowest", ">75%", "Department Topper");
        System.out.println("  " + "-".repeat(94));

        report.departmentBreakdown().values().forEach(ReportFormatter::printDepartmentRow);
        System.out.println(LINE);
    }

    private static void printDepartmentRow(DepartmentStats stats) {
        String topperDisplay = stats.topper()
                .map(t -> String.format("%s (%.1f)", t.getName(), t.getTotalMarks()))
                .orElse("N/A");

        System.out.printf("  %-6s | %-5d | %10.2f | %7.2f%% | %8.1f | %8.1f | %-6d | %-20s%n",
                stats.department(),
                stats.studentCount(),
                stats.averageTotalMarks(),
                stats.averagePercentage(),
                stats.highestTotalMarks(),
                stats.lowestTotalMarks(),
                stats.highScorerCount(),
                topperDisplay);
    }
}
