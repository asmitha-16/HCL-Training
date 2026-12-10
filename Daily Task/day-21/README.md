# Day 21: Views, Indexing & Constraints (`PK`, `FK`, `UNIQUE`, `CHECK`, `DEFAULT`, `EXPLAIN`, Cascading)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 5 (SQL & Database — Views, Indexing & Constraints)  
**Deliverables:** `constraints.sql`, `explain_before_after.png`, `constraint_tests_output.png`, `README.md` (plus updated `Project/database/schema.sql`)  
**Location:** `Daily Task/day-21/`

---

## 1. Deliverables Summary

1. **[`constraints.sql`](constraints.sql)** — Two-part constraint, index, view, and cascade test suite:
   - **Part A (`ecommerce_joins_db` from Day 20):** Adds `NOT NULL`, `DEFAULT`, `UNIQUE`, `CHECK`, and `FOREIGN KEY` (`ON DELETE RESTRICT` / `SET NULL` / `CASCADE`), compares `EXPLAIN` before and after creating composite index `idx_orders_status_date_cust (status, order_date, customer_id)`, builds reporting view `vw_category_sales_summary` and security view `vw_customer_public_directory`, verifies `DEFAULT` / `CASCADE` / `SET NULL`, and proves all **11/11** invalid inserts/deletes are rejected.
   - **Part B (`campus_lost_found` Project DB):** Verifies `EXPLAIN` plans on the 2 justified composite indexes, queries reporting view `vw_admin_recovery_dashboard`, verifies `ON DELETE CASCADE` (`lost_report` $\rightarrow$ `match_suggestion`) and `ON DELETE SET NULL` (`lost_report` $\rightarrow$ `claim.lost_id`), and proves all **14/14** project business-rule violations (including the **FR6** single-approved-claim guard) are rejected.
2. **[`Project/database/schema.sql`](../../Project/database/schema.sql)** — Updated project schema with:
   - **Business-rule constraints:** `chk_user_email_format`, `chk_cat_expiry_days`, `chk_lost_value`, `chk_lost_status`, `chk_found_status`, `chk_found_expiry_after_found`, `chk_match_score`, `chk_match_confidence`, `chk_claim_status`, `chk_claim_review_time`, `chk_notif_type`, and **FR6** `uq_fr6_single_approved_claim` (generated column + `UNIQUE`).
   - **2 Justified Composite Indexes:** `idx_found_status_expiry (status, expiry_date, category_id)` for FR7 60-day expiry sweeps and `idx_claim_status_submitted (status, submitted_at, found_id)` for FR4/FR5 security desk FIFO verification queues.
   - **1 Reporting View:** `vw_admin_recovery_dashboard` for FR8 category-wise recovery rate & turnaround analytics.
3. **Screenshots (Verified via H2 2.2.224 `MODE=MySQL`):**
   - ![EXPLAIN Before and After](explain_before_after.png)
   - ![Constraint Rejection and Cascade Verification](constraint_tests_output.png)

---

## 2. How to Run in MySQL 8.0

```bash
mysql -u root -p < ../day-20/joins.sql
mysql -u root -p < ../../Project/database/schema.sql
mysql -u root -p < ../../Project/database/seed.sql
mysql -f -u root -p < constraints.sql
```

> Note: `-f` (`--force`) tells the MySQL CLI to continue executing past the intentional `[FAIL TEST ...]` statements so every constraint rejection is printed in one pass.
