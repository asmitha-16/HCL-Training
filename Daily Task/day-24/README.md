# Day 24: Assessment 2 — SQL Checkpoint (`schema.sql`, `seed.sql`, `queries.sql`)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 5 (SQL & Database — Assessment 2 Practical Checkpoint)  
**Deliverables:** `schema.sql`, `seed.sql`, `queries.sql`, `README.md`  
**Location:** `Daily Task/day-24/`

---

## 1. A2 SQL Rubric Revision Summary

| Rubric Area | Implementation in Final Deliverables |
| :--- | :--- |
| **3NF Normalisation** | 11 normalized InnoDB tables (`role`, `app_user`, `user_role`, `category`, `location`, `lost_report`, `found_item`, `match_suggestion`, `claim`, `handover`, `notification`) eliminating repeating groups, partial dependencies, and transitive dependencies. |
| **Constraints & Integrity** | Surrogate & natural PKs, FKs with explicit `ON UPDATE CASCADE` and `ON DELETE RESTRICT`/`CASCADE`/`SET NULL`, `NOT NULL`, `DEFAULT`, `UNIQUE`, `CHECK` constraints, plus **FR6** DB-level guard (`uq_fr6_single_approved_claim` on generated column `active_approved_found_id`). |
| **Seed Data ($\ge 20$ rows)** | `app_user` (25), `user_role` (27), `lost_report` (25), `found_item` (33), `match_suggestion` (22), `claim` (27), `handover` (20), `notification` (25), plus reference tables `role` (4), `category` (7), `location` (10). |
| **Indexes & Views** | 2 justified composite B-Tree indexes (`idx_found_status_expiry`, `idx_claim_status_submitted`) verified with `EXPLAIN`, plus reporting view `vw_admin_recovery_dashboard` (FR8). |
| **ACID Transactions** | `START TRANSACTION`, `SELECT ... FOR UPDATE` pessimistic row lock (`Q10a`), forced FK failure `ROLLBACK` (`Q10b`), and `SAVEPOINT` / `ROLLBACK TO SAVEPOINT` (`Q10c`). |

---

## 2. Ten Business Questions Covered in [`queries.sql`](queries.sql)

| Question | Business Purpose & FR Alignment | SQL Concepts Demonstrated | Verified Row Count |
| :---: | :--- | :--- | :---: |
| **Q1** | Active high-value lost reports (`$50`–`$1500`) [FR1] | 4-table `INNER JOIN`, `BETWEEN`, `IN`, `ORDER BY` | 5 rows |
| **Q2** | Lost reports with zero match suggestions [FR1/FR3] | `LEFT JOIN ... IS NULL` gap detection | 3 rows |
| **Q3** | Category-wise recovery rate KPI & turnaround [FR8] | `LEFT JOIN`, `GROUP BY`, `HAVING >= 3`, `NULLIF`, `VIEW` cross-check | 7 categories |
| **Q4** | Campus hotspot locations ($\ge 4$ incidents) [FR1/FR2] | `UNION ALL` derived table avoiding Cartesian inflation, `HAVING` | 8 hotspots |
| **Q5** | Security desk officer handovers & claim reviews [FR5/FR6] | Pre-aggregated subquery preventing handover $\times$ claim fan-out | 3 officers |
| **Q6** | Lost reports exceeding category average value [FR1] | Correlated scalar subquery | 11 rows |
| **Q7** | 60-day expiry & FIFO pending verification queues [FR7/FR4] | `EXPLAIN` plan verification on `idx_found_status_expiry` & `idx_claim_status_submitted` | 10 & 4 rows |
| **Q8** | Match engine score precision & claim conversion [FR3/FR4] | Multi-table joins + `COUNT(DISTINCT CASE ...)` + `HAVING` | 6 groups |
| **Q9** | Multi-role RBAC users & unread notifications audit | `M:N` junction, `GROUP_CONCAT`, `HAVING COUNT > 1`, `SUM(CASE ...)` | 2 & 9 rows |
| **Q10** | Critical FR6 claim approval, handover rollback & savepoint | `SELECT ... FOR UPDATE`, `COMMIT`, forced FK `ROLLBACK`, `SAVEPOINT` | 100% consistent |

---

## 3. How to Run from Scratch in MySQL 8.0

```bash
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql
mysql -f -u root -p < queries.sql
```
