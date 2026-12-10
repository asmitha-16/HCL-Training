# Mock 4 — Answer Key & Explanations (SQL and Relational Databases)

## Section A — Multiple Choice Answers

1. **C) `PRIMARY KEY`** — Uniquely identifies each row and enforces `NOT NULL` + uniqueness.
2. **C) 3NF** — Third Normal Form removes transitive dependencies where a non-key column depends on another non-key column.
3. **C) `IN`** — Checks membership against a set/list of values (`WHERE course_id IN (101, 102)`).
4. **B) `WHERE` filters individual rows before grouping; `HAVING` filters groups after `GROUP BY`** — Aggregate conditions like `HAVING AVG(mark) >= 70` belong in `HAVING`.
5. **B) `LEFT JOIN`** — Keeps every row from the left table and pairs matching rows from the right table (or `NULL` if none).
6. **B) Read queries can be faster, but storage usage and write (`INSERT`/`UPDATE`/`DELETE`) overhead increase** — Every write must also maintain the index structures.
7. **B) Atomicity** — All operations in a transaction succeed together or fail/roll back together.
8. **B) Undoes all uncommitted changes made in the current transaction** — Restores database state to the start of the transaction.
9. **B) Missing `WHERE` filter, causing a destructive update across every row in `Student`** — Always inspect `UPDATE`/`DELETE` statements for missing or overly broad `WHERE` conditions.
10. **B) It may expose sensitive columns (e.g., email, phone, national ID) that should not be returned** — Always select only the specific columns needed.

---

## Section B — Quick Knowledge Check Answers

1. **Normalization (1NF, 2NF, 3NF):**
   - **1NF (First Normal Form):** Every column holds atomic (indivisible) values; no repeating groups or multi-valued cells.
   - **2NF (Second Normal Form):** Already in 1NF, and every non-key attribute depends on the **entire** primary key (removes partial dependencies on a composite key).
   - **3NF (Third Normal Form):** Already in 2NF, and no non-key attribute depends transitively on another non-key attribute.

2. **`INNER JOIN` vs `LEFT JOIN` vs `FULL JOIN`:**
   - **`INNER JOIN`:** Returns only rows with matching keys in both tables.
   - **`LEFT JOIN`:** Returns all rows from the left table plus matched rows from the right (`NULL` on right when unmatched).
   - **`FULL JOIN`:** Returns all rows from both tables, matching where possible and filling `NULL` on whichever side lacks a match (note: SQLite/MySQL syntax support varies; PostgreSQL/SQL Server support `FULL OUTER JOIN` directly).

3. **ACID & Isolation Levels:**
   - **Atomicity:** Transaction is all-or-nothing.
   - **Consistency:** Valid constraints/invariants hold before and after the transaction.
   - **Isolation:** Concurrent transactions do not corrupt each other's intermediate state; isolation levels (e.g., Read Committed, Repeatable Read, Serializable) trade off concurrency vs phenomena like dirty or phantom reads.
   - **Durability:** Once committed, changes survive crashes or restarts.

4. **Index Benefits & Cost:**
   - **Benefits:** Speeds up `WHERE` lookups, `JOIN` matching, and `ORDER BY` sorting.
   - **Cost:** Consumes extra disk/memory storage and slows down `INSERT`, `UPDATE`, and `DELETE` operations because indexes must be updated too.

5. **Reviewing AI-generated SQL:**
   - Check **join cardinality** (accidental many-to-many row multiplication / missing join condition).
   - Check **missing `WHERE` filters** (especially on `UPDATE` / `DELETE` or multi-tenant queries).
   - Check **incorrect grouping** (`SELECT` columns missing from `GROUP BY` or filtering aggregates in `WHERE` instead of `HAVING`).
   - Check **destructive statements** (`DROP`, `TRUNCATE`, unfiltered `DELETE`) and **privacy exposure** (`SELECT *` returning PII).

---

## Section C — Practical SQL Answers

### Task 1 — Schema Design
See [`sql/01_schema.sql`](sql/01_schema.sql) for the complete DDL with `PRIMARY KEY`, `FOREIGN KEY`, `CHECK`, `INDEX`, and `VIEW`.

### Task 2 — Joins & Aggregation
1. **INNER JOIN (students with courses):**
   ```sql
   SELECT s.student_name, c.course_name, e.mark
   FROM Enrollment e
   INNER JOIN Student s ON e.student_id = s.student_id
   INNER JOIN Course c ON e.course_id = c.course_id
   ORDER BY e.mark DESC;
   ```
2. **LEFT JOIN (unenrolled students):**
   ```sql
   SELECT s.student_id, s.student_name
   FROM Student s
   LEFT JOIN Enrollment e ON s.student_id = e.student_id
   WHERE e.enrollment_id IS NULL;
   ```
3. **GROUP BY + HAVING (average marks per course >= 70):**
   ```sql
   SELECT c.course_name,
          COUNT(e.enrollment_id) AS enrolled_count,
          ROUND(AVG(e.mark), 2) AS average_mark
   FROM Course c
   INNER JOIN Enrollment e ON c.course_id = e.course_id
   GROUP BY c.course_id, c.course_name
   HAVING AVG(e.mark) >= 70
   ORDER BY average_mark DESC;
   ```

### Task 3 — `COMMIT` and `ROLLBACK`
See [`sql/04_transactions_demo.sql`](sql/04_transactions_demo.sql) and run `python sql/run_sql_lab.py` to observe both `ROLLBACK` and `COMMIT` output live.
