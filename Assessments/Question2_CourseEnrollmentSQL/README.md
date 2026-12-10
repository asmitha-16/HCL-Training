# Question 2: Online Course Enrollment and Analytics Management System

Complete **MySQL 8.0** SQL solution (with a runnable Python/SQLite verification script) for managing student registrations, courses, enrollments, and payment analytics.

## Project Structure

```
Question2_CourseEnrollmentSQL/
├── README.md
├── CourseManagement.sql        # Complete MySQL 8.0 script (DB + DDL + Seed + All Queries + CRUD + Transactions)
├── 01_schema.sql               # Modular DDL: 4 tables, PK, FK, UNIQUE, CHECK, INDEX, VIEW
├── 02_seed.sql                 # Modular DML: 10 Students, 5 Courses, 15 Enrollments, 15 Payments (45 records)
├── 03_queries_and_reports.sql  # Modular analytical, join, aggregation, view, index & CRUD queries
├── 04_transactions_demo.sql    # Modular ROLLBACK & COMMIT transaction demonstrations
├── run_assessment.py           # Automated verification runner (executes & checks all outputs)
└── sample-output.txt           # Verified execution output
```

## Database (`CourseManagement`) & Tables

1. **`Student`**: `student_id` (PK), `student_name` (`NOT NULL`), `department` (`NOT NULL`), `email` (`UNIQUE`), `admission_date`
2. **`Course`**: `course_id` (PK), `course_name` (`NOT NULL`), `category`, `course_fee` (`CHECK (course_fee >= 0)`)
3. **`Enrollment`**: `enrollment_id` (PK), `student_id` (FK), `course_id` (FK), `enrollment_date`, `status` (`CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED'))`)
4. **`Payment`**: `payment_id` (PK), `enrollment_id` (FK), `amount` (`CHECK (amount >= 0)`), `payment_date`, `payment_status` (`CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED'))`)

## Implemented Tasks & Queries

- **WHERE**: Retrieve students in `CSE` department.
- **BETWEEN**: Courses with fees between ₹5,000 and ₹20,000.
- **INNER JOIN + HAVING**: Students enrolled in multiple courses (`COUNT(e.course_id) > 1`).
- **LEFT JOIN**: All students including those without enrollments.
- **GROUP BY & COUNT()**: Course-wise enrollment report (`Java Programming`: 4, `Python Programming`: 3, `Database Management`: 2, `Web Development`: 3, `Machine Learning`: 3).
- **HAVING**: Courses with more than three enrollments (`Java Programming`: 4).
- **SUM()**: Total revenue from `SUCCESS` payments (`₹1,12,000.00`).
- **VIEW (`StudentCoursePayment`)**: Displays student name, course name, enrollment date, and payment status.
- **INDEX (`idx_student_enrollment`)**: Index on `Enrollment(student_id)` for fast student enrollment lookup.
- **Transactions (`ROLLBACK` & `COMMIT`)**: Demonstrates reverting an uncommitted `FAILED` update and persisting a `SUCCESS` update.
- **Incomplete Payments**: Identifies enrollments where `payment_status <> 'SUCCESS'` (`PENDING` / `FAILED`).
- **CRUD Operations**: Demonstrates `INSERT`, `SELECT`, `UPDATE`, and `DELETE` on `Student`.

## ACID Properties Summary

| Property | Meaning | Example |
|---|---|---|
| **Atomicity** | All operations succeed or none succeed | `ROLLBACK` cancels uncommitted payment changes |
| **Consistency** | Database remains valid before and after a transaction | Foreign keys & `CHECK` constraints block invalid rows |
| **Isolation** | Concurrent transactions do not interfere incorrectly | Multiple users updating payment records safely |
| **Durability** | Committed changes remain saved | `COMMIT` permanently persists changes |

## How to Run

### Option 1: MySQL 8.0 / MySQL Workbench
Open and execute `CourseManagement.sql` directly in MySQL Workbench or:

```bash
mysql -u root -p < CourseManagement.sql
```

### Option 2: Automated Verification (Python `sqlite3`)
From `Assessments/Question2_CourseEnrollmentSQL`:

```powershell
python run_assessment.py
```
