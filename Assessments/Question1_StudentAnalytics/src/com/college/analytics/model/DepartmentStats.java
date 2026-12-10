package com.college.analytics.model;

import java.util.List;
import java.util.Optional;

/**
 * Immutable summary statistics for a single academic department.
 */
public record DepartmentStats(
        String department,
        int studentCount,
        double averageTotalMarks,
        double averagePercentage,
        double highestTotalMarks,
        double lowestTotalMarks,
        long highScorerCount,
        Optional<Student> topper,
        List<Student> students) {

    public DepartmentStats {
        students = List.copyOf(students);
    }
}
