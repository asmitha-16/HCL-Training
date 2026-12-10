package com.college.analytics.model;

import java.util.List;
import java.util.Objects;

/**
 * Represents an immutable student academic record with marks in three subjects.
 */
public final class Student {

    public static final int SUBJECT_COUNT = 3;
    public static final double MAX_MARKS_PER_SUBJECT = 100.0;
    public static final double MAX_TOTAL_MARKS = SUBJECT_COUNT * MAX_MARKS_PER_SUBJECT;

    private final String studentId;
    private final String name;
    private final String department;
    private final int semester;
    private final double subject1Marks;
    private final double subject2Marks;
    private final double subject3Marks;

    public Student(
            String studentId,
            String name,
            String department,
            int semester,
            double subject1Marks,
            double subject2Marks,
            double subject3Marks) {
        this.studentId = requireNonBlank(studentId, "Student ID");
        this.name = requireNonBlank(name, "Student Name");
        this.department = requireNonBlank(department, "Department");
        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException("Semester must be between 1 and 8, got: " + semester);
        }
        this.semester = semester;
        this.subject1Marks = validateMarks(subject1Marks, "Subject 1");
        this.subject2Marks = validateMarks(subject2Marks, "Subject 2");
        this.subject3Marks = validateMarks(subject3Marks, "Subject 3");
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank.");
        }
        return value.trim();
    }

    private static double validateMarks(double marks, String subjectLabel) {
        if (Double.isNaN(marks) || marks < 0.0 || marks > MAX_MARKS_PER_SUBJECT) {
            throw new IllegalArgumentException(
                    subjectLabel + " marks must be between 0 and " + MAX_MARKS_PER_SUBJECT + ", got: " + marks);
        }
        return marks;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    public double getSubject1Marks() {
        return subject1Marks;
    }

    public double getSubject2Marks() {
        return subject2Marks;
    }

    public double getSubject3Marks() {
        return subject3Marks;
    }

    /**
     * Returns an unmodifiable list of the three subject marks.
     */
    public List<Double> getMarksList() {
        return List.of(subject1Marks, subject2Marks, subject3Marks);
    }

    public double getTotalMarks() {
        return subject1Marks + subject2Marks + subject3Marks;
    }

    public double getAverageSubjectMarks() {
        return getTotalMarks() / SUBJECT_COUNT;
    }

    public double getPercentage() {
        return (getTotalMarks() / MAX_TOTAL_MARKS) * 100.0;
    }

    public String getGrade() {
        int pctBand = (int) (getPercentage() / 10);
        return switch (pctBand) {
            case 10, 9 -> "O (Outstanding)";
            case 8 -> "A+ (Excellent)";
            case 7 -> "A (Very Good)";
            case 6 -> "B+ (Good)";
            case 5 -> "B (Average)";
            case 4 -> "C (Pass)";
            default -> "F (Needs Improvement)";
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student other)) return false;
        return Objects.equals(studentId, other.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    @Override
    public String toString() {
        return String.format(
                "%-7s | %-20s | %-6s | Sem %d | Marks: [%5.1f, %5.1f, %5.1f] | Total: %6.1f/300 | %6.2f%% | %s",
                studentId,
                name,
                department,
                semester,
                subject1Marks,
                subject2Marks,
                subject3Marks,
                getTotalMarks(),
                getPercentage(),
                getGrade());
    }
}
