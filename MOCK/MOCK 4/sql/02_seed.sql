-- Mock 4 SQL Lab: Seed Data

INSERT INTO Student (student_id, student_name, email) VALUES
(1, 'Asha',   'asha@campus.edu'),
(2, 'Bala',   'bala@campus.edu'),
(3, 'Charan', 'charan@campus.edu'),
(4, 'Divya',  'divya@campus.edu');  -- Intentionally unenrolled to demonstrate LEFT JOIN

INSERT INTO Course (course_id, course_name, credits) VALUES
(101, 'Modern Java',         4),
(102, 'Version Control Git', 2),
(103, 'Relational SQL',      4),
(104, 'Cloud Security',      3);      -- Intentionally has no enrollments yet

INSERT INTO Enrollment (enrollment_id, student_id, course_id, mark, enrolled_on) VALUES
(1001, 1, 101, 82, '2026-10-01'),
(1002, 1, 103, 90, '2026-10-02'),
(1003, 2, 101, 46, '2026-10-01'),
(1004, 2, 102, 74, '2026-10-03'),
(1005, 3, 101, 91, '2026-10-01'),
(1006, 3, 103, 88, '2026-10-02');
