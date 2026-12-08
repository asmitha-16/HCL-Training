# Assignment 4 — Short Debugging Report

## 1. External Dependency Justification (`commons-lang3`)

`pom.xml` declares `org.apache.commons:commons-lang3:3.14.0`:
- **Why required:** Student names imported from user forms or CSV files often contain leading/trailing/repeated spaces or null/blank values. `StringUtils.isBlank(rawName)` and `StringUtils.normalizeSpace(rawName)` provide standardized, null-safe whitespace validation and collapsing without reimplementing regex edge cases.

## 2. Logical Defect Analysis (Breakpoints & Variable Inspection)

### Defective Code (`DebuggingDemo.buggyCalculateAverage`, line 38)
```java
static double buggyCalculateAverage(List<Integer> marks) {
    int sum = 0;
    for (int i = 0; i < marks.size(); i++) {
        sum += marks.get(i);
    }
    return sum / marks.size(); // <-- Breakpoint set here (line 38)
}
```

### Breakpoint & Variable Inspection Findings
- **Input:** `marks = [85, 90]`
- **Observed variables at breakpoint (line 38):**
  - `sum` = `175` (`int`)
  - `marks.size()` = `2` (`int`)
  - Expression `sum / marks.size()` evaluates to `87` (`int`) before implicit widening to `double` (`87.00`).
- **Expected result:** `87.50`
- **Root cause:** Integer division truncates the fractional remainder `.5` because both operands (`sum` and `marks.size()`) are `int`.

### Fix Applied (`StudentGradeCalculator.calculateAverageMarks`)
```java
return (double) sum / marks.size();
```
Casting `sum` to `double` promotes the division to floating-point arithmetic (`175.0 / 2 = 87.50`), verified by JUnit test `calculateAverageMarks_preservesFractionalMean`.

## 3. Stack Trace Inspection

### Captured Stack Trace (`DebuggingDemo`)
```text
java.lang.NullPointerException: Cannot invoke "String.trim()" because "studentName" is null
	at com.hcl.assignment4.DebuggingDemo.printUpperCaseStudentName(DebuggingDemo.java:44)
	at com.hcl.assignment4.DebuggingDemo.main(DebuggingDemo.java:24)
```

### Diagnosis
1. **Exception Type:** `java.lang.NullPointerException` (with Java Helpful NullPointerException message pinpointing `"studentName" is null`).
2. **Likely Source:** `DebuggingDemo.java` line `44` inside `printUpperCaseStudentName(String studentName)`, invoked from `main` at `DebuggingDemo.java` line `24` with a `null` argument.
3. **Next Debugging Step:**
   - Set a breakpoint at `DebuggingDemo.java:44` (or `DebuggingDemo.java:24`) to inspect why `studentName` is `null` from the caller.
   - Add an explicit guard (e.g., `if (StringUtils.isBlank(studentName)) throw new IllegalArgumentException(...)`, as done in `StudentGradeCalculator.normalizeStudentName`) or return an `Optional` / default label before invoking instance methods on `studentName`.
