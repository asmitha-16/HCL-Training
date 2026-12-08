package com.hcl.assignment5;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Assignment 5: SQL and Database Lab Runner.
 *
 * Executes schema creation (Student, Course, Enrollment), inserts 12 students and 5 courses,
 * runs WHERE / IN / BETWEEN / LIKE, INNER JOIN / LEFT JOIN, GROUP BY / HAVING / COUNT / AVG,
 * and demonstrates COMMIT and ROLLBACK transactions via JDBC.
 */
public class SqlLabRunner {

    private static final String DEFAULT_URL = "jdbc:h2:mem:student_course_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";

    public static void main(String[] args) throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("DB_USER", "sa");
        String pass = System.getenv().getOrDefault("DB_PASS", "");

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            setupSchemaAndData(conn);
            runSelectQueries(conn);
            runJoinQueries(conn);
            runAggregateReport(conn);
            demonstrateTransactions(conn);
        }
    }

    private static void setupSchemaAndData(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("""
                    CREATE TABLE Student (
                        student_id      INT AUTO_INCREMENT PRIMARY KEY,
                        student_code    VARCHAR(12)  NOT NULL UNIQUE,
                        full_name       VARCHAR(80)  NOT NULL,
                        email           VARCHAR(100) NOT NULL UNIQUE,
                        department      VARCHAR(50)  NOT NULL,
                        enrollment_year INT          NOT NULL CHECK (enrollment_year BETWEEN 2020 AND 2030)
                    )
                    """);
            st.execute("""
                    CREATE TABLE Course (
                        course_id   INT AUTO_INCREMENT PRIMARY KEY,
                        course_code VARCHAR(12) NOT NULL UNIQUE,
                        course_name VARCHAR(80) NOT NULL,
                        credits     INT         NOT NULL CHECK (credits BETWEEN 1 AND 6),
                        instructor  VARCHAR(80) NOT NULL
                    )
                    """);
            st.execute("""
                    CREATE TABLE Enrollment (
                        enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
                        student_id    INT  NOT NULL,
                        course_id     INT  NOT NULL,
                        enrolled_date DATE NOT NULL,
                        marks         INT  NOT NULL CHECK (marks BETWEEN 0 AND 100),
                        CONSTRAINT uq_student_course UNIQUE (student_id, course_id),
                        CONSTRAINT fk_enroll_student FOREIGN KEY (student_id) REFERENCES Student(student_id),
                        CONSTRAINT fk_enroll_course  FOREIGN KEY (course_id)  REFERENCES Course(course_id)
                    )
                    """);

            st.execute("""
                    INSERT INTO Student (student_code, full_name, email, department, enrollment_year) VALUES
                    ('STU-001', 'Aarav Sharma',    'aarav.sharma@hcl.edu',    'Computer Science', 2024),
                    ('STU-002', 'Diya Nair',       'diya.nair@hcl.edu',       'Information Tech', 2024),
                    ('STU-003', 'Karthik Rajan',   'karthik.rajan@hcl.edu',   'Computer Science', 2024),
                    ('STU-004', 'Meera Krishnan',  'meera.krishnan@hcl.edu',  'Data Science',     2023),
                    ('STU-005', 'Rohan Verma',     'rohan.verma@hcl.edu',     'Electronics',      2023),
                    ('STU-006', 'Sneha Iyer',      'sneha.iyer@hcl.edu',      'Computer Science', 2024),
                    ('STU-007', 'Vikram Menon',    'vikram.menon@hcl.edu',    'Information Tech', 2023),
                    ('STU-008', 'Ananya Gupta',    'ananya.gupta@hcl.edu',    'Data Science',     2024),
                    ('STU-009', 'Pranav Patel',    'pranav.patel@hcl.edu',    'Computer Science', 2022),
                    ('STU-010', 'Kavya Reddy',     'kavya.reddy@hcl.edu',     'Data Science',     2024),
                    ('STU-011', 'Siddharth Das',   'siddharth.das@hcl.edu',   'Electronics',      2023),
                    ('STU-012', 'Nithya Balaji',   'nithya.balaji@hcl.edu',   'Information Tech', 2024)
                    """);

            st.execute("""
                    INSERT INTO Course (course_code, course_name, credits, instructor) VALUES
                    ('CS101', 'Modern Java Programming',   4, 'Dr. Ramesh Kumar'),
                    ('CS102', 'Relational Databases',      4, 'Prof. Lakshmi Narayanan'),
                    ('CS103', 'Data Structures',           4, 'Dr. Arvind Swamy'),
                    ('CS104', 'Spring Boot Microservices', 3, 'Prof. Priya Sundaram'),
                    ('CS105', 'Cloud Computing Basics',    3, 'Dr. Vivek Malhotra')
                    """);

            st.execute("""
                    INSERT INTO Enrollment (student_id, course_id, enrolled_date, marks) VALUES
                    (1, 1, '2026-01-10', 92), (1, 2, '2026-01-11', 88),
                    (2, 1, '2026-01-10', 74), (3, 1, '2026-01-12', 81),
                    (3, 3, '2026-01-13', 79), (4, 2, '2026-01-12', 95),
                    (4, 4, '2026-01-14', 86), (5, 3, '2026-01-15', 64),
                    (6, 1, '2026-01-15', 85), (6, 2, '2026-01-16', 90),
                    (7, 3, '2026-01-16', 72), (8, 2, '2026-01-17', 78),
                    (8, 4, '2026-01-18', 84), (9, 4, '2026-01-18', 91),
                    (10, 2, '2026-01-19', 69), (11, 5, '2026-01-20', 77)
                    """);
        }
    }

    private static void runSelectQueries(Connection conn) throws SQLException {
        printQuery(conn, "Q3a (WHERE): Students in Computer Science",
                "SELECT student_code, full_name, department, enrollment_year FROM Student WHERE department = 'Computer Science' ORDER BY student_code");

        printQuery(conn, "Q3b (IN): Courses CS101, CS103, CS105",
                "SELECT course_code, course_name, credits, instructor FROM Course WHERE course_code IN ('CS101', 'CS103', 'CS105') ORDER BY course_code");

        printQuery(conn, "Q3c (BETWEEN): Enrollments with Marks BETWEEN 70 AND 90",
                "SELECT e.enrollment_id, s.student_code, c.course_code, e.marks FROM Enrollment e JOIN Student s ON e.student_id = s.student_id JOIN Course c ON e.course_id = c.course_id WHERE e.marks BETWEEN 70 AND 90 ORDER BY e.marks DESC, s.student_code");

        printQuery(conn, "Q3d (LIKE): Students whose full_name LIKE 'A%'",
                "SELECT student_code, full_name, email, department FROM Student WHERE full_name LIKE 'A%' ORDER BY full_name");
    }

    private static void runJoinQueries(Connection conn) throws SQLException {
        printQuery(conn, "Q4a (INNER JOIN): Enrolled Student-Course Records",
                "SELECT s.student_code, s.full_name, c.course_code, c.course_name, e.marks FROM Student s INNER JOIN Enrollment e ON s.student_id = e.student_id INNER JOIN Course c ON e.course_id = c.course_id ORDER BY s.student_code, c.course_code");

        printQuery(conn, "Q4b (LEFT JOIN): All Students Including Unenrolled (STU-012 = NULL)",
                "SELECT s.student_code, s.full_name, c.course_code, c.course_name, e.marks FROM Student s LEFT JOIN Enrollment e ON s.student_id = e.student_id LEFT JOIN Course c ON e.course_id = c.course_id ORDER BY s.student_code, c.course_code");
    }

    private static void runAggregateReport(Connection conn) throws SQLException {
        printQuery(conn, "Q5 (GROUP BY, HAVING, COUNT, AVG): Course-Wise Report (COUNT >= 2)",
                "SELECT c.course_code, c.course_name, COUNT(e.enrollment_id) AS enrolled_students, ROUND(AVG(CAST(e.marks AS DOUBLE)), 2) AS average_marks FROM Course c INNER JOIN Enrollment e ON c.course_id = e.course_id GROUP BY c.course_id, c.course_code, c.course_name HAVING COUNT(e.enrollment_id) >= 2 ORDER BY average_marks DESC");
    }

    private static void demonstrateTransactions(Connection conn) throws SQLException {
        // 1. COMMIT demo
        conn.setAutoCommit(false);
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("INSERT INTO Enrollment (student_id, course_id, enrolled_date, marks) VALUES (12, 5, '2026-01-25', 82)");
            conn.commit();
        }
        printQuery(conn, "Q6a (Transaction COMMIT): Persisted Enrollment for STU-012",
                "SELECT s.student_code, s.full_name, c.course_code, e.marks FROM Enrollment e JOIN Student s ON e.student_id = s.student_id JOIN Course c ON e.course_id = c.course_id WHERE s.student_code = 'STU-012'");

        // 2. ROLLBACK demo
        printQuery(conn, "Q6b-1 (Before ROLLBACK Tx): STU-001 Original Marks",
                "SELECT student_id, course_id, marks AS marks_before FROM Enrollment WHERE student_id = 1 ORDER BY course_id");

        try (Statement st = conn.createStatement()) {
            st.executeUpdate("UPDATE Enrollment SET marks = 0 WHERE student_id = 1");
            printQuery(conn, "Q6b-2 (Inside Tx Before ROLLBACK): Temporary Marks = 0",
                    "SELECT student_id, course_id, marks AS marks_during_tx FROM Enrollment WHERE student_id = 1 ORDER BY course_id");
            conn.rollback();
        }
        conn.setAutoCommit(true);

        printQuery(conn, "Q6b-3 (After ROLLBACK): Original Marks Restored (92, 88)",
                "SELECT student_id, course_id, marks AS marks_after_rollback FROM Enrollment WHERE student_id = 1 ORDER BY course_id");
    }

    private static void printQuery(Connection conn, String title, String sql) throws SQLException {
        System.out.println("=== " + title + " ===");
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            int[] widths = new int[cols];
            String[] headers = new String[cols];
            for (int i = 0; i < cols; i++) {
                headers[i] = meta.getColumnLabel(i + 1);
                widths[i] = headers[i].length();
            }
            List<String[]> rows = new ArrayList<>();
            while (rs.next()) {
                String[] row = new String[cols];
                for (int i = 0; i < cols; i++) {
                    Object val = rs.getObject(i + 1);
                    row[i] = val == null ? "NULL" : val.toString();
                    widths[i] = Math.max(widths[i], row[i].length());
                }
                rows.add(row);
            }
            String sep = buildSeparator(widths);
            System.out.println(sep);
            System.out.println(formatRow(headers, widths));
            System.out.println(sep);
            for (String[] row : rows) {
                System.out.println(formatRow(row, widths));
            }
            System.out.println(sep);
            System.out.println("(" + rows.size() + " row(s))");
            System.out.println();
        }
    }

    private static String buildSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        return sb.toString();
    }

    private static String formatRow(String[] values, int[] widths) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < values.length; i++) {
            sb.append(" ").append(String.format("%-" + widths[i] + "s", values[i])).append(" |");
        }
        return sb.toString();
    }
}
