# Assignment 2 — One-Page Explanation: Functional Interfaces & Stream Operations

## 1. Functional Interfaces Used

Modern Java Stream pipelines and `Optional` methods rely on `java.util.function` interfaces supplied as lambda expressions or method references:

| Functional Interface | Method Signature | Where Used in `StudentAnalyticsApp` |
|---|---|---|
| `Predicate<Student>` | `boolean test(Student s)` | `filter(s -> s.marks() >= 50)` for pass count; `filter(s -> s.studentId().equalsIgnoreCase(normalizedId))` in `findStudentById`. |
| `ToIntFunction<Student>` | `int applyAsInt(Student s)` | `mapToInt(Student::marks)` extracts primitive `int` marks into an `IntStream`, avoiding boxing overhead. |
| `Function<Student, String>` | `String apply(Student s)` | `map(s -> String.format(...))` transforms each `Student` into a formatted table row; `Optional.map(...)` formats a found student without calling `.get()`. |
| `Function<Student, Integer>` (via `Comparator.comparingInt`) | `int applyAsInt(Student s)` | `Comparator.comparingInt(Student::marks)` compares students by marks to identify the top scorer. |

## 2. Stream Operations Explained

1. **Source (`students.stream()`)**: Opens a sequential stream over the immutable `List<Student>` (`12` records).
2. **Intermediate Operations (lazy)**:
   - `filter(Predicate<Student>)`: Retains only elements satisfying the condition (e.g., `marks >= 50` or matching `studentId`).
   - `mapToInt(Student::marks)`: Converts `Stream<Student>` into a primitive `IntStream` so numeric terminal operations (`max()`, `average()`) are directly available.
   - `map(Function<Student, String>)`: Converts each `Student` record into a formatted grade row using the `switch` expression `mapMarksToGrade`.
3. **Terminal Operations (trigger evaluation)**:
   - `count()`: Returns `long` count of passed students (`8`).
   - `max()` / `average()`: Return `OptionalInt` and `OptionalDouble`, safely unwrapped with `.orElse(0)` / `.orElse(0.0)` so an empty list never throws `NoSuchElementException`.
   - `findFirst()`: Short-circuits as soon as the matching student ID is found, returning `Optional<Student>`.
   - `collect(Collectors.joining(System.lineSeparator()))`: Combines all formatted rows into a single multi-line string inserted into the report Text Block.

## 3. `Optional`, Text Blocks, and `switch` Expressions

- **`Optional<Student>`**: Eliminates `null` checks in `findStudentById`. Using `result.map(...).orElse(...)` handles both existing (`STU-104`) and non-existent (`STU-999`) IDs cleanly without `NullPointerException`.
- **`switch` Expression**: `mapMarksToGrade(int marks)` returns a value directly with `->` labels (`case 10, 9 -> "A+ (Outstanding)"`), eliminating fall-through bugs and `break` boilerplate.
- **Text Blocks (`"""..."""`)**: Preserves readable report layout and indentation, populated via `.formatted(...)`.
