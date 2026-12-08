package com.hcl.assignment3;

import java.util.List;

/**
 * Assignment 3: Student Record Application used to demonstrate Git branching,
 * feature merging, deliberate merge conflict resolution, and remote push/pull.
 */
public class StudentRecordApp {

    private static final String APP_BANNER = "Student Record Manager v1.2 (Feature + Resolved Conflict)";

    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student("STU-201", "Aarav Sharma", 88),
                new Student("STU-202", "Diya Nair", 46),
                new Student("STU-203", "Karthik Rajan", 74),
                new Student("STU-204", "Meera Krishnan", 91),
                new Student("STU-205", "Vikram Menon", 55)
        );

        System.out.println("=================================================================");
        System.out.println("  " + APP_BANNER);
        System.out.println("=================================================================");
        students.forEach(s -> System.out.printf("%-8s | %-18s | Marks: %3d | %s%n",
                s.studentId(), s.name(), s.marks(), s.status()));

        long passed = students.stream().filter(s -> s.marks() >= 50).count();
        System.out.println("-----------------------------------------------------------------");
        System.out.printf("Total: %d | Passed: %d | Failed: %d%n",
                students.size(), passed, students.size() - passed);
    }
}
