# Day 22: SQL Transactions (`COMMIT`, `ROLLBACK`, ACID, Isolation Levels, `SELECT ... FOR UPDATE`)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 5 (SQL & Database — Transactions & Concurrency Control)  
**Deliverables:** `transactions.sql`, `bank_transfer_commit_rollback.png`, `two_session_lost_update_and_fix.png`, `project_claim_tx_and_rollback.png`, `README.md`  
**Location:** `Daily Task/day-22/`

---

## 1. ACID Properties & Isolation Levels Awareness

| Property | Meaning | How Enforced in Lab & Project |
| :--- | :--- | :--- |
| **Atomicity** | All statements in a transaction succeed together or none take effect (`COMMIT` / `ROLLBACK`). | Forced overdraft (`Lab 2B`) and forced invalid officer handover (`Tx 3B`) trigger `ROLLBACK`, leaving zero partial updates. |
| **Consistency** | Every committed transaction moves the database from one valid invariant state to another. | Bank total funds stay fixed at `4000.00`; `campus_lost_found` preserves `uq_fr6_single_approved_claim` and FK integrity. |
| **Isolation** | Concurrent transactions do not corrupt each other's intermediate reads/writes. | Demonstrated Lost Update under `READ COMMITTED` and serialized concurrent sessions using `SELECT ... FOR UPDATE`. |
| **Durability** | Once `COMMIT` returns, changes survive crashes in InnoDB redo logs. | Committed transfers (`Lab 2A`) and approved claims (`Tx 3A`) persist across subsequent connections. |

### Read Phenomena & MySQL 8.0 Isolation Levels

| Isolation Level | Dirty Read | Non-Repeatable Read | Phantom Read | Notes |
| :--- | :---: | :---: | :---: | :--- |
| `READ UNCOMMITTED` | Possible | Possible | Possible | Reads uncommitted changes from other sessions. |
| `READ COMMITTED` | Prevented | Possible | Possible | Each `SELECT` reads latest committed snapshot; vulnerable to Lost Update without `FOR UPDATE`. |
| `REPEATABLE READ` *(MySQL Default)* | Prevented | Prevented | Prevented (InnoDB MVCC + next-key locks) | Snapshot read stays consistent; write-skew / read-modify-write still needs `SELECT ... FOR UPDATE`. |
| `SERIALIZABLE` | Prevented | Prevented | Prevented | Plain `SELECT` implicitly converts to `LOCK IN SHARE MODE`. |

---

## 2. Deliverables Summary

1. **[`transactions.sql`](transactions.sql)** — Complete MySQL 8.0 transactional SQL script containing:
   - **Part 1 — Session Diagnostics:** Checks `@@autocommit` and `@@transaction_isolation`.
   - **Part 2 — Bank Transfer Lab (`bank_tx_lab`):**
     - **Lab 2A (`COMMIT`):** Transfers `200.00` from `ACC-101` (`1000 -> 800`) to `ACC-102` (`500 -> 700`), inserts ledger audit, preserves `4000.00` bank total.
     - **Lab 2B (Forced Failure + `ROLLBACK`):** Debits `150.00` from `ACC-101`, then fails `chk_acc_balance_non_neg` (`-5000.00` on `ACC-102`), executes `ROLLBACK`, restoring `ACC-101 = 800.00`.
     - **Lab 2C (`SAVEPOINT`):** Preserves Step 1 (`50.00` `ACC-103 -> ACC-101`) at `SAVEPOINT sp_after_step1`, rolls back erroneous Step 2 (`-300.00` on `ACC-102`) via `ROLLBACK TO SAVEPOINT sp_after_step1`, and commits Step 1 cleanly.
     - **Lab 2D (Two-Session Lost Update & Fix):** Side-by-side `Session A` & `Session B` timeline proving a `-200.00` withdrawal is lost without locking (`700.00`), then fixed with `SELECT ... FOR UPDATE` (`500.00`).
   - **Part 3 — Project Critical Transaction (`campus_lost_found` — FR6 & NFR-05 / ADR-03):**
     - **Tx 3A (`SELECT ... FOR UPDATE` + `COMMIT`):** Locks `FOUND-2024` and competing claims, approves `CLM-3024`, auto-rejects competing `CLM-3028` (`REJECTED_ALREADY_CLAIMED`), transitions `found_item` & `lost_report`, and writes `NOTIF-6026`.
     - **Tx 3B (Forced Failure + `ROLLBACK`):** Updates `CLM-3024` and `FOUND-2024` to `HANDED_OVER`, triggers `fk_handover_officer` failure with invalid officer `'USR-999'`, and executes `ROLLBACK` — leaving `FOUND-2024 = 'CLAIM_APPROVED'`, `CLM-3024 = 'APPROVED'`, and `0` orphan handovers.
     - **Tx 3C (Two-Session Concurrent Officer Contention):** Officer 1 (`USR-004`) and Officer 2 (`USR-022`) contend for `FOUND-2025` via `SELECT ... FOR UPDATE`; Officer 2 blocks until Officer 1 commits `CLAIM_APPROVED`, then detects the status change and executes `ROLLBACK`.

2. **Verified Execution Screenshots (Two-Session Concurrency & Rollback Proofs):**
   - **Bank Transfer Lab (`COMMIT`, Forced Failure `ROLLBACK`, `SAVEPOINT`):**
     ![Bank Transfer Commit & Rollback](bank_transfer_commit_rollback.png)
   - **Two-Session Lost Update Anomaly vs `SELECT ... FOR UPDATE` Fix:**
     ![Two Session Lost Update and Fix](two_session_lost_update_and_fix.png)
   - **Campus Lost & Found FR6 Atomic Approval, `ROLLBACK`, and Two-Officer Lock Contention:**
     ![Project Claim Transaction and Rollback](project_claim_tx_and_rollback.png)

---

## 3. How to Run in MySQL 8.0

```bash
mysql -u root -p < ../../Project/database/schema.sql
mysql -u root -p < ../../Project/database/seed.sql
mysql -f -u root -p < transactions.sql
```

> Open two MySQL terminals and run the commented `[T1]..[T5]` blocks in **Lab 2D** and **Tx 3C** to observe InnoDB row lock blocking live between Session A and Session B.
