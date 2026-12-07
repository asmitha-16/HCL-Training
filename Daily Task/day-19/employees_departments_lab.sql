-- =============================================================================
-- Day 19 Hands-on Lab: CRUD Operations (MySQL 8.0)
-- Database: company_hr_db (Employees & Departments)
-- Covers: DDL vs DML, Data Types, Multi-row INSERT (30 Employees),
--         12 Filtering/Sorting Queries (WHERE, IN, BETWEEN, LIKE, IS NULL, ORDER BY, LIMIT),
--         Safe UPDATE/DELETE with WHERE inside START TRANSACTION.
-- =============================================================================

DROP DATABASE IF EXISTS company_hr_db;
CREATE DATABASE company_hr_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE company_hr_db;

-- -----------------------------------------------------------------------------
-- 1. DDL: Schema Creation (INT, VARCHAR, DECIMAL, DATE, DATETIME, BOOLEAN)
-- -----------------------------------------------------------------------------
CREATE TABLE departments (
    dept_id INT AUTO_INCREMENT PRIMARY KEY,
    dept_code VARCHAR(10) NOT NULL UNIQUE,
    dept_name VARCHAR(60) NOT NULL UNIQUE,
    location VARCHAR(60) NOT NULL,
    annual_budget DECIMAL(12, 2) NOT NULL CHECK (annual_budget > 0)
) ENGINE=InnoDB;

