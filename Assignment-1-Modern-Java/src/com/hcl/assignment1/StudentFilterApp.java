package com.hcl.assignment1;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Assignment 1: Student Filtering & Functional Interfaces.
 *
 * Demonstrates storing Student records in a collection and processing them
 * using Predicate, Function, and Consumer.
 */
public class StudentFilterApp {

    private static final int PASS_THRESHOLD = 50;

    public static void main(String[] args) {
        List<Student> students = createSampleStudents();

        Predicate<Student> scoredFiftyOrAbove = student -> student.marks() >= PASS_THRESHOLD;

        Function<Student, String> toDisplayString = student -> String.format(
                "%-8s | %-20s | Marks: %3d | Status: %s",
                student.studentId(),
                student.name(),
                student.marks(),
                student.marks() >= 75 ? "PASS (Distinction)" : "PASS"
        );

        Consumer<String> printLine = System.out::println;

        printBanner("ASSIGNMENT 1: STUDENT FILTERING & FUNCTIONAL INTERFACES");
        System.out.println("Total students in collection : " + students.size());
        System.out.println("Filter condition (Predicate) : marks >= " + PASS_THRESHOLD);
        System.out.println();

        System.out.println("--- All Students ---");
        students.stream()
                .map(s -> String.format("%-8s | %-20s | Marks: %3d", s.studentId(), s.name(), s.marks()))
                .forEach(printLine);

        System.out.println();
        System.out.println("--- Students Scoring 50 or Above (Predicate -> Function -> Consumer) ---");
        List<String> qualifyingDisplays = students.stream()
                .filter(scoredFiftyOrAbove)
                .map(toDisplayString)
                .toList();

        qualifyingDisplays.forEach(printLine);

        System.out.println();
        System.out.printf("Summary: %d out of %d students scored %d or above.%n",
                qualifyingDisplays.size(), students.size(), PASS_THRESHOLD);
    }

    /**
     * Creates an immutable collection of 12 sample students, including boundary marks (49 and 50).
     *
     * @return list of {@link Student} records
     */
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

    private static void printBanner(String title) {
        String divider = "=".repeat(72);
        System.out.println(divider);
        System.out.println("  " + title);
        System.out.println(divider);
    }
}
