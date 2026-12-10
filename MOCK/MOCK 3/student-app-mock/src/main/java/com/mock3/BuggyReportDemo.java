package com.mock3;

import java.util.List;

/**
 * Debugging exercise class:
 * Set a breakpoint on generateStudentSummary, step into calculateAverage,
 * and inspect why an empty list triggers an exception.
 */
public class BuggyReportDemo {

    public static void main(String[] args) {
        BuggyReportDemo demo = new BuggyReportDemo();
        System.out.println(demo.generateStudentSummary("Asha", List.of(82, 74, 91)));

        // Uncomment the line below when practicing breakpoint debugging:
        // System.out.println(demo.generateStudentSummary("Bala", List.of()));
    }

    public String generateStudentSummary(String name, List<Integer> marks) {
        StudentMarksService service = new StudentMarksService();
        String cleanName = service.normalizeName(name);
        double avg = service.calculateAverage(marks);
        return String.format("%s -> average: %.2f", cleanName, avg);
    }
}
