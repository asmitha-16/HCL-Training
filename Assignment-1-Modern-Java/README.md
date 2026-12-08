# Assignment 1 — Student Filtering & Functional Interfaces

A Java console application demonstrating the `Student` record, storing a collection of students, and processing them with `Predicate`, `Function`, and `Consumer`.

## Requirements Covered

1. **Student Record (`Student.java`)**
   - Models `studentId`, `name`, and `marks` using a Java `record`.
   - Validates non-blank `studentId` and `name`, and constrains `marks` to `0..100` in a compact constructor.
   - Stores **12 students** (exceeding the minimum of 10) in an immutable `List<Student>` collection, including boundary scores (`49` and `50`).

2. **Functional Interfaces (`StudentFilterApp.java`)**
   - `Predicate<Student>`: Filters students who scored `50` or above (`student -> student.marks() >= 50`).
   - `Function<Student, String>`: Converts each qualifying `Student` into a formatted display string with pass/distinction status.
   - `Consumer<String>`: Prints each formatted student display string to the console (`System.out::println`).

## Folder Structure

```text
Assignment-1-Modern-Java/
├── src/
│   └── com/
│       └── hcl/
│           └── assignment1/
│               ├── Student.java
│               └── StudentFilterApp.java
├── EXPLANATION.md
├── README.md
├── sample-output.png
└── sample-output.txt
```

## How to Compile and Run

From inside `Assignment-1-Modern-Java/`:

```bash
javac -d bin src/com/hcl/assignment1/*.java
java -cp bin com.hcl.assignment1.StudentFilterApp
```

## Sample Output

![Sample Output](sample-output.png)

Full plain-text output is also captured in [`sample-output.txt`](sample-output.txt).
