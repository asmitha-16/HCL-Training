-- =============================================================================
-- Question 2: Online Course Enrollment and Analytics Management System
-- File: 03_queries_and_reports.sql
-- Description: All analytical queries, VIEW query, INDEX usage, incomplete
--              payment identification, and CRUD operations.
-- =============================================================================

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

-- 11. Retrieve the VIEW (StudentCoursePayment)
SELECT * FROM StudentCoursePayment;

-- 12. Query Using Indexed Column (idx_student_enrollment)
SELECT *
FROM Enrollment
WHERE student_id = 1;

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
INSERT INTO Student VALUES
(11, 'Sanjay Kumar', 'CSE', 'sanjay@gmail.com', '2025-07-10');

SELECT * FROM Student;

UPDATE Student
SET department = 'IT'
WHERE student_id = 11;

DELETE FROM Student
WHERE student_id = 11;

-- 17. Verify All Four Tables & Counts
SELECT COUNT(*) AS student_count    FROM Student;
SELECT COUNT(*) AS course_count     FROM Course;
SELECT COUNT(*) AS enrollment_count FROM Enrollment;
SELECT COUNT(*) AS payment_count    FROM Payment;
