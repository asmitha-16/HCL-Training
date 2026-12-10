package com.college.analytics.service;

import com.college.analytics.model.DepartmentStats;
import com.college.analytics.model.PerformanceReport;
import com.college.analytics.model.Student;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Service layer providing student record management, stream-based analytics,
 * department-wise reporting, and asynchronous report generation.
 */
public class StudentAnalyticsService {

    public static final double HIGH_SCORER_THRESHOLD_PERCENT = 75.0;

    private final List<Student> students = new CopyOnWriteArrayList<>();

    public static final Comparator<Student> BY_TOTAL_MARKS_DESC =
            Comparator.comparingDouble(Student::getTotalMarks)
                    .reversed()
                    .thenComparing(Student::getName);

    public static final Comparator<Student> BY_TOTAL_MARKS_ASC =
            Comparator.comparingDouble(Student::getTotalMarks)
                    .thenComparing(Student::getName);

    public StudentAnalyticsService() {
    }

    public StudentAnalyticsService(Collection<Student> initialStudents) {
        addAllStudents(initialStudents);
    }

    public synchronized final void addStudent(Student student) {
        Objects.requireNonNull(student, "Student must not be null.");
        boolean duplicate = students.stream()
                .anyMatch(existing -> existing.getStudentId().equalsIgnoreCase(student.getStudentId()));
        if (duplicate) {
            throw new IllegalArgumentException("Duplicate Student ID: " + student.getStudentId());
        }
        students.add(student);
    }

    public synchronized final void addAllStudents(Collection<Student> newStudents) {
        Objects.requireNonNull(newStudents, "Student collection must not be null.");
        newStudents.forEach(this::addStudent);
    }

    /**
     * Returns an immutable snapshot of all student records.
     */
    public List<Student> getAllStudents() {
        return List.copyOf(students);
    }

