package com.college.analytics.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Immutable performance report generated asynchronously for the institution.
 */
public record PerformanceReport(
        LocalDateTime generatedAt,
        String generatedByThread,
        long generationTimeMillis,
        int totalStudents,
        double overallAverageTotal,
        double overallAveragePercentage,
        Optional<Student> overallTopper,
        List<Student> topThreeStudents,
        List<Student> highScorersAbove75,
        Map<String, DepartmentStats> departmentBreakdown) {

    public PerformanceReport {
        topThreeStudents = List.copyOf(topThreeStudents);
        highScorersAbove75 = List.copyOf(highScorersAbove75);
        departmentBreakdown = Collections.unmodifiableMap(new TreeMap<>(departmentBreakdown));
    }
}
