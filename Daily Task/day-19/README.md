# Day 19: CRUD Operations (`CREATE`, `INSERT`, `UPDATE`, `DELETE`, `SELECT`)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 5 (SQL & Database — CRUD Operations)  
**Deliverables:** `employees_departments_lab.sql`, `schema.sql`, `seed.sql`, `queries.sql`, `README.md`  
**Location:** `Daily Task/day-19/` (project SQL also mirrored in `Project/database/`)

---

## 1. Deliverables Summary

1. **[`employees_departments_lab.sql`](employees_departments_lab.sql)** — Standalone MySQL 8.0 lab (`company_hr_db`) demonstrating DDL vs DML, `INT`/`VARCHAR`/`DECIMAL`/`DATE`/`DATETIME`/`BOOLEAN`, multi-row `INSERT` of 5 departments and 30 employee rows, **12 filtering/sorting queries** (`WHERE`, `IN`, `BETWEEN`, `LIKE`, `IS NULL`, `ORDER BY`, `LIMIT`/`OFFSET`), and transactional `UPDATE`/`DELETE` safety (demonstrating the danger of omitting `WHERE`, safely rolled back).
2. **[`schema.sql`](schema.sql)** — Clean-start MySQL 8.0 DDL for `campus_lost_found` creating all 11 3NF tables (`role`, `app_user`, `user_role`, `category`, `location`, `lost_report`, `found_item`, `match_suggestion`, `claim`, `handover`, `notification`) with PKs, FKs, `UNIQUE`, and `CHECK` constraints.
3. **[`seed.sql`](seed.sql)** — Multi-row `INSERT` seed dataset with **$\ge$ 20 rows per main table**:
   - `app_user`: **25 rows** (`user_role`: **27 rows**)
   - `lost_report`: **25 rows**
   - `found_item`: **33 rows**
   - `match_suggestion`: **22 rows**
   - `claim`: **27 rows**
   - `handover`: **20 rows**
   - `notification`: **25 rows**
   - Reference tables: `role` (4), `category` (7), `location` (10)
4. **[`queries.sql`](queries.sql)** — Campus Lost & Found filtering/sorting queries (`WHERE`, `IN`, `BETWEEN`, `LIKE`, `IS NULL`, `ORDER BY`, `LIMIT`/`OFFSET`) and safe transactional `INSERT`/`UPDATE`/`DELETE` operations.

---

## 2. How to Run from Scratch in MySQL 8.0

```bash
mysql -u root -p < employees_departments_lab.sql
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql
mysql -u root -p < queries.sql
```
