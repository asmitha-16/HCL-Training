"""
Automated SQL Verification & Output Runner
Question 2: Online Course Enrollment and Analytics Management System

Executes 01_schema.sql, 02_seed.sql, all analytical queries, constraint tests,
index EXPLAIN QUERY PLAN, and ACID COMMIT/ROLLBACK demonstrations using
Python's built-in sqlite3 module, and writes sample-output.txt.
"""

from pathlib import Path
import sqlite3


def format_table(title: str, cursor: sqlite3.Cursor) -> str:
    lines = [f"\n=== {title} ==="]
    headers = [desc[0] for desc in cursor.description]
    rows = cursor.fetchall()
    widths = [len(h) for h in headers]
    str_rows = []
    for row in rows:
        srow = ["NULL" if v is None else str(v) for v in row]
        str_rows.append(srow)
        for i, val in enumerate(srow):
            widths[i] = max(widths[i], len(val))

    header_line = " | ".join(h.ljust(widths[i]) for i, h in enumerate(headers))
    sep_line = "-+-".join("-" * widths[i] for i in range(len(headers)))
    lines.append(header_line)
    lines.append(sep_line)
    for srow in str_rows:
        lines.append(" | ".join(srow[i].ljust(widths[i]) for i in range(len(headers))))
    lines.append(f"({len(rows)} row(s))")
    return "\n".join(lines)


def verify_constraints(conn: sqlite3.Connection) -> str:
    lines = ["\n=== Constraint Verification (UNIQUE, CHECK, FOREIGN KEY) ==="]
    tests = [
        (
            "UNIQUE email constraint",
            "INSERT INTO Student VALUES (99, 'Test', 'CS', 'aarav.sharma@edu.in', '2026-01-01');"
        ),
        (
            "CHECK course_fee >= 0 constraint",
            "INSERT INTO Course VALUES (999, 'Invalid Course', 'Test', -500.00);"
        ),
        (
            "CHECK enrollment status constraint",
            "INSERT INTO Enrollment VALUES (9999, 1, 106, '2026-02-01', 'UnknownStatus');"
        ),
        (
            "UNIQUE (student_id, course_id) constraint",
            "INSERT INTO Enrollment VALUES (9998, 1, 101, '2026-02-01', 'Active');"
        ),
        (
            "FOREIGN KEY enrollment_id on Payment",
            "INSERT INTO Payment VALUES (9999, 8888, 1000.00, '2026-02-01', 'Completed');"
        ),
        (
            "CHECK payment_status constraint",
            "INSERT INTO Payment VALUES (9998, 1017, 25000.00, '2026-02-01', 'InvalidPay');"
        ),
    ]
    cur = conn.cursor()
    for label, sql in tests:
        try:
            cur.execute(sql)
            raise AssertionError(f"Expected IntegrityError for: {label}")
        except sqlite3.IntegrityError as exc:
            lines.append(f"[PASS] {label} blocked -> {exc}")
    return "\n".join(lines)


