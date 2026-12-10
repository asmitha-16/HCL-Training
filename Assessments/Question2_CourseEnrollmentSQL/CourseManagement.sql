-- =============================================================================
-- Online Course Enrollment and Analytics Management System (MySQL 8.0)
-- Execute directly in MySQL Workbench or MySQL CLI.
-- =============================================================================

-- 1. Create Database
DROP DATABASE IF EXISTS CourseManagement;
CREATE DATABASE CourseManagement;
USE CourseManagement;

-- 2. Create the Four Tables
CREATE TABLE Student (
    student_id     INT PRIMARY KEY,
    student_name   VARCHAR(100) NOT NULL,
    department     VARCHAR(50) NOT NULL,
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

-- 3. Insert Sample Records
-- A. Insert 10 Student Records
INSERT INTO Student VALUES
(1,  'Arun Kumar',   'CSE',  'arun@gmail.com',      '2025-06-10'),
(2,  'Priya Sharma', 'IT',   'priya@gmail.com',     '2025-06-12'),
(3,  'Karthik Raj',  'ECE',  'karthik@gmail.com',   '2025-06-15'),
(4,  'Divya S',      'CSE',  'divya@gmail.com',     '2025-06-18'),
(5,  'Rahul M',      'IT',   'rahul@gmail.com',     '2025-06-20'),
(6,  'Sneha R',      'AIML', 'sneha@gmail.com',     '2025-06-22'),
(7,  'Vijay K',      'ECE',  'vijay@gmail.com',     '2025-06-25'),
(8,  'Anitha P',     'CSE',  'anitha@gmail.com',    '2025-06-28'),
(9,  'Manoj S',      'AIML', 'manoj@gmail.com',     '2025-07-01'),
(10, 'Keerthana R',  'IT',   'keerthana@gmail.com', '2025-07-05');

-- B. Insert 5 Course Records
INSERT INTO Course VALUES
(101, 'Java Programming',    'Programming',  8000),
(102, 'Python Programming',  'Programming', 12000),
(103, 'Database Management', 'Database',     6000),
(104, 'Web Development',     'Development', 15000),
(105, 'Machine Learning',    'AI',          20000);

-- C. Insert 15 Enrollment Records
INSERT INTO Enrollment VALUES
(1001, 1,  101, '2025-07-10', 'COMPLETED'),
(1002, 1,  102, '2025-07-12', 'ACTIVE'),
(1003, 2,  101, '2025-07-13', 'COMPLETED'),
(1004, 2,  103, '2025-07-14', 'ACTIVE'),
(1005, 3,  102, '2025-07-15', 'ACTIVE'),
(1006, 3,  104, '2025-07-16', 'COMPLETED'),
(1007, 4,  101, '2025-07-17', 'ACTIVE'),
(1008, 4,  103, '2025-07-18', 'COMPLETED'),
(1009, 5,  104, '2025-07-19', 'ACTIVE'),
(1010, 5,  105, '2025-07-20', 'ACTIVE'),
(1011, 6,  105, '2025-07-21', 'COMPLETED'),
(1012, 7,  102, '2025-07-22', 'ACTIVE'),
(1013, 8,  101, '2025-07-23', 'COMPLETED'),
(1014, 9,  104, '2025-07-24', 'ACTIVE'),
(1015, 10, 105, '2025-07-25', 'ACTIVE');

-- D. Insert 15 Payment Records
INSERT INTO Payment VALUES
(2001, 1001,  8000, '2025-07-10', 'SUCCESS'),
(2002, 1002, 12000, '2025-07-12', 'PENDING'),
(2003, 1003,  8000, '2025-07-13', 'SUCCESS'),
(2004, 1004,  6000, '2025-07-14', 'FAILED'),
(2005, 1005, 12000, '2025-07-15', 'SUCCESS'),
(2006, 1006, 15000, '2025-07-16', 'SUCCESS'),
(2007, 1007,  8000, '2025-07-17', 'PENDING'),
(2008, 1008,  6000, '2025-07-18', 'SUCCESS'),
(2009, 1009, 15000, '2025-07-19', 'SUCCESS'),
(2010, 1010, 20000, '2025-07-20', 'PENDING'),
(2011, 1011, 20000, '2025-07-21', 'SUCCESS'),
(2012, 1012, 12000, '2025-07-22', 'FAILED'),
(2013, 1013,  8000, '2025-07-23', 'SUCCESS'),
(2014, 1014, 15000, '2025-07-24', 'PENDING'),
(2015, 1015, 20000, '2025-07-25', 'SUCCESS');

-- 4. Retrieve Students Belonging to a Particular Department (WHERE)
SELECT *
FROM Student
WHERE department = 'CSE';

-- 5. Display Courses with Fees Between 5,000 and 20,000 (BETWEEN)
SELECT *
FROM Course
WHERE course_fee BETWEEN 5000 AND 20000;

-- 6. Retrieve Students Enrolled in Multiple Courses (INNER JOIN)
SELECT
    s.student_id,
    s.student_name,
    COUNT(e.course_id) AS total_courses
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(e.course_id) > 1;

-- 7. Display All Students Including Those Without Enrollments (LEFT JOIN)
SELECT
    s.student_id,
    s.student_name,
    e.enrollment_id,
    e.course_id
FROM Student s
LEFT JOIN Enrollment e
    ON s.student_id = e.student_id;

-- 8. Generate Course-Wise Enrollment Report (GROUP BY and COUNT)
SELECT
    c.course_id,
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name;

-- 9. Display Courses Having More Than Three Enrollments (HAVING)
SELECT
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3;

-- 10. Calculate Total Revenue from Successful Payments (SUM)
SELECT
    SUM(amount) AS total_revenue
FROM Payment
WHERE payment_status = 'SUCCESS';

-- 11. Create a VIEW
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

SELECT * FROM StudentCoursePayment;

-- 12. Create an INDEX
CREATE INDEX idx_student_enrollment
ON Enrollment(student_id);

SELECT *
FROM Enrollment
WHERE student_id = 1;

-- 13. Demonstrate Transaction - COMMIT and ROLLBACK
-- A. ROLLBACK Example
START TRANSACTION;

UPDATE Payment
SET payment_status = 'FAILED'
WHERE payment_id = 2001;

SELECT * FROM Payment
WHERE payment_id = 2001;

ROLLBACK;

SELECT * FROM Payment
WHERE payment_id = 2001;

-- B. COMMIT Example
START TRANSACTION;

UPDATE Payment
SET payment_status = 'SUCCESS'
WHERE payment_id = 2001;

COMMIT;

SELECT * FROM Payment
WHERE payment_id = 2001;

-- 14. Identify Students Who Have Enrolled but Not Completed Payment
SELECT
    s.student_id,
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
    ON e.enrollment_id = p.enrollment_id
WHERE p.payment_status <> 'SUCCESS';

-- 15. Additional CRUD Operations
-- CREATE
INSERT INTO Student VALUES
(11, 'Sanjay Kumar', 'CSE', 'sanjay@gmail.com', '2025-07-10');

-- READ
SELECT * FROM Student;

-- UPDATE
UPDATE Student
SET department = 'IT'
WHERE student_id = 11;

-- DELETE
DELETE FROM Student
WHERE student_id = 11;

-- 17. Verify All Four Tables & Record Counts
SELECT * FROM Student;
SELECT * FROM Course;
SELECT * FROM Enrollment;
SELECT * FROM Payment;

SELECT COUNT(*) AS student_count    FROM Student;
SELECT COUNT(*) AS course_count     FROM Course;
SELECT COUNT(*) AS enrollment_count FROM Enrollment;
SELECT COUNT(*) AS payment_count    FROM Payment;
