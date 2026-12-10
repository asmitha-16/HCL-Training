-- =============================================================================
-- Question 2: Online Course Enrollment and Analytics Management System
-- File: 04_transactions_demo.sql
-- Description: Demonstrates ACID Transactions with ROLLBACK and COMMIT.
--              (MySQL uses START TRANSACTION; SQLite uses BEGIN TRANSACTION.)
-- =============================================================================

-- A. ROLLBACK Example
BEGIN TRANSACTION;

UPDATE Payment
SET payment_status = 'FAILED'
WHERE payment_id = 2001;

SELECT * FROM Payment
WHERE payment_id = 2001;

ROLLBACK;

SELECT * FROM Payment
WHERE payment_id = 2001;

-- B. COMMIT Example
BEGIN TRANSACTION;

UPDATE Payment
SET payment_status = 'SUCCESS'
WHERE payment_id = 2001;

COMMIT;

SELECT * FROM Payment
WHERE payment_id = 2001;
