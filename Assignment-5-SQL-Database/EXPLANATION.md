# Assignment 5 — Normalization & Transaction Behavior Explanation

## 1. Database Normalization (1NF $\rightarrow$ 2NF $\rightarrow$ 3NF)

1. **First Normal Form (1NF):**
   - Every column holds atomic values (`full_name`, `email`, `course_name`, `marks`), and every table has a single-column surrogate primary key (`student_id`, `course_id`, `enrollment_id`).
2. **Second Normal Form (2NF):**
   - The many-to-many relationship between `Student` and `Course` is decomposed into the junction table `Enrollment`.
   - Attributes specific to a student (`full_name`, `department`) live in `Student`, attributes specific to a course (`course_name`, `credits`, `instructor`) live in `Course`, and enrollment-specific attributes (`enrolled_date`, `marks`) depend on the full `(student_id, course_id)` pair in `Enrollment`.
3. **Third Normal Form (3NF):**
   - Non-key columns depend *only* on their table's primary key (`student_id`, `course_id`, or `enrollment_id`), with no transitive dependencies (e.g., `instructor` is stored once in `Course`, not repeated per student enrollment row).

## 2. Transaction Behavior (`COMMIT` and `ROLLBACK`)

SQL transactions follow **ACID** properties (**Atomicity, Consistency, Isolation, Durability**):

- **`COMMIT` Demonstration (`Q6a`):**
  - `START TRANSACTION` begins an atomic unit of work inserting `STU-012` into `CS105` (`marks = 82`).
  - `COMMIT` permanently writes the change to disk so subsequent queries observe the new row.
- **`ROLLBACK` Demonstration (`Q6b`):**
  - `START TRANSACTION` followed by `UPDATE Enrollment SET marks = 0 WHERE student_id = 1` modifies the rows only within the uncommitted transaction (`92, 88` $\rightarrow$ `0, 0`).
  - Executing `ROLLBACK` discards all uncommitted changes in the transaction and restores the exact pre-transaction state (`92, 88`).
