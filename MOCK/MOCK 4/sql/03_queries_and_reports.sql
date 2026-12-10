-- Mock 4 SQL Lab: Practical Queries & Reports

-- 1. WHERE, BETWEEN, IN, and LIKE filtering
SELECT student_name, email
FROM Student
WHERE student_name LIKE 'A%' OR student_id IN (2, 3);

SELECT enrollment_id, student_id, course_id, mark
FROM Enrollment
WHERE mark BETWEEN 70 AND 95
ORDER BY mark DESC;

-- 2. INNER JOIN: Student names with course names and marks
SELECT s.student_name, c.course_name, e.mark
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c  ON e.course_id  = c.course_id
ORDER BY e.mark DESC, s.student_name ASC;

-- 3. LEFT JOIN: Find students with no enrollments
SELECT s.student_id, s.student_name
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
WHERE e.enrollment_id IS NULL;

-- 4. GROUP BY + HAVING: Average marks per course (only courses with average >= 70)
SELECT c.course_name,
       COUNT(e.enrollment_id) AS enrolled_count,
       ROUND(AVG(e.mark), 2)  AS average_mark
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING AVG(e.mark) >= 70
ORDER BY average_mark DESC;

-- 5. Querying the reusable VIEW
SELECT student_name, course_name, mark
FROM v_student_course_marks
WHERE mark >= 80;
