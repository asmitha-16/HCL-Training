# Assignment 1 — Technical Explanation

## 1. `Student` Record Design (`src/com/hcl/assignment1/Student.java`)

```java
public record Student(String studentId, String name, int marks)
```

Using a Java `record` provides:
- Concise, immutable data representation with auto-generated `studentId()`, `name()`, `marks()`, `equals()`, `hashCode()`, and `toString()`.
- A **compact constructor** that validates invariants at creation time:
  - Rejects `null` or blank `studentId` and `name`.
  - Rejects `marks` outside `0..100`.
  - Normalizes leading/trailing whitespace via `strip()`.

## 2. Collection of Students (`StudentFilterApp.createSampleStudents()`)

The application stores 12 `Student` records in an immutable `List<Student>` created via `List.of(...)`.
To verify the filter boundary (`marks >= 50`), the dataset intentionally includes:
- `STU-103 | Karthik Rajan | Marks: 50` (included in output)
- `STU-107 | Vikram Menon  | Marks: 49` (excluded by predicate)

## 3. Functional Processing Pipeline (`java.util.function`)

| Interface | Implementation | Role in Pipeline |
|---|---|---|
| `Predicate<Student>` | `student -> student.marks() >= 50` | Keeps only students scoring 50 or above (`.filter(...)`) |
| `Function<Student, String>` | `student -> String.format(...)` | Maps each qualifying `Student` to a formatted report line (`.map(...)`) |
| `Consumer<String>` | `System.out::println` | Prints each formatted string to standard output (`.forEach(...)`) |

### Execution Flow

```text
List<Student> (12 records)
        │
        ▼  filter(Predicate<Student>)     [marks >= 50]
Qualifying Students (8 records)
        │
        ▼  map(Function<Student, String>) [formatted row + PASS/Distinction]
Display Strings (8 lines)
        │
        ▼  forEach(Consumer<String>)      [System.out::println]
Console Output
```

## 4. Verification

1. Compiled with JDK 25 (`javac -d bin src/com/hcl/assignment1/*.java`).
2. Executed `java -cp bin com.hcl.assignment1.StudentFilterApp`.
3. Verified 8 of 12 students (those with marks >= 50, including `50` and excluding `49`) are formatted and printed.
