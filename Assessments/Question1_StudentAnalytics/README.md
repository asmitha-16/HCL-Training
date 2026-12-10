# Question 1: Student Performance Analytics and Management System

A concise Modern Java console application using **Java Streams**, **Lambda expressions**, **`Predicate<Student>`**, **`Optional<Student>`**, **`List.of()`** immutable collections, and **`CompletableFuture`** for managing student records and generating analytics.

## Project Structure

```
Question1_StudentAnalytics/
├── README.md
├── sample-output.txt
└── src/
    ├── Student.java            # Immutable student model (private final fields, total & average)
    └── StudentManagement.java  # Main application and all analytics operations
```

## How to Compile & Run

From `Assessments/Question1_StudentAnalytics`:

```powershell
javac -d out src\Student.java src\StudentManagement.java
java -cp out StudentManagement
```

## Implemented Functionalities

1. **Immutable Student Class (`Student.java`)**: Uses `private final` fields (`studentId`, `studentName`, `department`, `semester`, `subject1`, `subject2`, `subject3`) with `getTotalMarks()`, `getAverageMarks()`, and formatted `toString()`.
2. **Analytics (`StudentManagement.java`)**:
   - Seeds 10 student records using immutable `List.of(...)`.
   - Displays all student records using `forEach(System.out::println)`.
   - Filters students scoring `> 75%` using `Predicate<Student>` and `.filter()`.
   - Calculates overall average marks using `.mapToDouble(Student::getAverageMarks).average()`.
   - Finds the overall topper using `.max(Comparator.comparingDouble(Student::getTotalMarks))`.
   - Groups students by department using `Collectors.groupingBy(Student::getDepartment)`.
   - Sorts students by total marks in descending order using `Comparator.comparingDouble(...).reversed()`.
   - Searches student by ID using `Optional<Student>` and `.ifPresentOrElse(...)`.
   - Displays the top 3 students using `.sorted(...).limit(3)`.
   - Generates the department-wise performance report asynchronously using `CompletableFuture.supplyAsync(...)` and `.join()`.

## Concepts Used

| Java Concept | Where Used | Purpose |
|---|---|---|
| Class and Object | `Student` | Store student details |
| Constructor | `Student()` | Initialize student objects |
| Encapsulation | `private final` | Protect student data & ensure immutability |
| Lambda expression | `s -> s.getAverageMarks() > 75` | Define filtering & search conditions |
| Predicate | `Predicate<Student>` | Test student score conditions |
| Streams | `students.stream()` | Process student records declaratively |
| Filter | `.filter()` | Select students above 75% |
| `mapToDouble` | `.mapToDouble()` | Convert student data into `double` stream |
| Average | `.average()` | Calculate average marks |
| Comparator | `Comparator.comparingDouble()` | Sort & find max student records |
| `Optional` | `Optional<Student>` | Handle missing student records safely |
| Collectors | `Collectors.groupingBy()` | Group students by department |
| Method reference | `System.out::println` | Print student records cleanly |
| Immutable collection | `List.of()` | Prevent modification of student list |
| `CompletableFuture` | `CompletableFuture.supplyAsync()` | Generate department report asynchronously |
