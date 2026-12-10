# Question 1: Student Performance Analytics and Management System

A Modern Java (Java 17–21+) console application for managing student academic records and generating performance analytics using Streams, functional interfaces, `Optional`, immutable collections, and `CompletableFuture`.

## Project Structure

```
Question1_StudentAnalytics/
├── README.md
└── src/
    └── com/college/analytics/
        ├── Main.java
        ├── model/
        │   ├── DepartmentStats.java
        │   ├── PerformanceReport.java
        │   └── Student.java
        ├── service/
        │   └── StudentAnalyticsService.java
        └── util/
            └── ReportFormatter.java
```

## How to Compile & Run

From the `Question1_StudentAnalytics` directory:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp out com.college.analytics.Main
```

## Implemented Requirements

1. **Student Class (`Student.java`)**: Encapsulates Student ID, Name, Department, Semester, and marks in three subjects with validation, total marks, percentage, and `switch`-expression grade calculation.
2. **Functionalities (`StudentAnalyticsService.java`)**:
   - Seeds 12 student records (minimum 10) using `List.of(...)`.
   - Displays all student records.
   - Filters students scoring `> 75%` using `Predicate<Student>` and Streams.
   - Computes class & department averages using `mapToDouble()` and `average()`.
   - Identifies the overall topper and top-N toppers list.
   - Groups students by department using `Collectors.groupingBy()`.
   - Sorts students by total marks using `Comparator` (`comparingDouble(...).reversed().thenComparing(...)`).
   - Uses `Optional<Student>` (`findStudentById`, `ifPresentOrElse`, `map`, `orElse`) for unavailable records.
   - Generates department-wise statistics and a full performance report.
3. **Lambdas & Method References**: Used across stream pipelines, predicates, comparators, and formatters (`Student::getTotalMarks`, `Student::getDepartment`, `ReportFormatter::printPerformanceReport`, etc.).
4. **Immutable Collections**: `List.of(...)`, `List.copyOf(...)`, `Map.copyOf(...)`, `Collectors.toUnmodifiableList()`, `Collections.unmodifiableMap(...)`, and Java `record` types.
5. **Asynchronous Execution**: `generatePerformanceReportAsync(Executor)` composes parallel `CompletableFuture.supplyAsync(...)` tasks with `CompletableFuture.allOf(...)` and `thenApplyAsync(...)`.
