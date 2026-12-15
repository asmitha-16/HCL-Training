# Day 23: AI Integration (Modern Java Streams + SQL Validation)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 5 (AI-Augmented Development — Stream & SQL Verification)  
**Deliverables:** `AiStreamValidationLab.java`, `ai_sql_validation.sql`, `AI_VALIDATION_LOG.md`, `README.md` (plus updated `Project/AI-USAGE.md`)  
**Location:** `Daily Task/day-23/`

---

## 1. Deliverables Summary

1. **[`AiStreamValidationLab.java`](AiStreamValidationLab.java)** — Tests **3 AI-generated Java Stream pipelines** against a known Campus Lost & Found dataset, exposing:
   - **Case 1 (Side Effects & Parallel Mutation):** `parallelStream().forEach` mutating `ArrayList`/`HashMap` lost 56/600 items (`544` recorded); fixed with stateless `Collectors.groupingBy` + `.toList()`.
   - **Case 2 (Wrong Collector):** 2-arg `Collectors.toMap` crashed with `IllegalStateException: Duplicate key ELECTRONICS`; fixed with `Collectors.collectingAndThen(Collectors.maxBy(...))` and `Collectors.averagingDouble(...)`.
   - **Case 3 (Readability & Unsafe `Optional.get()`):** `.findFirst().get()` threw `NoSuchElementException` on an empty department; fixed with clean `topTwoLostSummary(...)` returning `"NONE"` safely.
2. **[`ai_sql_validation.sql`](ai_sql_validation.sql)** — Tests **3 AI-generated SQL reports** against `campus_lost_found` (`schema.sql` + `seed.sql`), catching:
   - **Case 1 (Wrong Join Filtering):** `LEFT JOIN` + `WHERE fi.status = 'CLAIM_PENDING'` dropped 3 zero-count categories (`4` rows instead of `7`); fixed by moving the filter to `ON`.
   - **Case 2 (Missing `GROUP BY` & M:N Join Fan-Out):** Multi-table join inflated `LOC-LIB-01` from `1392.00` to `8352.00` (6x); fixed via pre-aggregated derived tables (`sum_lost=25`, `sum_found=33`, `sum_val=3147.00`).
   - **Case 3 (`HAVING` vs `WHERE` & `COUNT(*)`):** `HAVING fi.found_date >= ...` failed `ONLY_FULL_GROUP_BY` and `COUNT(*)` miscounted `NULL` handovers; fixed with `WHERE` + `COUNT(h.handover_id)` + `HAVING COUNT(fi.found_id) >= 3` (`5` rows).
3. **[`AI_VALIDATION_LOG.md`](AI_VALIDATION_LOG.md)** — Complete validation log comparing expected answers, AI errors, and corrected outputs.
4. **[`Project/AI-USAGE.md`](../../Project/AI-USAGE.md)** — Updated project AI log documenting **3 AI Stream corrections** and **3 AI SQL corrections** verified against known datasets.

---

## 2. How to Run

```bash
# Run Java Stream validation lab
javac AiStreamValidationLab.java
java day23.AiStreamValidationLab

# Run SQL validation queries in MySQL 8.0
mysql -f -u root -p < ai_sql_validation.sql
```
