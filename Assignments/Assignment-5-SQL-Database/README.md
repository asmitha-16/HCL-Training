# Assignment 5 — SQL and Database

A MySQL 8.0 relational database assignment modeling `Student`, `Course`, and `Enrollment` tables with foreign-key constraints, filtering queries, joins, aggregate reports, and ACID transaction handling.

## Requirements Covered

1. **Schema Design (`assignment5.sql`, `SCHEMA_DIAGRAM.md`)**
   - `Student`, `Course`, and `Enrollment` tables with `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, and `CHECK` constraints.
2. **Seed Data**
   - `12` student records (`STU-001` through `STU-012`), `5` course records (`CS101` through `CS105`), and `16` initial enrollment records.
3. **Filtering Queries**
   - `WHERE` (`department = 'Computer Science'`), `IN` (`CS101`, `CS103`, `CS105`), `BETWEEN` (`marks BETWEEN 70 AND 90`), and `LIKE` (`full_name LIKE 'A%'`).
4. **Join Queries**
   - `INNER JOIN` listing enrolled student-course pairs and `LEFT JOIN` showing all 12 students including unenrolled `STU-012` (`NULL` course fields).
5. **Course-Wise Aggregate Report**
   - `GROUP BY`, `HAVING COUNT(e.enrollment_id) >= 2`, `COUNT`, and `AVG` returning the 4 courses with at least 2 enrolled students.
6. **Transaction Control**
   - `COMMIT` persisting a new enrollment for `STU-012`, and `ROLLBACK` undoing an accidental marks update on `STU-001`.

## Folder Structure

```text
Assignment-5-SQL-Database/
├── assignment5.sql
├── EXPLANATION.md
├── query-outputs.txt
├── README.md
├── sample-output.png
└── SCHEMA_DIAGRAM.md
```

## How to Run in MySQL 8.0

```bash
mysql -u root -p < assignment5.sql
```

## Sample Output

![SQL Output](sample-output.png)

Complete tabular outputs for every query (`Q3a`–`Q6b`) are captured in [`query-outputs.txt`](query-outputs.txt).
