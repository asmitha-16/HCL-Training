# Mock 3 — Module 3: Maven, IDEs, and Debugging

**Learning Outcome:** Build Java projects consistently and diagnose defects systematically.  
**Suggested Time:** 45 minutes | **Total Marks:** 30

---

## Section A — Multiple Choice Questions (10 × 1 = 10 Marks)

1. In a standard Maven project, where should production Java source files and unit test files be placed?
   - A) `src/` and `tests/`
   - B) `src/main/java` and `src/test/java`
   - C) `main/src` and `test/src`
   - D) `target/classes` and `target/test-classes`

2. Which file defines Maven project coordinates (`groupId`, `artifactId`, `version`), dependencies, plugins, properties, and profiles?
   - A) `settings.json`
   - B) `build.gradle`
   - C) `pom.xml`
   - D) `.gitignore`

3. Which of the following shows the Maven default lifecycle phases in the **correct execution order**?
   - A) `compile` → `validate` → `test` → `package`
   - B) `validate` → `compile` → `test` → `package` → `verify` → `install` → `deploy`
   - C) `test` → `compile` → `package` → `verify`
   - D) `package` → `install` → `validate` → `deploy`

4. If you run `mvn package`, which phases execute automatically beforehand?
   - A) Only `compile`
   - B) `validate`, `compile`, and `test` in order, before `package`
   - C) `verify`, `install`, and `deploy`
   - D) None; Maven runs only the single named phase

5. Which practice is **unsafe** when configuring Maven profiles and `pom.xml`?
   - A) Defining `<maven.compiler.source>` in `<properties>`
   - B) Setting `<scope>test</scope>` for `junit-jupiter`
   - C) Hardcoding production database passwords or API keys inside `<profiles>` in `pom.xml`
   - D) Keeping dependencies minimal and on maintained versions

6. While paused at a breakpoint inside an IDE debugger, which action executes the current line **without entering** a method called on that line?
   - A) Step into
   - B) Step out
   - C) Step over
   - D) Resume

7. Which debugger feature logs a custom message to the console when a line is reached **without pausing** execution?
   - A) Conditional breakpoint
   - B) Logpoint
   - C) Call stack frame
   - D) Watch expression

8. Which debugger feature allows pausing execution at a line **only when** a boolean condition (e.g., `mark < 0`) evaluates to `true`?
   - A) Step out
   - B) Conditional breakpoint
   - C) Watch expression
   - D) Step over

9. What does a **call stack** show when an exception occurs or a breakpoint hits?
   - A) All files ignored by `.gitignore`
   - B) The chain of active method calls from the entry point down to the current execution line
   - C) Only third-party Maven dependencies
   - D) Memory usage per CPU core

10. When an AI assistant gives an explanation for a Java stack trace, what must the developer do?
    - A) Apply the suggested patch immediately without testing
    - B) Verify the suspected cause against the actual source code and reproduce the issue
    - C) Suppress the exception with an empty `catch` block
    - D) Delete the failing unit test

---

## Section B — Quick Knowledge Check (4 × 2.5 = 10 Marks)

1. What is the role of `pom.xml` in a Maven project?
2. What is the difference between `mvn compile` and `mvn package`?
3. What information does a call stack provide during debugging?
4. Why should an AI-generated explanation of an error or stack trace always be verified?

---

## Section C — Practical & Debugging Tasks (10 Marks)

### Task 1 — Dependency Purpose in `pom.xml` (3 Marks)
Inspect `student-app-mock/pom.xml`.
1. Identify the two dependencies declared and state the purpose and `<scope>` of each.
2. Explain why you should avoid adding unmaintained or unnecessary dependencies.

### Task 2 — Finding the First Application-Level Line in a Stack Trace (3 Marks)
Inspect the stack trace below (also saved in `student-app-mock/BUG_STACK_TRACE.txt`):
```text
Exception in thread "main" java.lang.IllegalArgumentException: Marks list must not be null or empty
	at java.base/java.util.Objects.requireNonNull(Objects.java:235)
	at com.mock3.StudentMarksService.calculateAverage(StudentMarksService.java:42)
	at com.mock3.BuggyReportDemo.generateStudentSummary(BuggyReportDemo.java:19)
	at com.mock3.BuggyReportDemo.main(BuggyReportDemo.java:10)
```
1. Which line is the **first application-level line** where the error was thrown inside your codebase (`com.mock3`)?
2. Which line is the application caller that triggered the failure?
3. How would you use **Step into** vs **Step over** starting from `BuggyReportDemo.java:19` to inspect the input passed to `calculateAverage`?

### Task 3 — Debugging a Failing Test Case (4 Marks)
Look at `StudentMarksService.java` and `StudentMarksServiceTest.java`:
1. Describe how to reproduce the edge-case failure in `BuggyReportDemo.java` (or the disabled debugging test in `StudentMarksServiceTest.java`).
2. Explain which breakpoint, watch expression (`marks`, `marks.size()`), and fix prevent the defect without silently hiding invalid input.
