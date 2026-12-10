-- =============================================================================
-- Question 2: Online Course Enrollment and Analytics Management System
-- File: 01_schema.sql
-- Description: Creates tables (Student, Course, Enrollment, Payment) with
--              Primary Keys, Foreign Keys, UNIQUE, CHECK constraints,
--              performance INDEXes, and a reporting VIEW.
-- Compatible with SQLite 3 and standard SQL (MySQL 8.0+ / PostgreSQL).
-- =============================================================================

PRAGMA foreign_keys = ON;

DROP VIEW IF EXISTS v_student_enrollment_payment;
DROP TABLE IF EXISTS Payment;
DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Student;

-- -----------------------------------------------------------------------------
-- 1. Student Table
-- -----------------------------------------------------------------------------
CREATE TABLE Student (
    student_id     INT          PRIMARY KEY,
    student_name   VARCHAR(100) NOT NULL CHECK (LENGTH(TRIM(student_name)) > 0),
    department     VARCHAR(50)  NOT NULL CHECK (LENGTH(TRIM(department)) > 0),
    email          VARCHAR(100) NOT NULL UNIQUE CHECK (email LIKE '%@%.%'),
    admission_date DATE         NOT NULL
);

-- -----------------------------------------------------------------------------
-- 2. Course Table
-- -----------------------------------------------------------------------------
CREATE TABLE Course (
    course_id   INT           PRIMARY KEY,
    course_name VARCHAR(100)  NOT NULL CHECK (LENGTH(TRIM(course_name)) > 0),
    category    VARCHAR(50)   NOT NULL CHECK (LENGTH(TRIM(category)) > 0),
    course_fee  DECIMAL(10,2) NOT NULL CHECK (course_fee >= 0)
);

-- -----------------------------------------------------------------------------
-- 3. Enrollment Table
-- -----------------------------------------------------------------------------
CREATE TABLE Enrollment (
    enrollment_id   INT         PRIMARY KEY,
    student_id      INT         NOT NULL,
    course_id       INT         NOT NULL,
    enrollment_date DATE        NOT NULL,
    status          VARCHAR(20) NOT NULL CHECK (status IN ('Active', 'Completed', 'Dropped', 'Pending')),
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id)
        REFERENCES Student(student_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id)
        REFERENCES Course(course_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- -----------------------------------------------------------------------------
-- 4. Payment Table
-- -----------------------------------------------------------------------------
CREATE TABLE Payment (
    payment_id     INT           PRIMARY KEY,
    enrollment_id  INT           NOT NULL UNIQUE,
    amount         DECIMAL(10,2) NOT NULL CHECK (amount >= 0),
    payment_date   DATE          NOT NULL,
    payment_status VARCHAR(20)   NOT NULL CHECK (payment_status IN ('Completed', 'Pending', 'Failed', 'Refunded')),
    CONSTRAINT fk_payment_enrollment FOREIGN KEY (enrollment_id)
        REFERENCES Enrollment(enrollment_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

-- -----------------------------------------------------------------------------
-- 5. Indexes to Improve Student Enrollment Search Performance
-- -----------------------------------------------------------------------------
CREATE INDEX idx_enrollment_student_id ON Enrollment(student_id);
CREATE INDEX idx_enrollment_course_id  ON Enrollment(course_id);
CREATE INDEX idx_payment_status        ON Payment(payment_status);

-- -----------------------------------------------------------------------------
-- 6. View: Student Name, Course Name, Enrollment Date, and Payment Status
-- -----------------------------------------------------------------------------
CREATE VIEW v_student_enrollment_payment AS
SELECT s.student_id,
       s.student_name,
       c.course_name,
       e.enrollment_date,
       COALESCE(p.payment_status, 'Not Initiated') AS payment_status
FROM Enrollment e
INNER JOIN Student s ON e.student_id    = s.student_id
INNER JOIN Course c  ON e.course_id     = c.course_id
LEFT JOIN Payment p  ON e.enrollment_id = p.enrollment_id;
