# Question 2: Online Course Enrollment and Analytics Management System

A complete SQL database design, analytical query suite, and ACID transaction implementation for managing student registrations, course catalogs, course enrollments, and payment records.

## Project Structure

```
Question2_CourseEnrollmentSQL/
├── README.md
├── 01_schema.sql               # DDL: 4 tables, PKs, FKs, UNIQUE, CHECK, INDEXes, VIEW
├── 02_seed.sql                 # DML: 12 Students, 6 Courses, 17 Enrollments, 16 Payments
├── 03_queries_and_reports.sql  # All analytical, join, subquery, aggregation & plan queries
├── 04_transactions_demo.sql    # ACID transaction demos using COMMIT and ROLLBACK
├── run_assessment.py           # Automated Python/SQLite verification & output runner
└── sample-output.txt           # Verified execution output from run_assessment.py
```

## Database Schema

1. **`Student`**: `student_id` (PK), `student_name`, `department`, `email` (UNIQUE, format CHECK), `admission_date`
2. **`Course`**: `course_id` (PK), `course_name`, `category`, `course_fee` (CHECK `>= 0`)
3. **`Enrollment`**: `enrollment_id` (PK), `student_id` (FK), `course_id` (FK), `enrollment_date`, `status` (CHECK), `UNIQUE (student_id, course_id)`
4. **`Payment`**: `payment_id` (PK), `enrollment_id` (FK, UNIQUE), `amount` (CHECK `>= 0`), `payment_date`, `payment_status` (CHECK)

## Requirements Coverage

| Requirement | Implementation |
|---|---|
| 4 Tables with PK, FK, `UNIQUE`, `CHECK` | `01_schema.sql` |
| Seed >= 10 students, >= 5 courses, >= 15 enrollments + payments | `02_seed.sql` (12 students, 6 courses, 17 enrollments, 16 payments) |
| Department filter (`WHERE`) | `03_queries_and_reports.sql` (Task 3) |
| Course fee ₹5,000–₹20,000 (`BETWEEN`) | `03_queries_and_reports.sql` (Task 4) |
| Students in multiple courses (`INNER JOIN`) | `03_queries_and_reports.sql` (Task 5a, 5b) |
| All students including unenrolled (`LEFT JOIN`) | `03_queries_and_reports.sql` (Task 6) |
| Course-wise enrollment report (`GROUP BY`, `COUNT()`) | `03_queries_and_reports.sql` (Task 7) |
| Courses with > 3 enrollments (`HAVING`) | `03_queries_and_reports.sql` (Task 8) |
| Total revenue from successful payments (`SUM()`) | `03_queries_and_reports.sql` (Task 9) |
| `VIEW` (student, course, enrollment date, payment status) | `v_student_enrollment_payment` in `01_schema.sql` & Task 10 |
| `INDEX` for student enrollment search | `idx_enrollment_student_id` in `01_schema.sql` & `EXPLAIN QUERY PLAN` (Task 11) |
| Transactions (`COMMIT` & `ROLLBACK`) | `04_transactions_demo.sql` (Task 12) |
| Enrolled students without completed payment | `03_queries_and_reports.sql` (Task 13a `LEFT JOIN`, 13b `NOT EXISTS`) |

## How to Run & Verify

From `Assessments/Question2_CourseEnrollmentSQL`:

```powershell
python run_assessment.py
```

This builds a fresh SQLite database (`course_enrollment.db`), runs all DDL, seed data, negative constraint tests, analytical queries, `EXPLAIN QUERY PLAN` index verification, and `COMMIT`/`ROLLBACK` transactions, and saves the formatted results to `sample-output.txt`.
