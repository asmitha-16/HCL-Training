# Day 20: SQL Joins & Aggregations (`INNER`, `LEFT`, `RIGHT`, `FULL`, `GROUP BY`, `HAVING`)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 5 (SQL & Database — Joins & Aggregations)  
**Deliverables:** `joins.sql`, `reports.sql` (also mirrored in `Project/database/reports.sql`), `README.md`  
**Location:** `Daily Task/day-20/`

---

## 1. Deliverables Summary

1. **[`joins.sql`](joins.sql)** — Standalone MySQL 8.0 e-commerce sample database (`ecommerce_joins_db` with `categories`, `suppliers`, `products`, `customers`, `employees`, `orders`, `order_items`) answering **10 reporting questions**:
   - **Q1 (`LEFT JOIN + IS NULL`):** Customers with zero orders (`2` rows: Meera Nair, Tarun Bose).
   - **Q2 (`INNER JOIN + SUM + GROUP BY`):** Revenue & units sold per category excluding cancelled orders (`$4,882.00` total across `5` active categories).
   - **Q3 (`WHERE` vs `HAVING`):** Categories with average order revenue `> 250.00` (`Electronics` `$667.00`, `Home Office` `$288.25`).
   - **Q4 (`SELF JOIN`):** Employee–manager pairs across all `7` staff members (VP shows `NULL` manager).
   - **Q5a & Q5b (`FULL OUTER JOIN` emulated with `UNION` + Unified Directory `UNION ALL`):** Full product–supplier coverage including in-house product without supplier (`SKU-IH-901`) and supplier with zero products (`Apex Packaging Co.`).
   - **Q6 (`RIGHT JOIN`):** All `6` suppliers and their catalog SKU & stock counts.
   - **Q7 (`COUNT(*)` vs `COUNT(col)`):** Order count vs non-NULL discounted order count by customer tier.
   - **Q8 (`GROUP BY + HAVING + COUNT(DISTINCT)`):** Repeat high-value customers (`>= 2` orders and `> 400.00` spend).
   - **Q9 (`LEFT JOIN` Sales Attribution):** Employee order handling performance (`$4,882.00` reconciled with zero duplicate inflation).
   - **Q10 (`LEFT JOIN` Category Coverage):** All `6` categories including `Clearance Bundles` (`$0.00` revenue).
2. **[`reports.sql`](reports.sql)** (mirrored at [`Project/database/reports.sql`](../../Project/database/reports.sql)) — **5 Business Reports** for `campus_lost_found` aligned to **FR1–FR8**:
   - **Report 1 (`FR8` & `FR2`):** Recovery rate & average turnaround by category (`33` found items, `20` handed over).
   - **Report 2 (`FR1` & `FR2`):** Campus hotspot locations (`>= 4` combined lost + found incidents, avoiding `lost x found` Cartesian duplication via `UNION ALL`).
   - **Report 3 (`FR3` & `FR4`):** Match engine precision & claim conversion by category and confidence level.
   - **Report 4 (`FR5` & `FR6`):** Security desk officer handovers & claim review audit (pre-aggregated to prevent join multiplication).
   - **Report 5 (`FR7`):** Custody desk unclaimed backlog & 60-day expiry summary.

---

## 2. How to Run in MySQL 8.0

```bash
mysql -u root -p < joins.sql
mysql -u root -p < reports.sql
```
