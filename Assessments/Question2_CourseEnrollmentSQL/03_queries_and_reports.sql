-- =============================================================================
-- Question 2: Online Course Enrollment and Analytics Management System
-- File: 03_queries_and_reports.sql
-- Description: Implements all required retrieval, filtering, join, aggregation,
--              view, index verification, subquery, and CRUD queries.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Task 3: Retrieve students belonging to a particular department using WHERE
-- -----------------------------------------------------------------------------
SELECT student_id,
       student_name,
       department,
       email,
       admission_date
FROM Student
WHERE department = 'Computer Science'
ORDER BY student_id;

-- -----------------------------------------------------------------------------
-- Task 4: Display courses with fees between ₹5,000 and ₹20,000 using BETWEEN
-- -----------------------------------------------------------------------------
SELECT course_id,
       course_name,
       category,
       course_fee
FROM Course
WHERE course_fee BETWEEN 5000.00 AND 20000.00
ORDER BY course_fee ASC;

-- -----------------------------------------------------------------------------
-- Task 5: Retrieve students enrolled in multiple courses using INNER JOIN
-- -----------------------------------------------------------------------------
-- 5a. Aggregated summary of students enrolled in more than 1 course
SELECT s.student_id,
       s.student_name,
       s.department,
       COUNT(e.enrollment_id) AS courses_enrolled
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
INNER JOIN Course c     ON e.course_id  = c.course_id
GROUP BY s.student_id, s.student_name, s.department
HAVING COUNT(e.enrollment_id) > 1
ORDER BY courses_enrolled DESC, s.student_id ASC;

-- 5b. Detailed list of courses for students enrolled in multiple courses (INNER JOIN + Subquery)
SELECT s.student_id,
       s.student_name,
       c.course_name,
       e.enrollment_date,
       e.status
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

-- -----------------------------------------------------------------------------
-- Task 6: Display all students, including unenrolled ones, using LEFT JOIN
-- -----------------------------------------------------------------------------
SELECT s.student_id,
       s.student_name,
       s.department,
       e.enrollment_id,
       c.course_name,
       e.enrollment_date,
       e.status AS enrollment_status
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
LEFT JOIN Course c     ON e.course_id  = c.course_id
ORDER BY s.student_id ASC, c.course_id ASC;

-- -----------------------------------------------------------------------------
-- Task 7: Generate a course-wise enrollment report using GROUP BY and COUNT()
-- -----------------------------------------------------------------------------
SELECT c.course_id,
       c.course_name,
       c.category,
       c.course_fee,
       COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name, c.category, c.course_fee
ORDER BY total_enrollments DESC, c.course_id ASC;

-- -----------------------------------------------------------------------------
-- Task 8: Display courses having more than three enrollments using HAVING
-- -----------------------------------------------------------------------------
SELECT c.course_id,
       c.course_name,
       c.category,
       COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name, c.category
HAVING COUNT(e.enrollment_id) > 3
ORDER BY total_enrollments DESC, c.course_id ASC;

-- -----------------------------------------------------------------------------
-- Task 9: Calculate total revenue collected from successful payments using SUM()
-- -----------------------------------------------------------------------------
SELECT COUNT(payment_id) AS successful_payments,
       SUM(amount)       AS total_revenue_collected
FROM Payment
WHERE payment_status = 'Completed';

-- -----------------------------------------------------------------------------
-- Task 10: Query the VIEW (student name, course name, enrollment date, payment status)
-- -----------------------------------------------------------------------------
SELECT student_name,
       course_name,
       enrollment_date,
       payment_status
FROM v_student_enrollment_payment
ORDER BY enrollment_date ASC, student_name ASC;

-- -----------------------------------------------------------------------------
-- Task 11: Verify INDEX usage for student enrollment search performance
-- -----------------------------------------------------------------------------
EXPLAIN QUERY PLAN
SELECT enrollment_id, student_id, course_id, enrollment_date, status
FROM Enrollment
WHERE student_id = 1;

-- -----------------------------------------------------------------------------
-- Task 13: Identify students who have enrolled but not completed payment
-- -----------------------------------------------------------------------------
-- 13a. Using LEFT JOIN
SELECT s.student_id,
       s.student_name,
       s.email,
       c.course_name,
       e.enrollment_id,
       e.enrollment_date,
       e.status AS enrollment_status,
       COALESCE(p.payment_status, 'No Payment Record') AS payment_status
FROM Enrollment e
INNER JOIN Student s ON e.student_id    = s.student_id
INNER JOIN Course c  ON e.course_id     = c.course_id
LEFT JOIN Payment p  ON e.enrollment_id = p.enrollment_id
WHERE p.payment_id IS NULL
   OR p.payment_status <> 'Completed'
ORDER BY s.student_id ASC, e.enrollment_id ASC;

-- 13b. Equivalent Subquery (NOT EXISTS) check
SELECT s.student_id,
       s.student_name,
       c.course_name,
       e.enrollment_id,
       e.status AS enrollment_status
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c  ON e.course_id  = c.course_id
WHERE NOT EXISTS (
    SELECT 1
    FROM Payment p
    WHERE p.enrollment_id = e.enrollment_id
      AND p.payment_status = 'Completed'
)
ORDER BY s.student_id ASC, e.enrollment_id ASC;
