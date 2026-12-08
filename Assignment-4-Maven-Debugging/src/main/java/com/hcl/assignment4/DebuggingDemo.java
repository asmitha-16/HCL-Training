package com.hcl.assignment4;

import java.util.List;

/**
 * Companion debugging demonstration reproducing:
 * 1. A logical defect (integer division truncation in average calculation).
 * 2. A stack trace from accessing a null student record reference.
 */
public class DebuggingDemo {

    public static void main(String[] args) {
        List<Integer> sampleMarks = List.of(85, 90);

        System.out.println("--- 1. Logical Defect Demonstration ---");
        double buggyAvg = buggyCalculateAverage(sampleMarks);
        double fixedAvg = StudentGradeCalculator.calculateAverageMarks(sampleMarks);
        System.out.printf("Marks: %s | Buggy Result: %.2f | Fixed Result: %.2f%n",
                sampleMarks, buggyAvg, fixedAvg);

        System.out.println();
        System.out.println("--- 2. Self-Created Stack Trace Inspection ---");
        try {
            printUpperCaseStudentName(null);
        } catch (NullPointerException ex) {
            ex.printStackTrace(System.out);
        }
    }

    /**
     * Intentional logical defect: sum / marks.size() performs integer division
     * before widening to double, turning 175 / 2 = 87.5 into 87.0.
     */
    static double buggyCalculateAverage(List<Integer> marks) {
        int sum = 0;
        for (int i = 0; i < marks.size(); i++) {
            sum += marks.get(i);
        }
        return sum / marks.size();
    }

    static void printUpperCaseStudentName(String studentName) {
        // Intentional dereference without null guard to produce an inspectable stack trace
        System.out.println(studentName.trim().toUpperCase());
    }
}
