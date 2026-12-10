-- =============================================================================
-- Question 2: Online Course Enrollment and Analytics Management System
-- File: 02_seed.sql
-- Description: Inserts 10 Students, 5 Courses, 15 Enrollments, and 15 Payments.
-- =============================================================================

PRAGMA foreign_keys = ON;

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
