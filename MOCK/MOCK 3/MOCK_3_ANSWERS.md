# Mock 3 — Answer Key & Explanations (Maven, IDEs, and Debugging)

## Section A — Multiple Choice Answers

1. **B) `src/main/java` and `src/test/java`** — Maven's standard directory convention separates application source code and test code.
2. **C) `pom.xml`** — The Project Object Model file defines coordinates, dependencies, plugins, properties, build configuration, and profiles.
3. **B) `validate` → `compile` → `test` → `package` → `verify` → `install` → `deploy`** — Standard Maven default lifecycle order.
4. **B) `validate`, `compile`, and `test` in order, before `package`** — Invoking a later lifecycle phase runs all preceding phases sequentially.
5. **C) Hardcoding production database passwords or API keys inside `<profiles>` in `pom.xml`** — `pom.xml` is committed to version control; secrets must never be stored in it.
6. **C) Step over** — Executes the current statement/method call as one step and moves to the next line in the current method.
7. **B) Logpoint** — Prints a diagnostic message at runtime without halting program execution.
8. **B) Conditional breakpoint** — Pauses only when the specified condition expression evaluates to `true`.
9. **B) The chain of active method calls from the entry point down to the current execution line** — Shows method names, classes, source files, and line numbers.
10. **B) Verify the suspected cause against the actual source code and reproduce the issue** — AI explanations can misidentify root causes or miss runtime state.

---

## Section B — Quick Knowledge Check Answers

1. **Role of `pom.xml`:**
   - `pom.xml` (Project Object Model) is Maven's central configuration file. It declares project coordinates (`groupId`, `artifactId`, `version`), Java/encoding `<properties>`, external `<dependencies>`, build `<plugins>`, packaging type, and environment `<profiles>`.

2. **`mvn compile` vs. `mvn package`:**
   - `mvn compile` validates the project and compiles main source code under `src/main/java` into `target/classes`.
   - `mvn package` runs `validate`, `compile`, `test` (compiling and executing unit tests), and then bundles the compiled code into a distributable artifact such as a `.jar` or `.war` inside `target/`.

3. **Information provided by a call stack:**
   - A call stack shows the ordered sequence of active method invocations leading to the current line or exception, including class names, method names, file names, and exact line numbers—allowing you to trace both where a failure occurred and who called it.

4. **Why AI error explanations must be verified:**
   - AI tools infer likely causes from partial text and may hallucinate APIs, misread line numbers, or miss state/environment conditions. Developers must inspect the actual code, reproduce the failure (e.g., with a unit test or debugger), and confirm the fix resolves the root cause without regressions.

---

## Section C — Practical & Debugging Answers

### Task 1 — Dependency Purpose in `pom.xml`
1. **Dependencies in `student-app-mock/pom.xml`:**
   - `org.apache.commons:commons-lang3` (default `compile` scope): Provides null-safe string utilities (such as `StringUtils.trimToEmpty` / `isBlank`) for normalizing student names cleanly.
   - `org.junit.jupiter:junit-jupiter` (`test` scope): Provides the JUnit 5 testing framework for writing and running automated unit tests without bundling JUnit into the final production JAR.
2. **Why avoid unnecessary/unmaintained dependencies:**
   - Extra dependencies increase build size, introduce transitive dependency conflicts, add maintenance burden, and expose the project to unpatched security vulnerabilities.

### Task 2 — Stack Trace Analysis
1. **First application-level line where the error originated:**
   `at com.mock3.StudentMarksService.calculateAverage(StudentMarksService.java:42)` (above `java.base/java.util.Objects.requireNonNull`, which is a JDK library frame).
2. **Application caller line:**
   `at com.mock3.BuggyReportDemo.generateStudentSummary(BuggyReportDemo.java:19)` (called from `BuggyReportDemo.java:10`).
3. **Stepping in the debugger:**
   - Pause at a breakpoint on `BuggyReportDemo.java:19`.
   - Use **Step into** to enter `StudentMarksService.calculateAverage(...)` and inspect the parameter `marks` in the Variables pane or a Watch expression (`marks == null || marks.isEmpty()`).
   - Use **Step over** if you want to skip over helper calls and stay within `generateStudentSummary`.

### Task 3 — Debugging a Failing Test Case
1. **Reproducing:** Running `BuggyReportDemo` passes `List.of()` (an empty list) or `null` into `calculateAverage`, triggering `IllegalArgumentException`. Similarly, in `StudentMarksServiceTest`, enabling `debugExercise_emptyMarksList()` fails until handled or tested for the expected exception.
2. **Debugging & Fix:**
   - Place a conditional breakpoint inside `calculateAverage` with condition `marks == null || marks.isEmpty()`.
   - Add watch expressions: `marks`, `marks != null ? marks.size() : -1`.
   - Ensure callers validate input before averaging (or handle empty collections explicitly via `OptionalDouble` / clear `IllegalArgumentException` contract verified by `assertThrows`).
