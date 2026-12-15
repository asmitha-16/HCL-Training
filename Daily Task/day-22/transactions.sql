-- =============================================================================
-- Day 22: SQL Transactions, ACID, Isolation Levels & Row-Level Locking
-- Database Engine: MySQL 8.0 (InnoDB)
-- Covers:
--   1. ACID & Isolation Levels Awareness (autocommit, dirty/non-repeatable/phantom)
--   2. Bank Transfer Lab (COMMIT, Forced Failure ROLLBACK, SAVEPOINT)
--   3. Two-Session Lost Update Anomaly & Fix via SELECT ... FOR UPDATE
--   4. Project Critical Operation (campus_lost_found — FR6 & NFR-05):
--      Atomic Anti-Duplicate Claim Approval, Forced Failure ROLLBACK, and
--      Two-Session Security Officer Contention Guard
-- =============================================================================

-- =============================================================================
-- PART 1: SESSION DIAGNOSTICS & ISOLATION LEVELS AWARENESS
-- =============================================================================
SELECT @@autocommit            AS default_autocommit,
       @@transaction_isolation AS default_isolation_level;

-- MySQL 8.0 InnoDB Isolation Levels & Read Phenomena Reference:
-- +------------------+------------+------------------+--------------+
-- | Isolation Level  | Dirty Read | Non-Repeatable   | Phantom Read |
-- +------------------+------------+------------------+--------------+
-- | READ UNCOMMITTED | Possible   | Possible         | Possible     |
-- | READ COMMITTED   | Prevented  | Possible         | Possible     |
-- | REPEATABLE READ  | Prevented  | Prevented        | Prevented*   | (MySQL InnoDB default via MVCC + gap locks)
-- | SERIALIZABLE     | Prevented  | Prevented        | Prevented    |
-- +------------------+------------+------------------+--------------+
-- Note: Even under REPEATABLE READ, a plain SELECT uses a consistent snapshot;
-- a read-modify-write across concurrent sessions requires SELECT ... FOR UPDATE
-- (pessimistic X-lock) to prevent Lost Updates / Write Skew.

-- =============================================================================
-- PART 2: BANK TRANSFER LAB (bank_tx_lab)
-- =============================================================================
DROP DATABASE IF EXISTS bank_tx_lab;
CREATE DATABASE bank_tx_lab
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE bank_tx_lab;

CREATE TABLE accounts (
    account_id     VARCHAR(20) PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    account_type   VARCHAR(20)  NOT NULL,
    balance        DECIMAL(12, 2) NOT NULL,
    status         VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_acc_balance_non_neg CHECK (balance >= 0.00),
    CONSTRAINT chk_acc_status          CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED'))
) ENGINE=InnoDB;

CREATE TABLE transfer_ledger (
    tx_id        INT AUTO_INCREMENT PRIMARY KEY,
    from_account VARCHAR(20)    NOT NULL,
    to_account   VARCHAR(20)    NOT NULL,
    amount       DECIMAL(12, 2) NOT NULL,
    tx_status    VARCHAR(20)    NOT NULL,
    remarks      VARCHAR(255)   NOT NULL,
    created_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_tx_amount_pos CHECK (amount > 0.00),
    CONSTRAINT chk_tx_diff_acc   CHECK (from_account <> to_account),
    CONSTRAINT fk_tx_from        FOREIGN KEY (from_account) REFERENCES accounts(account_id),
    CONSTRAINT fk_tx_to          FOREIGN KEY (to_account)   REFERENCES accounts(account_id)
) ENGINE=InnoDB;

INSERT INTO accounts (account_id, account_holder, account_type, balance, status) VALUES
('ACC-101', 'Asmitha B',         'SAVINGS', 1000.00, 'ACTIVE'),
('ACC-102', 'Rahul Hariharan P', 'SAVINGS',  500.00, 'ACTIVE'),
('ACC-103', 'Kavya M',           'CHECKING',2500.00, 'ACTIVE'),
('ACC-104', 'Campus Escrow',     'ESCROW',     0.00, 'ACTIVE');

-- Initial invariant check: Total Bank Funds = 4000.00
SELECT account_id, account_holder, balance FROM accounts ORDER BY account_id;
SELECT SUM(balance) AS total_bank_funds_before FROM accounts;