    /**
     * Looks up a student by ID, returning Optional.empty() when unavailable.
     */
    public Optional<Student> findStudentById(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            return Optional.empty();
        }
        return students.stream()
                .filter(s -> s.getStudentId().equalsIgnoreCase(studentId.trim()))
                .findFirst();
    }

    /**
     * Filters students using a caller-supplied Predicate and returns an immutable list.
     */
    public List<Student> filterStudents(Predicate<Student> predicate) {
        Objects.requireNonNull(predicate, "Predicate must not be null.");
        return students.stream()
                .filter(predicate)
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Filters students scoring strictly above the given percentage threshold using Predicate.
     */
    public List<Student> getHighScorers(double percentageThreshold) {
        Predicate<Student> aboveThreshold = student -> student.getPercentage() > percentageThreshold;
        return students.stream()
                .filter(aboveThreshold)
                .sorted(BY_TOTAL_MARKS_DESC)
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Calculates the overall average total marks using mapToDouble() and average().
     */
    public OptionalDouble calculateAverageTotalMarks() {
        return students.stream()
                .mapToDouble(Student::getTotalMarks)
                .average();
    }

    /**
     * Calculates the overall average percentage using mapToDouble() and average().
     */
    public OptionalDouble calculateAveragePercentage() {
        return students.stream()
                .mapToDouble(Student::getPercentage)
                .average();
    }

    /**
     * Identifies the student with the highest total marks.
     */
    public Optional<Student> findHighestScoringStudent() {
        return students.stream()
                .max(Comparator.comparingDouble(Student::getTotalMarks));
    }

    /**
     * Returns the top N students sorted by total marks descending.
     */
    public List<Student> getToppers(int topN) {
        if (topN <= 0) {
            return List.of();
        }
        return students.stream()
                .sorted(BY_TOTAL_MARKS_DESC)
                .limit(topN)
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Sorts students using the supplied Comparator and returns an immutable list.
     */
    public List<Student> sortStudents(Comparator<Student> comparator) {
        Objects.requireNonNull(comparator, "Comparator must not be null.");
        return students.stream()
                .sorted(comparator)
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Groups students by department using Collectors.groupingBy() and returns an immutable map.
     */
    public Map<String, List<Student>> groupByDepartment() {
        Map<String, List<Student>> grouped = students.stream()
                .collect(Collectors.groupingBy(
                        Student::getDepartment,
                        TreeMap::new,
                        Collectors.toUnmodifiableList()));
        return Collections.unmodifiableMap(grouped);
    }

    /**
     * Computes department-wise average percentage using Collectors.groupingBy() and averagingDouble().
     */
    public Map<String, Double> getDepartmentAveragePercentages() {
        Map<String, Double> averages = students.stream()
                .collect(Collectors.groupingBy(
                        Student::getDepartment,
                        TreeMap::new,
                        Collectors.averagingDouble(Student::getPercentage)));
        return Collections.unmodifiableMap(averages);
    }

    /**
     * Generates detailed department-wise statistics as an immutable map.
     */
    public Map<String, DepartmentStats> generateDepartmentWiseStats() {
        Predicate<Student> isHighScorer = s -> s.getPercentage() > HIGH_SCORER_THRESHOLD_PERCENT;

        Map<String, List<Student>> grouped = groupByDepartment();
        Map<String, DepartmentStats> statsByDept = new TreeMap<>();

        grouped.forEach((dept, deptStudents) -> {
            DoubleSummaryStatistics totalSummary = deptStudents.stream()
                    .mapToDouble(Student::getTotalMarks)
                    .summaryStatistics();

            double avgPercentage = deptStudents.stream()
                    .mapToDouble(Student::getPercentage)
                    .average()
                    .orElse(0.0);

            long highScorers = deptStudents.stream()
                    .filter(isHighScorer)
                    .count();

            Optional<Student> deptTopper = deptStudents.stream()
                    .max(Comparator.comparingDouble(Student::getTotalMarks));

            List<Student> sortedDeptStudents = deptStudents.stream()
                    .sorted(BY_TOTAL_MARKS_DESC)
                    .collect(Collectors.toUnmodifiableList());

            statsByDept.put(dept, new DepartmentStats(
                    dept,
                    deptStudents.size(),
                    totalSummary.getAverage(),
                    avgPercentage,
                    totalSummary.getMax(),
                    totalSummary.getMin(),
                    highScorers,
                    deptTopper,
                    sortedDeptStudents));
        });

        return Collections.unmodifiableMap(statsByDept);
    }

    /**
     * Asynchronously generates a comprehensive performance report using CompletableFuture.
     */
    public CompletableFuture<PerformanceReport> generatePerformanceReportAsync(Executor executor) {
        long startNanos = System.nanoTime();
        List<Student> snapshot = getAllStudents();

        CompletableFuture<Double> avgTotalFuture = CompletableFuture.supplyAsync(
                () -> snapshot.stream().mapToDouble(Student::getTotalMarks).average().orElse(0.0),
                executor);

        CompletableFuture<Double> avgPctFuture = CompletableFuture.supplyAsync(
                () -> snapshot.stream().mapToDouble(Student::getPercentage).average().orElse(0.0),
                executor);

        CompletableFuture<Optional<Student>> topperFuture = CompletableFuture.supplyAsync(
                () -> snapshot.stream().max(Comparator.comparingDouble(Student::getTotalMarks)),
                executor);

        CompletableFuture<List<Student>> topThreeFuture = CompletableFuture.supplyAsync(
                () -> snapshot.stream().sorted(BY_TOTAL_MARKS_DESC).limit(3).collect(Collectors.toUnmodifiableList()),
                executor);

        CompletableFuture<List<Student>> highScorersFuture = CompletableFuture.supplyAsync(
                () -> {
                    Predicate<Student> above75 = s -> s.getPercentage() > HIGH_SCORER_THRESHOLD_PERCENT;
                    return snapshot.stream()
                            .filter(above75)
                            .sorted(BY_TOTAL_MARKS_DESC)
                            .collect(Collectors.toUnmodifiableList());
                },
                executor);

        CompletableFuture<Map<String, DepartmentStats>> deptStatsFuture = CompletableFuture.supplyAsync(
                this::generateDepartmentWiseStats,
                executor);

        return CompletableFuture.allOf(
                        avgTotalFuture,
                        avgPctFuture,
                        topperFuture,
                        topThreeFuture,
                        highScorersFuture,
                        deptStatsFuture)
                .thenApplyAsync(ignored -> {
                    long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
                    return new PerformanceReport(
                            LocalDateTime.now(),
                            Thread.currentThread().getName(),
                            elapsedMs,
                            snapshot.size(),
                            avgTotalFuture.join(),
                            avgPctFuture.join(),
                            topperFuture.join(),
                            topThreeFuture.join(),
                            highScorersFuture.join(),
                            deptStatsFuture.join());
                }, executor);
    }
}
