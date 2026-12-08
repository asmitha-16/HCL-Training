# Assignment 2 — Modern Java (8–21)

A Modern Java console analytics application demonstrating **Stream API aggregations**, **`Optional` null-safe lookups**, **Java Text Blocks**, and **`switch` expressions**.

## Requirements Covered

1. **Stream Pipeline Aggregations (`StudentAnalyticsApp.java`)**
   - Counts passed students (`marks >= 50`) using `.filter(...).count()`.
   - Computes highest mark via `.mapToInt(Student::marks).max().orElse(0)`.
   - Computes average mark via `.mapToInt(Student::marks).average().orElse(0.0)`.
   - Identifies the top scorer via `.max(Comparator.comparingInt(Student::marks))`.
2. **Safe Search with `Optional<Student>`**
   - `findStudentById(List<Student>, String)` returns `Optional<Student>` using `.stream().filter(...).findFirst()`.
   - Demonstrates both a found student (`STU-104`) and a missing student (`STU-999`) handled safely with `Optional.map(...).orElse(...)`.
3. **Text Blocks & `switch` Expressions**
   - `mapMarksToGrade(int marks)` uses an arrow-syntax `switch` expression to map marks to letter grades.
   - Multi-line report is structured cleanly using a Java Text Block (`"""..."""`) and `.formatted(...)`.

## Folder Structure

```text
Assignment-2-Modern-Java/
├── src/
│   └── com/
│       └── hcl/
│           └── assignment2/
│               ├── Student.java
│               └── StudentAnalyticsApp.java
├── EXPLANATION.md
├── README.md
├── sample-output.png
└── sample-output.txt
```

## How to Compile and Run

```bash
javac -d bin src/com/hcl/assignment2/*.java
java -cp bin com.hcl.assignment2.StudentAnalyticsApp
```

## Sample Output

![Sample Output](sample-output.png)

Plain-text output is saved in [`sample-output.txt`](sample-output.txt).
