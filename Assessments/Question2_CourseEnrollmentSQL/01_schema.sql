-- =============================================================================
-- Question 2: Online Course Enrollment and Analytics Management System
-- File: 01_schema.sql
-- Description: Schema definition for Student, Course, Enrollment, Payment,
--              INDEX idx_student_enrollment, and VIEW StudentCoursePayment.
-- =============================================================================

PRAGMA foreign_keys = ON;

DROP VIEW IF EXISTS StudentCoursePayment;
DROP TABLE IF EXISTS Payment;
DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Student;

CREATE TABLE Student (
    student_id     INT PRIMARY KEY,
    student_name   VARCHAR(100) NOT NULL,
    department     VARCHAR(50)  NOT NULL,
    email          VARCHAR(100) UNIQUE,
    admission_date DATE
);

CREATE TABLE Course (
    course_id   INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category    VARCHAR(50),
    course_fee  DECIMAL(10,2) CHECK (course_fee >= 0)
);

CREATE TABLE Enrollment (
    enrollment_id   INT PRIMARY KEY,
    student_id      INT,
    course_id       INT,
    enrollment_date DATE,
    status          VARCHAR(20)
        CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),
    FOREIGN KEY (student_id) REFERENCES Student(student_id),
    FOREIGN KEY (course_id)  REFERENCES Course(course_id)
);

CREATE TABLE Payment (
    payment_id     INT PRIMARY KEY,
    enrollment_id  INT,
    amount         DECIMAL(10,2) CHECK (amount >= 0),
    payment_date   DATE,
    payment_status VARCHAR(20)
        CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED')),
    FOREIGN KEY (enrollment_id) REFERENCES Enrollment(enrollment_id)
);

CREATE INDEX idx_student_enrollment
ON Enrollment(student_id);

CREATE VIEW StudentCoursePayment AS
SELECT
    s.student_name,
    c.course_name,
    e.enrollment_date,
    p.payment_status
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id
INNER JOIN Payment p
    ON e.enrollment_id = p.enrollment_id;