-- -----------------------------------------------------------------------------
-- Lab 2A: Successful Bank Transfer with START TRANSACTION ... COMMIT
-- Transfer 200.00 from ACC-101 (1000 -> 800) to ACC-102 (500 -> 700)
-- -----------------------------------------------------------------------------
START TRANSACTION;
    UPDATE accounts SET balance = balance - 200.00 WHERE account_id = 'ACC-101';
    UPDATE accounts SET balance = balance + 200.00 WHERE account_id = 'ACC-102';
    INSERT INTO transfer_ledger (from_account, to_account, amount, tx_status, remarks)
    VALUES ('ACC-101', 'ACC-102', 200.00, 'COMMITTED', 'Lab 2A: Successful peer transfer');
COMMIT;

SELECT account_id, balance FROM accounts WHERE account_id IN ('ACC-101', 'ACC-102');
SELECT SUM(balance) AS total_bank_funds_after_commit FROM accounts;

-- -----------------------------------------------------------------------------
-- Lab 2B: Forced Failure with ROLLBACK (Atomicity & Consistency Guarantee)
-- Scenario: ACC-101 debited 150.00, then second step fails (overdraft on ACC-102
-- or invalid destination ACC-999 violating FK/CHECK). ROLLBACK undoes the debit!
-- -----------------------------------------------------------------------------
START TRANSACTION;
    UPDATE accounts SET balance = balance - 150.00 WHERE account_id = 'ACC-101';
    -- Forced failure: attempting to debit 5000.00 from ACC-102 (balance 700.00)
    -- violates CHECK (balance >= 0.00) -> Error 3819 / Check constraint violation!
    -- Run with `mysql -f` to observe rejection, then ROLLBACK restores ACC-101 = 800.00.
    UPDATE accounts SET balance = balance - 5000.00 WHERE account_id = 'ACC-102';
ROLLBACK;

SELECT account_id, balance FROM accounts WHERE account_id IN ('ACC-101', 'ACC-102');
SELECT SUM(balance) AS total_bank_funds_after_rollback FROM accounts;

-- -----------------------------------------------------------------------------
-- Lab 2C: SAVEPOINT & ROLLBACK TO SAVEPOINT
-- Step 1 transfers 50.00 from ACC-103 to ACC-101 (saved at sp_after_step1).
-- Step 2 attempts an invalid negative-balance debit on ACC-102 and rolls back
-- only to sp_after_step1, preserving Step 1 on COMMIT.
-- -----------------------------------------------------------------------------
START TRANSACTION;
    UPDATE accounts SET balance = balance - 50.00 WHERE account_id = 'ACC-103';
    UPDATE accounts SET balance = balance + 50.00 WHERE account_id = 'ACC-101';
    INSERT INTO transfer_ledger (from_account, to_account, amount, tx_status, remarks)
    VALUES ('ACC-103', 'ACC-101', 50.00, 'COMMITTED', 'Lab 2C Step 1: Preserved before savepoint');
    SAVEPOINT sp_after_step1;

    -- Step 2 (unwanted / erroneous charge):
    UPDATE accounts SET balance = balance - 300.00 WHERE account_id = 'ACC-102';
    ROLLBACK TO SAVEPOINT sp_after_step1;
    RELEASE SAVEPOINT sp_after_step1;
COMMIT;

SELECT account_id, balance FROM accounts ORDER BY account_id;
SELECT SUM(balance) AS total_bank_funds_after_savepoint FROM accounts;

-- -----------------------------------------------------------------------------
-- Lab 2D: Two-Session Lost Update Demonstration & Fix (SELECT ... FOR UPDATE)
-- Reset ACC-101 to 1000.00 before running Session A & Session B interactively.
-- -----------------------------------------------------------------------------
UPDATE accounts SET balance = 1000.00 WHERE account_id = 'ACC-101';

