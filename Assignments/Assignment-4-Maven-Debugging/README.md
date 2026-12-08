# Assignment 4 — Maven, IDE, and Debugging

- **Assignment Number:** Assignment 4
- **Student Details:** Asmitha B (`asmitha-16`)
- **Repository:** [`https://github.com/asmitha-16/HCL-Training`](https://github.com/asmitha-16/HCL-Training)

## Problem Statement

Build a standard Maven Java project with an external dependency, run `compile`, `test`, and `package` lifecycle phases, diagnose and fix a logical defect using breakpoint/variable inspection, and analyze a Java stack trace.

## Approach & Implementation

- **Standard Maven Layout:** `pom.xml`, `src/main/java/com/hcl/assignment4/`, and `src/test/java/com/hcl/assignment4/`.
- **External Dependency:** Added `org.apache.commons:commons-lang3:3.14.0` for null-safe string validation (`StringUtils.isBlank`) and whitespace collapsing (`StringUtils.normalizeSpace`) in `StudentGradeCalculator.java`.
- **Unit Testing:** Added JUnit 5 tests (`StudentGradeCalculatorTest.java`) covering whitespace normalization, invalid inputs, and fractional average precision.
- **Debugging & Stack Trace:** Created `DebuggingDemo.java` demonstrating integer-division truncation (`87.00` vs `87.50`) and a reproducible `NullPointerException` stack trace, documented in [`DEBUGGING_REPORT.md`](DEBUGGING_REPORT.md).

## Folder Structure

```text
Assignment-4-Maven-Debugging/
├── pom.xml
├── README.md
├── DEBUGGING_REPORT.md
├── sample-output.png
├── sample-output.txt
└── src/
    ├── main/java/com/hcl/assignment4/
    │   ├── DebuggingDemo.java
    │   └── StudentGradeCalculator.java
    └── test/java/com/hcl/assignment4/
        └── StudentGradeCalculatorTest.java
```

## Build, Test & Package Commands

```bash
mvn clean compile test package
```

## Output & Test Evidence

- **Tests Executed:** `4` tests run, `0` failures, `0` errors, `0` skipped (`BUILD SUCCESS`).
- **Packaged Artifact:** `target/student-grade-maven-1.0.0.jar`.

![Maven & Debugging Output](sample-output.png)

Full Maven build log, application run, and debugging output are saved in [`sample-output.txt`](sample-output.txt).

## Learning Reflection

- Maven standardizes project layout, transitive dependency resolution, and repeatable `compile -> test -> package` builds via `pom.xml`.
- Inspecting local variables at breakpoints quickly exposes subtle type-conversion defects (such as integer division truncation) that compile without warnings.
- Reading stack traces bottom-to-top identifies the caller chain, while the top application frame (`DebuggingDemo.java:44`) pinpoints the exact failing dereference.
