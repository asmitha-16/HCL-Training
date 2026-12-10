# Mock 4 — Module 4: SQL and Relational Databases

**Learning Outcome:** Design relational data and retrieve or modify it using correct SQL.  
**Suggested Time:** 50 minutes | **Total Marks:** 35

---

## Section A — Multiple Choice Questions (10 × 1 = 10 Marks)

1. Which constraint uniquely identifies each row in a table and disallows `NULL` values?
   - A) `CHECK`
   - B) `FOREIGN KEY`
   - C) `PRIMARY KEY`
   - D) `INDEX`

2. Which normal form eliminates **transitive dependencies** of non-key attributes on other non-key attributes?
   - A) 1NF
   - B) 2NF
   - C) 3NF
   - D) Unnormalized form

3. Which SQL operator tests whether a column value matches any value inside a given list?
   - A) `LIKE`
   - B) `BETWEEN`
   - C) `IN`
   - D) `HAVING`

4. What is the difference between `WHERE` and `HAVING`?
   - A) `WHERE` filters groups after `GROUP BY`; `HAVING` filters rows before grouping
   - B) `WHERE` filters individual rows before grouping; `HAVING` filters groups after `GROUP BY`
   - C) Both are identical and interchangeable
   - D) `HAVING` can only be used with `DELETE`

5. Which join returns **all rows from the left table** and matching rows from the right table (with `NULL` when there is no match)?
   - A) `INNER JOIN`
   - B) `LEFT JOIN`
   - C) `RIGHT JOIN`
   - D) `CROSS JOIN`

6. What is a common trade-off of adding many indexes to a table?
   - A) Read queries become slower while writes become faster
   - B) Read queries can be faster, but storage usage and write (`INSERT`/`UPDATE`/`DELETE`) overhead increase
   - C) Foreign keys stop working
   - D) `GROUP BY` can no longer be used

7. What does the **A** in **ACID** stand for?
   - A) Availability
   - B) Atomicity
   - C) Aggregation
   - D) Authorization

8. In a database transaction, what does `ROLLBACK` do?
   - A) Permanently saves all changes since `BEGIN`
   - B) Undoes all uncommitted changes made in the current transaction
   - C) Drops the table schema
   - D) Creates a named `VIEW`

9. Which SQL query risk is **most critical** in the following AI-generated statement?
   ```sql
   UPDATE Student SET mark = 0;
   ```
   - A) Invalid `GROUP BY` clause
   - B) Missing `WHERE` filter, causing a destructive update across every row in `Student`
   - C) Wrong `JOIN` cardinality
   - D) Missing `ORDER BY`

10. Why should an AI-generated SQL query like `SELECT * FROM Student` on an internal user-facing endpoint be reviewed for **privacy exposure**?
    - A) `SELECT *` cannot be used with `WHERE`
    - B) It may expose sensitive columns (e.g., email, phone, national ID) that should not be returned
    - C) `SELECT *` violates 1NF
    - D) `SELECT *` automatically commits transactions

---

## Section B — Quick Knowledge Check (5 × 2 = 10 Marks)

1. Define **1NF**, **2NF**, and **3NF** briefly in your own words.
2. Explain the difference between `INNER JOIN`, `LEFT JOIN`, and `FULL JOIN`.
3. What are the four properties of **ACID**, and why do isolation levels matter?
4. Give two benefits and one cost of creating an **index**.
5. List four defects you must check when reviewing **AI-generated SQL**.

---

## Section C — Practical SQL Tasks (15 Marks)

### Task 1 — Schema Design with Primary & Foreign Keys (4 Marks)
Write `CREATE TABLE` statements for:
- `Student(student_id PK, student_name NOT NULL, email UNIQUE)`
- `Course(course_id PK, course_name NOT NULL, credits CHECK (credits BETWEEN 1 AND 6))`
- `Enrollment(enrollment_id PK, student_id FK -> Student, course_id FK -> Course, mark CHECK (mark BETWEEN 0 AND 100))`

### Task 2 — Joins & Aggregation Queries (6 Marks)
Using the tables above:
1. Write an `INNER JOIN` query to list `student_name`, `course_name`, and `mark` ordered by `mark DESC`.
2. Write a `LEFT JOIN` query to find students who are **not enrolled** in any course.
3. Write a `GROUP BY` query to calculate `enrolled_count` and `average_mark` per `course_name`, keeping only courses where `average_mark >= 70` (`HAVING`).

### Task 3 — Safe Transaction (`COMMIT` and `ROLLBACK`) (5 Marks)
Write SQL statements demonstrating:
1. Starting a transaction, updating a student's mark, and rolling it back (`ROLLBACK`) so the original mark remains unchanged.
2. Starting a transaction, inserting a new enrollment, and committing it (`COMMIT`) so the change persists.

*(You can run and observe Tasks 1–3 live using `python sql/run_sql_lab.py`.)*
