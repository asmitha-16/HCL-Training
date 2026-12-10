"""
Mock 4 Runnable SQL Lab (using Python's built-in sqlite3 module).
Executes 01_schema.sql, 02_seed.sql, key queries, and live COMMIT / ROLLBACK demos.
"""

from pathlib import Path
import sqlite3


def print_rows(title: str, cursor: sqlite3.Cursor) -> None:
    print(f"\n=== {title} ===")
    columns = [desc[0] for desc in cursor.description]
    print(" | ".join(columns))
    print("-" * 50)
    for row in cursor.fetchall():
        print(" | ".join(str(v) for v in row))


def main() -> None:
    sql_dir = Path(__file__).resolve().parent
    db_path = sql_dir / "mock4_training.db"
    if db_path.exists():
        db_path.unlink()

    conn = sqlite3.connect(db_path)
    conn.isolation_level = None  # Explicit manual BEGIN / COMMIT / ROLLBACK control
    try:
        conn.executescript((sql_dir / "01_schema.sql").read_text(encoding="utf-8"))
        conn.executescript((sql_dir / "02_seed.sql").read_text(encoding="utf-8"))

        cur = conn.cursor()

        cur.execute("""
            SELECT s.student_name, c.course_name, e.mark
            FROM Enrollment e
            INNER JOIN Student s ON e.student_id = s.student_id
            INNER JOIN Course c  ON e.course_id  = c.course_id
            ORDER BY e.mark DESC, s.student_name ASC;
        """)
        print_rows("INNER JOIN: Student Names with Course Names", cur)

        cur.execute("""
            SELECT s.student_id, s.student_name
            FROM Student s
            LEFT JOIN Enrollment e ON s.student_id = e.student_id
            WHERE e.enrollment_id IS NULL;
        """)
        print_rows("LEFT JOIN: Students Not Enrolled Yet", cur)

        cur.execute("""
            SELECT c.course_name,
                   COUNT(e.enrollment_id) AS enrolled_count,
                   ROUND(AVG(e.mark), 2)  AS average_mark
            FROM Course c
            INNER JOIN Enrollment e ON c.course_id = e.course_id
            GROUP BY c.course_id, c.course_name
            HAVING AVG(e.mark) >= 70
            ORDER BY average_mark DESC;
        """)
        print_rows("GROUP BY + HAVING: Average Marks per Course (>= 70)", cur)

        # Demonstrate ROLLBACK
        print("\n=== Transaction Demo 1: ROLLBACK ===")
        cur.execute("SELECT mark FROM Enrollment WHERE enrollment_id = 1003;")
        print("Before transaction, enrollment 1003 mark =", cur.fetchone()[0])

        cur.execute("BEGIN TRANSACTION;")
        cur.execute("UPDATE Enrollment SET mark = 100 WHERE enrollment_id = 1003;")
        cur.execute("SELECT mark FROM Enrollment WHERE enrollment_id = 1003;")
        print("Inside uncommitted transaction, mark =", cur.fetchone()[0])

        cur.execute("ROLLBACK;")
        cur.execute("SELECT mark FROM Enrollment WHERE enrollment_id = 1003;")
        print("After ROLLBACK, mark =", cur.fetchone()[0])

        # Demonstrate COMMIT
        print("\n=== Transaction Demo 2: COMMIT ===")
        cur.execute("BEGIN TRANSACTION;")
        cur.execute("""
            INSERT INTO Enrollment (enrollment_id, student_id, course_id, mark, enrolled_on)
            VALUES (1007, 4, 104, 85, '2026-10-05');
        """)
        cur.execute("COMMIT;")

        cur.execute("""
            SELECT s.student_name, c.course_name, e.mark
            FROM Enrollment e
            INNER JOIN Student s ON e.student_id = s.student_id
            INNER JOIN Course c  ON e.course_id  = c.course_id
            WHERE e.enrollment_id = 1007;
        """)
        print_rows("After COMMIT: Newly Enrolled Student", cur)
    finally:
        conn.close()


if __name__ == "__main__":
    main()
