-- =============================================================================
-- Assignment 5: SQL and Database (MySQL 8.0)
-- Test Database: student_course_db
-- Tables: Student, Course, Enrollment (PKs, FKs, UNIQUE, CHECK constraints)
-- =============================================================================

DROP DATABASE IF EXISTS student_course_db;
CREATE DATABASE student_course_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE student_course_db;

-- -----------------------------------------------------------------------------
-- 1. DDL: Student, Course, and Enrollment Tables
-- -----------------------------------------------------------------------------
CREATE TABLE Student (
    student_id      INT AUTO_INCREMENT PRIMARY KEY,
    student_code    VARCHAR(12)  NOT NULL UNIQUE,
    full_name       VARCHAR(80)  NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    department      VARCHAR(50)  NOT NULL,
    enrollment_year INT          NOT NULL CHECK (enrollment_year BETWEEN 2020 AND 2030)
) ENGINE=InnoDB;

CREATE TABLE Course (
    course_id   INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(12) NOT NULL UNIQUE,
    course_name VARCHAR(80) NOT NULL,
    credits     INT         NOT NULL CHECK (credits BETWEEN 1 AND 6),
    instructor  VARCHAR(80) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE Enrollment (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id    INT  NOT NULL,
    course_id     INT  NOT NULL,
    enrolled_date DATE NOT NULL,
    marks         INT  NOT NULL CHECK (marks BETWEEN 0 AND 100),
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id),
    CONSTRAINT fk_enroll_student FOREIGN KEY (student_id) REFERENCES Student(student_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_enroll_course FOREIGN KEY (course_id) REFERENCES Course(course_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 2. DML: Insert 12 Students and 5 Courses (+ Enrollments)
-- -----------------------------------------------------------------------------
INSERT INTO Student (student_code, full_name, email, department, enrollment_year) VALUES
('STU-001', 'Aarav Sharma',    'aarav.sharma@hcl.edu',    'Computer Science',     2024),
('STU-002', 'Diya Nair',       'diya.nair@hcl.edu',       'Information Tech',     2024),
('STU-003', 'Karthik Rajan',   'karthik.rajan@hcl.edu',   'Computer Science',     2024),
('STU-004', 'Meera Krishnan',  'meera.krishnan@hcl.edu',  'Data Science',         2023),
('STU-005', 'Rohan Verma',     'rohan.verma@hcl.edu',     'Electronics',          2023),
('STU-006', 'Sneha Iyer',      'sneha.iyer@hcl.edu',      'Computer Science',     2024),
('STU-007', 'Vikram Menon',    'vikram.menon@hcl.edu',    'Information Tech',     2023),
('STU-008', 'Ananya Gupta',    'ananya.gupta@hcl.edu',    'Data Science',         2024),
('STU-009', 'Pranav Patel',    'pranav.patel@hcl.edu',    'Computer Science',     2022),
('STU-010', 'Kavya Reddy',     'kavya.reddy@hcl.edu',     'Data Science',         2024),
('STU-011', 'Siddharth Das',   'siddharth.das@hcl.edu',   'Electronics',          2023),
('STU-012', 'Nithya Balaji',   'nithya.balaji@hcl.edu',   'Information Tech',     2024);

INSERT INTO Course (course_code, course_name, credits, instructor) VALUES
('CS101', 'Modern Java Programming', 4, 'Dr. Ramesh Kumar'),
('CS102', 'Relational Databases',    4, 'Prof. Lakshmi Narayanan'),
('CS103', 'Data Structures',         4, 'Dr. Arvind Swamy'),
('CS104', 'Spring Boot Microservices',3, 'Prof. Priya Sundaram'),
('CS105', 'Cloud Computing Basics',  3, 'Dr. Vivek Malhotra');

-- Note: STU-012 is intentionally left unenrolled before transaction demo;
-- CS105 intentionally has 1 enrollment initially to demonstrate HAVING COUNT >= 2.
INSERT INTO Enrollment (student_id, course_id, enrolled_date, marks) VALUES
(1, 1, '2026-01-10', 92),
(1, 2, '2026-01-11', 88),
(2, 1, '2026-01-10', 74),
(3, 1, '2026-01-12', 81),
(3, 3, '2026-01-13', 79),
(4, 2, '2026-01-12', 95),
(4, 4, '2026-01-14', 86),
(5, 3, '2026-01-15', 64),
(6, 1, '2026-01-15', 85),
(6, 2, '2026-01-16', 90),
(7, 3, '2026-01-16', 72),
(8, 2, '2026-01-17', 78),
(8, 4, '2026-01-18', 84),
(9, 4, '2026-01-18', 91),
(10, 2, '2026-01-19', 69),
(11, 5, '2026-01-20', 77);

-- -----------------------------------------------------------------------------
-- 3. SELECT Queries: WHERE, IN, BETWEEN, LIKE
-- -----------------------------------------------------------------------------

-- Q3a (WHERE): Students in Computer Science
SELECT student_code, full_name, department, enrollment_year
FROM Student
WHERE department = 'Computer Science'
ORDER BY student_code;

-- Q3b (IN): Courses matching selected course codes
SELECT course_code, course_name, credits, instructor
FROM Course
WHERE course_code IN ('CS101', 'CS103', 'CS105')
ORDER BY course_code;

-- Q3c (BETWEEN): Enrollments with marks between 70 and 90 (inclusive)
SELECT e.enrollment_id, s.student_code, c.course_code, e.marks
FROM Enrollment e
JOIN Student s ON e.student_id = s.student_id
JOIN Course c  ON e.course_id  = c.course_id
WHERE e.marks BETWEEN 70 AND 90
ORDER BY e.marks DESC, s.student_code;

-- Q3d (LIKE): Students whose full name starts with 'A'
SELECT student_code, full_name, email, department
FROM Student
WHERE full_name LIKE 'A%'
ORDER BY full_name;

-- -----------------------------------------------------------------------------
-- 4. JOIN Queries: INNER JOIN and LEFT JOIN
-- -----------------------------------------------------------------------------

-- Q4a (INNER JOIN): Only students who have course enrollments
SELECT s.student_code, s.full_name, c.course_code, c.course_name, e.marks
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
INNER JOIN Course c     ON e.course_id  = c.course_id
ORDER BY s.student_code, c.course_code;

-- Q4b (LEFT JOIN): All students, including unenrolled students (NULL course)
SELECT s.student_code, s.full_name, c.course_code, c.course_name, e.marks
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
LEFT JOIN Course c     ON e.course_id  = c.course_id
ORDER BY s.student_code, c.course_code;

-- -----------------------------------------------------------------------------
-- 5. Aggregation Report: GROUP BY, HAVING, COUNT, AVG
-- -----------------------------------------------------------------------------

-- Q5: Course-wise report for courses with at least 2 enrolled students
SELECT c.course_code,
       c.course_name,
       COUNT(e.enrollment_id) AS enrolled_students,
       ROUND(AVG(e.marks), 2) AS average_marks
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_code, c.course_name
HAVING COUNT(e.enrollment_id) >= 2
ORDER BY average_marks DESC;

-- -----------------------------------------------------------------------------
-- 6. Transaction Demonstration: COMMIT and ROLLBACK
-- -----------------------------------------------------------------------------

-- Q6a (COMMIT): Persist new enrollment for STU-012 in CS105
START TRANSACTION;
INSERT INTO Enrollment (student_id, course_id, enrolled_date, marks)
VALUES (12, 5, '2026-01-25', 82);
COMMIT;

SELECT s.student_code, s.full_name, c.course_code, e.marks
FROM Enrollment e
JOIN Student s ON e.student_id = s.student_id
JOIN Course c  ON e.course_id  = c.course_id
WHERE s.student_code = 'STU-012';

-- Q6b (ROLLBACK): Accidental marks wipe safely undone
SELECT student_id, course_id, marks AS marks_before
FROM Enrollment
WHERE student_id = 1;

START TRANSACTION;
UPDATE Enrollment
SET marks = 0
WHERE student_id = 1;
-- Inside transaction before rollback: marks temporarily 0
SELECT student_id, course_id, marks AS marks_during_tx
FROM Enrollment
WHERE student_id = 1;
ROLLBACK;

-- After rollback: original marks (92, 88) restored
SELECT student_id, course_id, marks AS marks_after_rollback
FROM Enrollment
WHERE student_id = 1;