CREATE TABLE employees (
    emp_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_code VARCHAR(12) NOT NULL UNIQUE,
    full_name VARCHAR(80) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    dept_id INT NOT NULL,
    job_title VARCHAR(60) NOT NULL,
    salary DECIMAL(10, 2) NOT NULL CHECK (salary > 0),
    bonus_pct DECIMAL(5, 2) NULL,
    hire_date DATE NOT NULL,
    manager_id INT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_emp_dept FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_emp_mgr FOREIGN KEY (manager_id) REFERENCES employees(emp_id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 2. DML: Multi-Row INSERT (5 Departments + 30 Employee Rows)
-- -----------------------------------------------------------------------------
INSERT INTO departments (dept_code, dept_name, location, annual_budget) VALUES
('ENG', 'Engineering', 'Bengaluru Block A', 8500000.00),
('SEC', 'Campus Security Ops', 'Main Gate HQ', 2400000.00),
('FIN', 'Finance & Payroll', 'Admin Wing 2F', 3100000.00),
('HR',  'People & Talent', 'Admin Wing 1F', 1900000.00),
('OPS', 'Facilities & Support', 'North Campus Hub', 2200000.00);

INSERT INTO employees (emp_code, full_name, email, dept_id, job_title, salary, bonus_pct, hire_date, manager_id, is_active) VALUES
('EMP-001', 'Ananya Krishnan',   'ananya.k@company.in',   1, 'VP Engineering',        145000.00, 15.00, '2020-02-10', NULL, TRUE),
('EMP-002', 'Arjun Deshmukh',    'arjun.d@company.in',    2, 'Head of Security',      110000.00, 12.00, '2020-06-15', NULL, TRUE),
('EMP-003', 'Meenakshi Iyer',    'meenakshi.i@company.in',3, 'Finance Director',      125000.00, 14.00, '2021-01-05', NULL, TRUE),
('EMP-004', 'Rohan Kulkarni',    'rohan.k@company.in',    4, 'HR Lead',                95000.00, 10.00, '2021-03-18', NULL, TRUE),
('EMP-005', 'Suresh Babu',       'suresh.b@company.in',   5, 'Operations Head',        92000.00, 10.00, '2021-05-12', NULL, TRUE),
('EMP-006', 'Asmitha Balaji',    'asmitha.b@company.in',  1, 'Senior Java Developer',  98000.00, 12.00, '2022-04-01', 1,    TRUE),
('EMP-007', 'Aarav Nair',        'aarav.n@company.in',    1, 'Backend Engineer',       76000.00,  8.50, '2023-01-16', 1,    TRUE),
('EMP-008', 'Karthik Subramanian','karthik.s@company.in', 1, 'Frontend Engineer',      72000.00,  8.00, '2023-02-20', 6,    TRUE),
('EMP-009', 'Divya Menon',       'divya.m@company.in',    1, 'QA Automation Lead',     68000.00,  NULL, '2023-06-12', 6,    TRUE),
('EMP-010', 'Vikramaditya Rao',  'vikram.r@company.in',   1, 'DevOps Engineer',        88000.00, 10.00, '2022-09-05', 1,    TRUE),
('EMP-011', 'Akshaya Sundaram',  'akshaya.s@company.in',  1, 'Junior Software Dev',    54000.00,  5.00, '2024-07-01', 6,    TRUE),
('EMP-012', 'Nikhil Verma',      'nikhil.v@company.in',   1, 'Cloud Architect',       118000.00, 12.50, '2022-01-19', 1,    TRUE),
('EMP-013', 'Pooja Hegde',       'pooja.h@company.in',    1, 'Data Engineer',          84000.00,  NULL, '2023-08-21', 1,    TRUE),
('EMP-014', 'Siddharth Joshi',   'siddharth.j@company.in',1, 'UI/UX Designer',         64000.00,  6.00, '2024-01-10', 6,    TRUE),
('EMP-015', 'Aditi Sharma',      'aditi.s@company.in',    2, 'Security Analyst',       62000.00,  7.00, '2023-03-14', 2,    TRUE),
('EMP-016', 'Murthy K',          'murthy.k@company.in',   2, 'Desk Duty Officer',      48000.00,  5.00, '2022-11-01', 2,    TRUE),
('EMP-017', 'Shanti Devi',       'shanti.d@company.in',   2, 'Hostel Warden Officer',  46000.00,  NULL, '2023-09-18', 2,    TRUE),
('EMP-018', 'Prakash Raj',       'prakash.r@company.in',  2, 'CCTV Supervisor',        52000.00,  6.00, '2022-07-25', 2,    TRUE),
('EMP-019', 'Abhinav Gupta',     'abhinav.g@company.in',  3, 'Senior Accountant',      74000.00,  9.00, '2022-05-09', 3,    TRUE),
('EMP-020', 'Nandini Srinivas',  'nandini.s@company.in',  3, 'Payroll Specialist',     58000.00,  6.50, '2023-04-03', 3,    TRUE),
('EMP-021', 'Harishankar P',     'hari.p@company.in',     3, 'Audit Associate',        51000.00,  NULL, '2024-02-14', 3,    TRUE),
('EMP-022', 'Sneha Patel',       'sneha.p@company.in',    3, 'Tax Analyst',            63000.00,  7.50, '2023-10-02', 3,    FALSE),
('EMP-023', 'Anitha Kumari',     'anitha.k@company.in',   4, 'Technical Recruiter',    56000.00,  8.00, '2023-05-15', 4,    TRUE),
('EMP-024', 'Varun Chatterjee',  'varun.c@company.in',    4, 'HR Generalist',          50000.00,  5.00, '2024-03-11', 4,    TRUE),
('EMP-025', 'Keerthana V',       'keerthana.v@company.in',4, 'L&D Coordinator',        47000.00,  NULL, '2024-06-01', 4,    TRUE),
('EMP-026', 'Gokulprasath S',    'gokul.s@company.in',    5, 'Logistics Coordinator',  44000.00,  4.50, '2023-11-20', 5,    TRUE),
('EMP-027', 'Deepa R',           'deepa.r@company.in',    5, 'Inventory Clerk',        39000.00,  NULL, '2024-04-08', 5,    TRUE),
('EMP-028', 'Raju M',            'raju.m@company.in',     5, 'Facility Technician',    35000.00,  4.00, '2022-08-19', 5,    TRUE),
('EMP-029', 'Arvind Swamy',      'arvind.s@company.in',   5, 'Maintenance Lead',       59000.00,  7.00, '2022-03-22', 5,    TRUE),
('EMP-030', 'Kavya N',           'kavya.n@company.in',    1, 'Platform Engineer',      82000.00,  9.50, '2023-12-01', 1,    FALSE);

-- -----------------------------------------------------------------------------
-- 3. Twelve Filtering & Sorting Questions (SELECT + WHERE, IN, BETWEEN, LIKE, IS NULL, ORDER BY, LIMIT)
-- -----------------------------------------------------------------------------

-- Q1: Employees earning a salary BETWEEN 60,000 and 100,000, sorted highest salary first
SELECT emp_code, full_name, job_title, salary
FROM employees
WHERE salary BETWEEN 60000.00 AND 100000.00
ORDER BY salary DESC;

-- Q2: Employees whose full_name starts with 'A' (LIKE 'A%'), sorted alphabetically
SELECT emp_code, full_name, email, dept_id
FROM employees
WHERE full_name LIKE 'A%'
ORDER BY full_name ASC;

-- Q3: Employees belonging to Engineering (1), Finance (3), or HR (4) using IN
SELECT emp_code, full_name, dept_id, job_title
FROM employees
WHERE dept_id IN (1, 3, 4)
ORDER BY dept_id ASC, full_name ASC;

-- Q4: Top-level department heads who have no manager (manager_id IS NULL)
SELECT emp_code, full_name, job_title, salary
FROM employees
WHERE manager_id IS NULL
ORDER BY salary DESC;

-- Q5: Employees without a configured bonus percentage (bonus_pct IS NULL)
SELECT emp_code, full_name, job_title, salary
FROM employees
WHERE bonus_pct IS NULL
ORDER BY hire_date DESC;

-- Q6: Top 5 highest-paid active employees (WHERE + ORDER BY + LIMIT)
SELECT emp_code, full_name, job_title, salary
FROM employees
WHERE is_active = TRUE
ORDER BY salary DESC
LIMIT 5;

-- Q7: Employees hired in calendar year 2023 (BETWEEN dates)
SELECT emp_code, full_name, hire_date, job_title
FROM employees
WHERE hire_date BETWEEN '2023-01-01' AND '2023-12-31'
ORDER BY hire_date ASC;

-- Q8: Employees whose job_title contains 'Engineer' (LIKE '%Engineer%')
SELECT emp_code, full_name, job_title, salary
FROM employees
WHERE job_title LIKE '%Engineer%'
ORDER BY salary DESC;

-- Q9: Inactive employees (is_active = FALSE)
SELECT emp_code, full_name, email, is_active
FROM employees
WHERE is_active = FALSE;

-- Q10: Paginated directory — Page 2 (rows 11-20) ordered by emp_code (LIMIT + OFFSET)
SELECT emp_code, full_name, job_title, salary
FROM employees
ORDER BY emp_code ASC
LIMIT 10 OFFSET 10;

-- Q11: Employees in Engineering (dept_id = 1) earning >= 80,000 with bonus IS NOT NULL
SELECT emp_code, full_name, salary, bonus_pct
FROM employees
WHERE dept_id = 1 AND salary >= 80000.00 AND bonus_pct IS NOT NULL
ORDER BY salary DESC;

-- Q12: Departments with annual_budget >= 2,300,000 excluding North Campus Hub
SELECT dept_code, dept_name, location, annual_budget
FROM departments
WHERE annual_budget >= 2300000.00
  AND location NOT LIKE '%North Campus%'
ORDER BY annual_budget DESC;

-- -----------------------------------------------------------------------------
-- 4. Safe UPDATE & DELETE Inside Transactions (and Danger of Missing WHERE)
-- -----------------------------------------------------------------------------

-- DANGER DEMO (Safely rolled back!): Updating without WHERE overwrites EVERY row!
START TRANSACTION;
UPDATE employees SET salary = 1000.00; -- DANGER: Omitted WHERE clause!
SELECT COUNT(*) AS accidentally_overwritten_rows FROM employees WHERE salary = 1000.00;
ROLLBACK; -- Restores original salaries immediately!

-- SAFE UPDATE WITH WHERE + COMMIT: Give 5% raise to active Security Ops (dept_id = 2)
START TRANSACTION;
UPDATE employees
SET salary = ROUND(salary * 1.05, 2)
WHERE dept_id = 2 AND is_active = TRUE;
SELECT emp_code, full_name, salary FROM employees WHERE dept_id = 2;
COMMIT;

-- SAFE DELETE WITH WHERE (Inside transaction, verified and rolled back to keep 30 rows)
START TRANSACTION;
DELETE FROM employees
WHERE is_active = FALSE AND emp_code = 'EMP-030';
SELECT COUNT(*) AS remaining_after_delete FROM employees;
ROLLBACK;
