-- =============================================================================
-- Question 2: Online Course Enrollment and Analytics Management System
-- File: 02_seed.sql
-- Description: Inserts 12 Students, 6 Courses, 17 Enrollments, and 16 Payments.
--              - Students 11 & 12 are intentionally unenrolled (for LEFT JOIN).
--              - Courses span fees inside and outside ₹5,000–₹20,000 (for BETWEEN).
--              - Courses 101 (5) and 102 (4) have > 3 enrollments (for HAVING).
--              - Enrollments 1015 (Pending), 1016 (Failed), and 1017 (No Payment)
--                cover unpaid/incomplete payment scenarios.
-- =============================================================================

PRAGMA foreign_keys = ON;

-- -----------------------------------------------------------------------------
-- 1. Insert 12 Student Records (>= 10 required)
-- -----------------------------------------------------------------------------
INSERT INTO Student (student_id, student_name, department, email, admission_date) VALUES
(1,  'Aarav Sharma',     'Computer Science',       'aarav.sharma@edu.in',     '2025-07-10'),
(2,  'Diya Nair',        'Data Science',           'diya.nair@edu.in',        '2025-07-12'),
(3,  'Karthik Rajan',    'Computer Science',       'karthik.rajan@edu.in',    '2025-07-14'),
(4,  'Meera Krishnan',   'Information Technology', 'meera.krishnan@edu.in',   '2025-07-15'),
(5,  'Rohan Verma',      'Electronics',            'rohan.verma@edu.in',      '2025-07-18'),
(6,  'Sneha Iyer',       'Computer Science',       'sneha.iyer@edu.in',       '2025-07-20'),
(7,  'Vikram Menon',     'Data Science',           'vikram.menon@edu.in',     '2025-07-22'),
(8,  'Ananya Gupta',     'Information Technology', 'ananya.gupta@edu.in',     '2025-07-25'),
(9,  'Pranav Patel',     'Computer Science',       'pranav.patel@edu.in',     '2025-08-01'),
(10, 'Kavya Reddy',      'Data Science',           'kavya.reddy@edu.in',      '2025-08-03'),
(11, 'Siddharth Das',    'Electronics',            'siddharth.das@edu.in',    '2025-08-05'),
(12, 'Nithya Balaji',    'Information Technology', 'nithya.balaji@edu.in',    '2025-08-08');

-- -----------------------------------------------------------------------------
-- 2. Insert 6 Course Records (>= 5 required)
-- -----------------------------------------------------------------------------
INSERT INTO Course (course_id, course_name, category, course_fee) VALUES
(101, 'SQL & Relational Databases',     'Database',          8500.00),
(102, 'Java Spring Boot Microservices', 'Backend',          15500.00),
(103, 'Python for Data Analytics',      'Data Science',     12000.00),
(104, 'Cloud Architecture with AWS',    'Cloud',            19500.00),
(105, 'Git & DevOps Foundations',       'DevOps',            3500.00),
(106, 'Generative AI Engineering',      'AI & ML',          25000.00);

-- -----------------------------------------------------------------------------
-- 3. Insert 17 Enrollment Records (>= 15 required)
-- -----------------------------------------------------------------------------
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status) VALUES
(1001, 1,  101, '2026-01-05', 'Completed'),
(1002, 1,  102, '2026-01-06', 'Active'),
(1003, 1,  104, '2026-01-08', 'Active'),
(1004, 2,  101, '2026-01-07', 'Completed'),
(1005, 2,  103, '2026-01-09', 'Active'),
(1006, 3,  101, '2026-01-10', 'Active'),
(1007, 3,  102, '2026-01-11', 'Active'),
(1008, 3,  105, '2026-01-12', 'Completed'),
(1009, 4,  102, '2026-01-13', 'Active'),
(1010, 4,  103, '2026-01-14', 'Active'),
(1011, 5,  101, '2026-01-15', 'Active'),
(1012, 6,  101, '2026-01-16', 'Completed'),
(1013, 6,  104, '2026-01-17', 'Active'),
(1014, 7,  102, '2026-01-18', 'Active'),
(1015, 8,  103, '2026-01-19', 'Pending'),
(1016, 9,  105, '2026-01-20', 'Pending'),
(1017, 10, 106, '2026-01-21', 'Pending');

-- -----------------------------------------------------------------------------
-- 4. Insert 16 Corresponding Payment Records
--    (Enrollment 1017 intentionally has no payment record yet)
-- -----------------------------------------------------------------------------
INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status) VALUES
(5001, 1001,  8500.00, '2026-01-05', 'Completed'),
(5002, 1002, 15500.00, '2026-01-06', 'Completed'),
(5003, 1003, 19500.00, '2026-01-08', 'Completed'),
(5004, 1004,  8500.00, '2026-01-07', 'Completed'),
(5005, 1005, 12000.00, '2026-01-09', 'Completed'),
(5006, 1006,  8500.00, '2026-01-10', 'Completed'),
(5007, 1007, 15500.00, '2026-01-11', 'Completed'),
(5008, 1008,  3500.00, '2026-01-12', 'Completed'),
(5009, 1009, 15500.00, '2026-01-13', 'Completed'),
(5010, 1010, 12000.00, '2026-01-14', 'Completed'),
(5011, 1011,  8500.00, '2026-01-15', 'Completed'),
(5012, 1012,  8500.00, '2026-01-16', 'Completed'),
(5013, 1013, 19500.00, '2026-01-17', 'Completed'),
(5014, 1014, 15500.00, '2026-01-18', 'Completed'),
(5015, 1015, 12000.00, '2026-01-19', 'Pending'),
(5016, 1016,  3500.00, '2026-01-20', 'Failed');