/*
=== TWO-SESSION DEMO 1: LOST UPDATE ANOMALY (NO ROW LOCK) ===
Open two MySQL terminals (Session A and Session B) on `bank_tx_lab`:

[T1] Session A:
    SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;
    START TRANSACTION;
    SELECT balance FROM accounts WHERE account_id = 'ACC-101';   -- Reads 1000.00

[T2] Session B:
    SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;
    START TRANSACTION;
    SELECT balance FROM accounts WHERE account_id = 'ACC-101';   -- Also reads 1000.00!

[T3] Session A (withdraws 200.00 using stale read 1000.00):
    UPDATE accounts SET balance = 1000.00 - 200.00 WHERE account_id = 'ACC-101';
    COMMIT;                                                      -- Writes 800.00

[T4] Session B (withdraws 300.00 using stale read 1000.00):
    UPDATE accounts SET balance = 1000.00 - 300.00 WHERE account_id = 'ACC-101';
    COMMIT;                                                      -- Overwrites with 700.00!

Result: Final balance = 700.00 instead of 500.00! Session A's -200.00 debit was LOST!

=== TWO-SESSION DEMO 2: FIXED WITH SELECT ... FOR UPDATE (PESSIMISTIC LOCK) ===
Reset: UPDATE accounts SET balance = 1000.00 WHERE account_id = 'ACC-101';

[T1] Session A (acquires exclusive InnoDB row lock):
    START TRANSACTION;
    SELECT balance FROM accounts WHERE account_id = 'ACC-101' FOR UPDATE;  -- Reads 1000.00 + X-Lock

[T2] Session B (attempts FOR UPDATE -> BLOCKS waiting for Session A's lock):
    START TRANSACTION;
    SELECT balance FROM accounts WHERE account_id = 'ACC-101' FOR UPDATE;  -- WAITS...

[T3] Session A (updates & releases lock):
    UPDATE accounts SET balance = 1000.00 - 200.00 WHERE account_id = 'ACC-101';
    COMMIT;                                                                -- Writes 800.00 & unlocks

[T4] Session B (unblocks immediately, reads fresh committed 800.00):
    -- SELECT ... FOR UPDATE returns 800.00!
    UPDATE accounts SET balance = 800.00 - 300.00 WHERE account_id = 'ACC-101';
    COMMIT;                                                                -- Writes 500.00!

Result: Final balance = 500.00 (1000 - 200 - 300). ZERO lost updates!
*/

-- =============================================================================
-- PART 3: PROJECT CRITICAL TRANSACTION (campus_lost_found — FR6 & NFR-05)
-- Concurrency-Sensitive NFR (ADR-03):
--   "Exactly one ownership claim can be approved per found item, even when two
--    security officers review competing claims at the exact same millisecond."
-- =============================================================================
USE campus_lost_found;

-- Baseline inspection before transactions
SELECT found_id, title, status, custody_locker_id
FROM found_item
WHERE found_id IN ('FOUND-2024', 'FOUND-2025');

SELECT claim_id, found_id, claimant_user_id, status, reviewed_by_officer_id
FROM claim
WHERE found_id IN ('FOUND-2024', 'FOUND-2025')
ORDER BY claim_id;

-- Seed a competing claim CLM-3028 on FOUND-2024 (Yonex Badminton Racket)
-- to demonstrate atomic anti-duplicate claim approval (FR6).
INSERT INTO claim (claim_id, found_id, lost_id, claimant_user_id, reviewed_by_officer_id,
                   quiz_answer_secret, proof_description, status, submitted_at)
VALUES ('CLM-3028', 'FOUND-2024', NULL, 'USR-016', NULL,
        'Black racket case', 'Claims it is his friend racket', 'PENDING_VERIFICATION',
        '2026-12-06 09:45:00');

-- -----------------------------------------------------------------------------
-- Project Tx 3A: Atomic Claim Approval with SELECT ... FOR UPDATE (COMMIT)
-- Approves CLM-3024 for FOUND-2024, auto-rejects competing CLM-3028, updates
-- found_item & lost_report statuses, and dispatches HANDOVER_READY notification.
-- -----------------------------------------------------------------------------
START TRANSACTION;
    -- 1. Acquire pessimistic row locks in consistent order (found_item -> claim)
    SELECT found_id, status
    FROM found_item
    WHERE found_id = 'FOUND-2024'
    FOR UPDATE;

    SELECT claim_id, status
    FROM claim
    WHERE found_id = 'FOUND-2024'
    FOR UPDATE;

    -- 2. Approve verified owner's claim (CLM-3024)
    UPDATE claim
    SET status = 'APPROVED',
        reviewed_by_officer_id = 'USR-004',
        review_remarks = 'Verified tournament receipt & yellow grip',
        reviewed_at = '2026-12-06 10:30:00'
    WHERE claim_id = 'CLM-3024'
      AND found_id = 'FOUND-2024'
      AND status = 'PENDING_VERIFICATION';

    -- 3. Auto-reject all competing pending claims for the same found item (FR6)
    UPDATE claim
    SET status = 'REJECTED_ALREADY_CLAIMED',
        reviewed_by_officer_id = 'USR-004',
        review_remarks = 'Auto-rejected: FOUND-2024 approved for CLM-3024',
        reviewed_at = '2026-12-06 10:30:00'
    WHERE found_id = 'FOUND-2024'
      AND claim_id <> 'CLM-3024'
      AND status = 'PENDING_VERIFICATION';

    -- 4. Transition found_item & linked lost_report atomically
    UPDATE found_item
    SET status = 'CLAIM_APPROVED'
    WHERE found_id = 'FOUND-2024';

    UPDATE lost_report
    SET status = 'CLAIM_PENDING'
    WHERE lost_id = 'LOST-1007';

    -- 5. Notify winning claimant
    INSERT INTO notification (notification_id, recipient_user_id, title, message, notif_type, reference_id, is_read)
    VALUES ('NOTIF-6026', 'USR-009', 'Claim Approved: CLM-3024',
            'Collect Yonex Racket at DESK-SPORTS-C with College ID', 'HANDOVER_READY', 'CLM-3024', FALSE);
