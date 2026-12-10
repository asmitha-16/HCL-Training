"""
Automated SQL Verification & Output Runner
Question 2: Online Course Enrollment and Analytics Management System (CourseManagement)

Executes 01_schema.sql, 02_seed.sql, all 17 assignment sections (WHERE, BETWEEN,
INNER JOIN, LEFT JOIN, GROUP BY + COUNT, HAVING, SUM, VIEW StudentCoursePayment,
INDEX idx_student_enrollment, ROLLBACK/COMMIT transactions, incomplete payments,
and CRUD operations), and saves sample-output.txt.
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
    lines = ["\n=== Constraint Verification (PK, FK, UNIQUE, CHECK) ==="]
    tests = [
        (
            "UNIQUE email constraint",
            "INSERT INTO Student VALUES (99, 'Test User', 'CSE', 'arun@gmail.com', '2025-07-01');"
        ),
        (
            "CHECK course_fee >= 0 constraint",
            "INSERT INTO Course VALUES (999, 'Invalid Course', 'Test', -100);"
        ),
        (
            "CHECK Enrollment status IN ('ACTIVE','COMPLETED','CANCELLED')",
            "INSERT INTO Enrollment VALUES (9999, 1, 105, '2025-07-26', 'INVALID');"
        ),
        (
            "FOREIGN KEY Enrollment.student_id -> Student(student_id)",
            "INSERT INTO Enrollment VALUES (9998, 999, 101, '2025-07-26', 'ACTIVE');"
        ),
        (
            "CHECK Payment payment_status IN ('SUCCESS','PENDING','FAILED')",
            "INSERT INTO Payment VALUES (9999, 1001, 8000, '2025-07-26', 'UNKNOWN');"
        ),
        (
            "FOREIGN KEY Payment.enrollment_id -> Enrollment(enrollment_id)",
            "INSERT INTO Payment VALUES (9998, 8888, 5000, '2025-07-26', 'SUCCESS');"
        ),
    ]
    cur = conn.cursor()
    for label, sql in tests:
        try:
            cur.execute(sql)
            raise AssertionError(f"Expected IntegrityError for: {label}")
        except sqlite3.IntegrityError as exc:
            lines.append(f"[PASS] {label} -> {exc}")
    return "\n".join(lines)


def main() -> None:
    base_dir = Path(__file__).resolve().parent
    db_path = base_dir / "course_management.db"
    if db_path.exists():
        db_path.unlink()

    output_chunks: list[str] = [
        "======================================================================",
        "CourseManagement - Online Course Enrollment & Analytics SQL Output",
        "======================================================================",
    ]

    conn = sqlite3.connect(db_path)
    conn.isolation_level = None  # Explicit BEGIN TRANSACTION / COMMIT / ROLLBACK
    try:
        conn.executescript((base_dir / "01_schema.sql").read_text(encoding="utf-8"))
        conn.executescript((base_dir / "02_seed.sql").read_text(encoding="utf-8"))

        cur = conn.cursor()

        # Section 17: Verify record counts
        counts = {}
        for tbl in ("Student", "Course", "Enrollment", "Payment"):
            cur.execute(f"SELECT COUNT(*) FROM {tbl};")
            counts[tbl] = cur.fetchone()[0]
        assert counts == {"Student": 10, "Course": 5, "Enrollment": 15, "Payment": 15}
        total_records = sum(counts.values())
        assert total_records == 45
        output_chunks.append(
            f"\nRecord Counts Verified: Student={counts['Student']}, "
            f"Course={counts['Course']}, Enrollment={counts['Enrollment']}, "
            f"Payment={counts['Payment']} (Total={total_records})"
        )

        # Constraint tests
        output_chunks.append(verify_constraints(conn))

        # 4. WHERE
        cur.execute("SELECT * FROM Student WHERE department = 'CSE';")
        output_chunks.append(format_table("4. WHERE - Students in CSE Department", cur))

        # 5. BETWEEN
        cur.execute("SELECT * FROM Course WHERE course_fee BETWEEN 5000 AND 20000;")
        output_chunks.append(format_table("5. BETWEEN - Courses with Fees 5,000 to 20,000", cur))

        # 6. INNER JOIN (multiple courses)
        cur.execute("""
            SELECT s.student_id, s.student_name, COUNT(e.course_id) AS total_courses
            FROM Student s
            INNER JOIN Enrollment e ON s.student_id = e.student_id
            GROUP BY s.student_id, s.student_name
            HAVING COUNT(e.course_id) > 1;
        """)
        output_chunks.append(format_table("6. INNER JOIN - Students Enrolled in Multiple Courses", cur))

        # 7. LEFT JOIN
        cur.execute("""
            SELECT s.student_id, s.student_name, e.enrollment_id, e.course_id
            FROM Student s
            LEFT JOIN Enrollment e ON s.student_id = e.student_id;
        """)
        output_chunks.append(format_table("7. LEFT JOIN - All Students Including Unenrolled", cur))

        # 8. GROUP BY and COUNT()
        cur.execute("""
            SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS total_enrollments
            FROM Course c
            LEFT JOIN Enrollment e ON c.course_id = e.course_id
            GROUP BY c.course_id, c.course_name;
        """)
        output_chunks.append(format_table("8. GROUP BY & COUNT() - Course-Wise Enrollment Report", cur))

        # 9. HAVING > 3
        cur.execute("""
            SELECT c.course_name, COUNT(e.enrollment_id) AS total_enrollments
            FROM Course c
            INNER JOIN Enrollment e ON c.course_id = e.course_id
            GROUP BY c.course_id, c.course_name
            HAVING COUNT(e.enrollment_id) > 3;
        """)
        output_chunks.append(format_table("9. HAVING - Courses with > 3 Enrollments", cur))

        # 10. SUM()
        cur.execute("SELECT SUM(amount) AS total_revenue FROM Payment WHERE payment_status = 'SUCCESS';")
        rev_table = format_table("10. SUM() - Total Revenue from Successful Payments", cur)
        assert "112000" in rev_table
        output_chunks.append(rev_table)

        # 11. VIEW
        cur.execute("SELECT * FROM StudentCoursePayment;")
        output_chunks.append(format_table("11. VIEW - StudentCoursePayment", cur))

        # 12. INDEX
        cur.execute("EXPLAIN QUERY PLAN SELECT * FROM Enrollment WHERE student_id = 1;")
        plan = format_table("12. INDEX - EXPLAIN QUERY PLAN (idx_student_enrollment)", cur)
        assert "idx_student_enrollment" in plan
        output_chunks.append(plan)

        cur.execute("SELECT * FROM Enrollment WHERE student_id = 1;")
        output_chunks.append(format_table("12b. Indexed Lookup - Enrollment WHERE student_id = 1", cur))

        # 13. Transactions: ROLLBACK and COMMIT
        output_chunks.append("\n=== 13a. Transaction ROLLBACK Demo ===")
        cur.execute("SELECT payment_id, payment_status FROM Payment WHERE payment_id = 2001;")
        before = cur.fetchone()
        output_chunks.append(f"Before ROLLBACK: payment_id={before[0]}, status={before[1]}")

        cur.execute("BEGIN TRANSACTION;")
        cur.execute("UPDATE Payment SET payment_status = 'FAILED' WHERE payment_id = 2001;")
        cur.execute("SELECT payment_id, payment_status FROM Payment WHERE payment_id = 2001;")
        during = cur.fetchone()
        output_chunks.append(f"Inside uncommitted tx: payment_id={during[0]}, status={during[1]}")

        cur.execute("ROLLBACK;")
        cur.execute("SELECT payment_id, payment_status FROM Payment WHERE payment_id = 2001;")
        after_rb = cur.fetchone()
        assert after_rb == before
        output_chunks.append(f"After ROLLBACK: payment_id={after_rb[0]}, status={after_rb[1]}")

        output_chunks.append("\n=== 13b. Transaction COMMIT Demo ===")
        cur.execute("BEGIN TRANSACTION;")
        cur.execute("UPDATE Payment SET payment_status = 'SUCCESS' WHERE payment_id = 2001;")
        cur.execute("COMMIT;")
        cur.execute("SELECT payment_id, payment_status FROM Payment WHERE payment_id = 2001;")
        after_commit = cur.fetchone()
        assert after_commit[1] == "SUCCESS"
        output_chunks.append(f"After COMMIT: payment_id={after_commit[0]}, status={after_commit[1]}")

        # 14. Enrolled but not completed payment
        cur.execute("""
            SELECT s.student_id, s.student_name, c.course_name, e.enrollment_date, p.payment_status
            FROM Student s
            INNER JOIN Enrollment e ON s.student_id = e.student_id
            INNER JOIN Course c     ON e.course_id  = c.course_id
            INNER JOIN Payment p    ON e.enrollment_id = p.enrollment_id
            WHERE p.payment_status <> 'SUCCESS';
        """)
        output_chunks.append(format_table("14. Enrolled Students with Incomplete Payment (<> 'SUCCESS')", cur))

        # 15. CRUD Operations Demo
        output_chunks.append("\n=== 15. Additional CRUD Operations Demo ===")
        cur.execute("INSERT INTO Student VALUES (11, 'Sanjay Kumar', 'CSE', 'sanjay@gmail.com', '2025-07-10');")
        cur.execute("SELECT * FROM Student WHERE student_id = 11;")
        output_chunks.append(format_table("CRUD - CREATE & READ (student_id = 11)", cur))

        cur.execute("UPDATE Student SET department = 'IT' WHERE student_id = 11;")
        cur.execute("SELECT * FROM Student WHERE student_id = 11;")
        output_chunks.append(format_table("CRUD - UPDATE department -> 'IT'", cur))

        cur.execute("DELETE FROM Student WHERE student_id = 11;")
        cur.execute("SELECT COUNT(*) FROM Student;")
        assert cur.fetchone()[0] == 10
        output_chunks.append("CRUD - DELETE student_id = 11 -> Student count restored to 10.")

    finally:
        conn.close()

    full_output = "\n".join(output_chunks) + "\n"
    (base_dir / "sample-output.txt").write_text(full_output, encoding="utf-8")
    print(full_output)


if __name__ == "__main__":
    main()
