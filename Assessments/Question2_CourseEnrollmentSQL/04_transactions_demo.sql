-- =============================================================================
-- Question 2: Online Course Enrollment and Analytics Management System
-- File: 04_transactions_demo.sql
-- Description: Demonstrates ACID transactions with COMMIT and ROLLBACK.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Part A: COMMIT Demonstration (Atomic Enrollment + Completed Payment)
--         Enrolls Student 11 (Siddharth Das) into Course 105 and records payment.
-- -----------------------------------------------------------------------------
BEGIN TRANSACTION;

INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status)
VALUES (1018, 11, 105, '2026-02-01', 'Active');

INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES (5017, 1018, 3500.00, '2026-02-01', 'Completed');

COMMIT;

-- Verify committed records persist
SELECT s.student_name,
       c.course_name,
       e.enrollment_id,
       e.status         AS enrollment_status,
       p.amount,
       p.payment_status
FROM Enrollment e
INNER JOIN Student s ON e.student_id    = s.student_id
INNER JOIN Course c  ON e.course_id     = c.course_id
INNER JOIN Payment p ON e.enrollment_id = p.enrollment_id
WHERE e.enrollment_id = 1018;

-- -----------------------------------------------------------------------------
-- Part B: ROLLBACK Demonstration (Safely Undo Erroneous Fee/Payment Update)
--         Simulates an accidental payment status overwrite & rolls it back.
-- -----------------------------------------------------------------------------
SELECT payment_id, enrollment_id, amount, payment_status AS status_before
FROM Payment
WHERE payment_id = 5015;

BEGIN TRANSACTION;

UPDATE Payment
SET payment_status = 'Completed',
    amount = 99999.00
WHERE payment_id = 5015;

-- Inside transaction (uncommitted): status = 'Completed', amount = 99999.00
SELECT payment_id, enrollment_id, amount, payment_status AS status_during_tx
FROM Payment
WHERE payment_id = 5015;

ROLLBACK;

-- After ROLLBACK: original values (12000.00, 'Pending') are restored
SELECT payment_id, enrollment_id, amount, payment_status AS status_after_rollback
FROM Payment
WHERE payment_id = 5015;