COMMIT;

-- Verify post-COMMIT state across all 4 tables
SELECT found_id, status FROM found_item WHERE found_id = 'FOUND-2024';
SELECT claim_id, status, review_remarks FROM claim WHERE found_id = 'FOUND-2024' ORDER BY claim_id;
SELECT lost_id, status FROM lost_report WHERE lost_id = 'LOST-1007';

-- -----------------------------------------------------------------------------
-- Project Tx 3B: Forced Failure & ROLLBACK on Custody Handover (FR5 & FR6)
-- Scenario: Security desk begins handover for FOUND-2024 / CLM-3024, updates
-- claim & found_item to HANDED_OVER, then hits a forced integrity failure
-- (e.g., invalid officer_user_id 'USR-999' violating fk_handover_officer, or
-- duplicate handover record). ROLLBACK guarantees ZERO partial updates!
-- -----------------------------------------------------------------------------
START TRANSACTION;
    SELECT found_id, status FROM found_item WHERE found_id = 'FOUND-2024' FOR UPDATE;

    UPDATE claim
    SET status = 'HANDED_OVER'
    WHERE claim_id = 'CLM-3024';

    UPDATE found_item
    SET status = 'HANDED_OVER'
    WHERE found_id = 'FOUND-2024';

    -- Forced failure: fk_handover_officer rejects nonexistent officer 'USR-999'
    INSERT INTO handover (handover_id, claim_id, found_id, officer_user_id,
                          recipient_name, recipient_gov_id_no, signature_hash,
                          locker_released, verification_notes)
    VALUES ('HND-5099', 'CLM-3024', 'FOUND-2024', 'USR-999',
            'Sneha K', '7376231IT109', 'SIG-SHA256-FAIL',
            'LOCKER-SEC-D03', 'Forced failure rollback verification');
ROLLBACK;

-- Verify ROLLBACK left FOUND-2024 = 'CLAIM_APPROVED' and CLM-3024 = 'APPROVED'
-- with zero orphan handover rows!
SELECT found_id, status FROM found_item WHERE found_id = 'FOUND-2024';
SELECT claim_id, status FROM claim WHERE claim_id = 'CLM-3024';
SELECT COUNT(*) AS orphan_handover_count FROM handover WHERE handover_id = 'HND-5099';

-- -----------------------------------------------------------------------------
-- Project Tx 3C: Two-Session Concurrent Officer Claim Approval (FR6)
-- Demonstrates how SELECT ... FOR UPDATE prevents double-approval when two
-- security officers attempt to approve competing claims on FOUND-2025.
-- -----------------------------------------------------------------------------
/*
[T1] Officer 1 (Session A):
    START TRANSACTION;
    SELECT found_id, status FROM found_item WHERE found_id = 'FOUND-2025' FOR UPDATE;
    -- Sees status = 'CLAIM_PENDING', holds X-lock on FOUND-2025

[T2] Officer 2 (Session B):
    START TRANSACTION;
    SELECT found_id, status FROM found_item WHERE found_id = 'FOUND-2025' FOR UPDATE;
    -- BLOCKS waiting for Officer 1 to release lock on FOUND-2025!

[T3] Officer 1 (Session A):
    UPDATE claim SET status = 'APPROVED', reviewed_by_officer_id = 'USR-004'
    WHERE claim_id = 'CLM-3025';
    UPDATE found_item SET status = 'CLAIM_APPROVED' WHERE found_id = 'FOUND-2025';
    COMMIT;

[T4] Officer 2 (Session B unblocks):
    -- Receives status = 'CLAIM_APPROVED' (NOT 'CLAIM_PENDING'!)
    -- Application/SQL guard detects item is already CLAIM_APPROVED -> ROLLBACK!
    -- Even if Session B tried to UPDATE claim SET status = 'APPROVED',
    -- DB-level `uq_fr6_single_approved_claim` UNIQUE constraint rejects it!
    ROLLBACK;
*/