def main() -> None:
    base_dir = Path(__file__).resolve().parent
    db_path = base_dir / "course_enrollment.db"
    if db_path.exists():
        db_path.unlink()

    output_chunks: list[str] = [
        "======================================================================",
        "Online Course Enrollment and Analytics Management System - SQL Output",
        "======================================================================",
    ]

    conn = sqlite3.connect(db_path)
    conn.isolation_level = None  # Explicit manual BEGIN / COMMIT / ROLLBACK
    try:
        conn.executescript((base_dir / "01_schema.sql").read_text(encoding="utf-8"))
        conn.executescript((base_dir / "02_seed.sql").read_text(encoding="utf-8"))

        cur = conn.cursor()

        # Verify record counts
        counts = {}
        for tbl in ("Student", "Course", "Enrollment", "Payment"):
            cur.execute(f"SELECT COUNT(*) FROM {tbl};")
            counts[tbl] = cur.fetchone()[0]
        assert counts["Student"] >= 10
        assert counts["Course"] >= 5
        assert counts["Enrollment"] >= 15
        assert counts["Payment"] >= 15
        output_chunks.append(
            f"\nSeed Counts Verified: Student={counts['Student']}, "
            f"Course={counts['Course']}, Enrollment={counts['Enrollment']}, "
            f"Payment={counts['Payment']}"
        )

        # Constraint tests
        output_chunks.append(verify_constraints(conn))

        # Task 3: WHERE
        cur.execute("""
            SELECT student_id, student_name, department, email, admission_date
            FROM Student
            WHERE department = 'Computer Science'
            ORDER BY student_id;
        """)
        output_chunks.append(format_table("Task 3: WHERE - Computer Science Students", cur))

        # Task 4: BETWEEN
        cur.execute("""
            SELECT course_id, course_name, category, course_fee
            FROM Course
            WHERE course_fee BETWEEN 5000.00 AND 20000.00
            ORDER BY course_fee ASC;
        """)
        output_chunks.append(format_table("Task 4: BETWEEN - Courses Fee 5,000 to 20,000", cur))

        # Task 5: INNER JOIN (multiple courses)
        cur.execute("""
            SELECT s.student_id, s.student_name, s.department,
                   COUNT(e.enrollment_id) AS courses_enrolled
            FROM Student s
            INNER JOIN Enrollment e ON s.student_id = e.student_id
            INNER JOIN Course c     ON e.course_id  = c.course_id
            GROUP BY s.student_id, s.student_name, s.department
            HAVING COUNT(e.enrollment_id) > 1
            ORDER BY courses_enrolled DESC, s.student_id ASC;
        """)
        output_chunks.append(format_table("Task 5a: INNER JOIN - Students Enrolled in Multiple Courses", cur))

        cur.execute("""
            SELECT s.student_id, s.student_name, c.course_name, e.enrollment_date, e.status
            FROM Student s
            INNER JOIN Enrollment e ON s.student_id = e.student_id
            INNER JOIN Course c     ON e.course_id  = c.course_id
            WHERE s.student_id IN (
                SELECT student_id
                FROM Enrollment
                GROUP BY student_id
                HAVING COUNT(enrollment_id) > 1
            )
            ORDER BY s.student_id ASC, e.enrollment_date ASC;
        """)
        output_chunks.append(format_table("Task 5b: INNER JOIN + Subquery - Multi-Course Details", cur))

        # Task 6: LEFT JOIN
        cur.execute("""
            SELECT s.student_id, s.student_name, s.department,
                   e.enrollment_id, c.course_name, e.enrollment_date, e.status AS enrollment_status
            FROM Student s
            LEFT JOIN Enrollment e ON s.student_id = e.student_id
            LEFT JOIN Course c     ON e.course_id  = c.course_id
            ORDER BY s.student_id ASC, c.course_id ASC;
        """)
        output_chunks.append(format_table("Task 6: LEFT JOIN - All Students Including Unenrolled", cur))

        # Task 7: GROUP BY + COUNT()
        cur.execute("""
            SELECT c.course_id, c.course_name, c.category, c.course_fee,
                   COUNT(e.enrollment_id) AS total_enrollments
            FROM Course c
            LEFT JOIN Enrollment e ON c.course_id = e.course_id
            GROUP BY c.course_id, c.course_name, c.category, c.course_fee
            ORDER BY total_enrollments DESC, c.course_id ASC;
        """)
        output_chunks.append(format_table("Task 7: GROUP BY + COUNT() - Course-wise Enrollment Report", cur))

        # Task 8: HAVING > 3
        cur.execute("""
            SELECT c.course_id, c.course_name, c.category,
                   COUNT(e.enrollment_id) AS total_enrollments
            FROM Course c
            INNER JOIN Enrollment e ON c.course_id = e.course_id
            GROUP BY c.course_id, c.course_name, c.category
            HAVING COUNT(e.enrollment_id) > 3
            ORDER BY total_enrollments DESC, c.course_id ASC;
        """)
        output_chunks.append(format_table("Task 8: HAVING - Courses with > 3 Enrollments", cur))

        # Task 9: SUM() revenue
        cur.execute("""
            SELECT COUNT(payment_id) AS successful_payments,
                   SUM(amount)       AS total_revenue_collected
            FROM Payment
            WHERE payment_status = 'Completed';
        """)
        output_chunks.append(format_table("Task 9: SUM() - Total Revenue from Successful Payments", cur))

        # Task 10: VIEW
        cur.execute("""
            SELECT student_name, course_name, enrollment_date, payment_status
            FROM v_student_enrollment_payment
            ORDER BY enrollment_date ASC, student_name ASC;
        """)
        output_chunks.append(format_table("Task 10: VIEW v_student_enrollment_payment", cur))

        # Task 11: INDEX EXPLAIN QUERY PLAN
        cur.execute("""
            EXPLAIN QUERY PLAN
            SELECT enrollment_id, student_id, course_id, enrollment_date, status
            FROM Enrollment
            WHERE student_id = 1;
        """)
        plan_text = format_table("Task 11: EXPLAIN QUERY PLAN (idx_enrollment_student_id)", cur)
        assert "idx_enrollment_student_id" in plan_text
        output_chunks.append(plan_text)

        # Task 13: Enrolled but not completed payment
        cur.execute("""
            SELECT s.student_id, s.student_name, s.email, c.course_name,
                   e.enrollment_id, e.enrollment_date, e.status AS enrollment_status,
                   COALESCE(p.payment_status, 'No Payment Record') AS payment_status
            FROM Enrollment e
            INNER JOIN Student s ON e.student_id    = s.student_id
            INNER JOIN Course c  ON e.course_id     = c.course_id
            LEFT JOIN Payment p  ON e.enrollment_id = p.enrollment_id
            WHERE p.payment_id IS NULL
               OR p.payment_status <> 'Completed'
            ORDER BY s.student_id ASC, e.enrollment_id ASC;
        """)
        output_chunks.append(format_table("Task 13: Enrolled Students with Incomplete/Missing Payment", cur))

        # Task 12: Transactions (COMMIT and ROLLBACK)
        output_chunks.append("\n=== Task 12a: Transaction COMMIT Demo ===")
        cur.execute("BEGIN TRANSACTION;")
        cur.execute("""
            INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status)
            VALUES (1018, 11, 105, '2026-02-01', 'Active');
        """)
        cur.execute("""
            INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status)
            VALUES (5017, 1018, 3500.00, '2026-02-01', 'Completed');
        """)
        cur.execute("COMMIT;")

        cur.execute("""
            SELECT s.student_name, c.course_name, e.enrollment_id,
                   e.status AS enrollment_status, p.amount, p.payment_status
            FROM Enrollment e
            INNER JOIN Student s ON e.student_id    = s.student_id
            INNER JOIN Course c  ON e.course_id     = c.course_id
            INNER JOIN Payment p ON e.enrollment_id = p.enrollment_id
            WHERE e.enrollment_id = 1018;
        """)
        output_chunks.append(format_table("After COMMIT: Enrollment 1018 & Payment 5017 Persisted", cur))

        output_chunks.append("\n=== Task 12b: Transaction ROLLBACK Demo ===")
        cur.execute("SELECT payment_id, amount, payment_status FROM Payment WHERE payment_id = 5015;")
        before = cur.fetchone()
        output_chunks.append(f"Before ROLLBACK tx: payment 5015 -> amount={before[1]}, status={before[2]}")

        cur.execute("BEGIN TRANSACTION;")
        cur.execute("""
            UPDATE Payment
            SET payment_status = 'Completed', amount = 99999.00
            WHERE payment_id = 5015;
        """)
        cur.execute("SELECT payment_id, amount, payment_status FROM Payment WHERE payment_id = 5015;")
        during = cur.fetchone()
        output_chunks.append(f"During uncommitted tx: payment 5015 -> amount={during[1]}, status={during[2]}")

        cur.execute("ROLLBACK;")
        cur.execute("SELECT payment_id, amount, payment_status FROM Payment WHERE payment_id = 5015;")
        after = cur.fetchone()
        assert after == before
        output_chunks.append(f"After ROLLBACK: payment 5015 restored -> amount={after[1]}, status={after[2]}")

    finally:
        conn.close()

    full_output = "\n".join(output_chunks) + "\n"
    (base_dir / "sample-output.txt").write_text(full_output, encoding="utf-8")
    print(full_output)


if __name__ == "__main__":
    main()
