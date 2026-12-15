# Day 23 — AI Validation Log (Modern Java Streams & SQL)

**Project:** Campus Lost & Found Portal (JFS-40)  
**Deliverable:** AI Validation Log (`Daily Task/day-23/`)  
**Verification Standard:** Every AI-generated Java Stream pipeline (3) and SQL report (3) was executed against a deterministic test dataset with known answers; defects were logged and corrected versions verified 100%.

---

## Part A: AI-Generated Java Stream Pipelines (3 Verified Cases)

Executed via [`AiStreamValidationLab.java`](AiStreamValidationLab.java) (`javac` + `java`).

### Stream Case 1 — Side Effects & Non-Thread-Safe Parallel Mutation
- **Written Requirement:** Identify active (`IN_CUSTODY` / `CLAIM_PENDING`) found items held $\ge$ 60 days as of `2026-12-06`, group counts by category, and return sorted IDs without mutating external collections.
- **Known Expected Result:** `IDs = [FOUND-106, FOUND-107, FOUND-108]`, `Counts = {CLOTHING=1, KEYS=1, OTHER=1}`.
- **AI-Generated Code (Flawed):**
  ```java
  List<String> aiIds = new ArrayList<>();
  Map<String, Long> aiCounts = new HashMap<>();
  items.parallelStream()
       .filter(f -> "IN_CUSTODY".equals(f.status()) || "CLAIM_PENDING".equals(f.status()))
       .filter(f -> ChronoUnit.DAYS.between(f.foundDate(), REF_DATE) >= 60)
       .forEach(f -> { aiIds.add(f.foundId()); aiCounts.merge(f.category(), 1L, Long::sum); });
  ```
- **Errors Caught:** Mutates unsynchronized `ArrayList` and `HashMap` inside `parallelStream().forEach(...)`. On a 600-item stress pass, `aiIds.size()` dropped to `544` (56 lost writes!) and produced unsorted output.
- **Corrected Version:** Stateless `.toList()` + `.sorted()` + `Collectors.groupingBy(FoundRecord::category, TreeMap::new, Collectors.counting())`.
- **Verified Output:** `IDs=[FOUND-106, FOUND-107, FOUND-108]`, `Counts={CLOTHING=1, KEYS=1, OTHER=1}` (**PASS**).

### Stream Case 2 — Wrong Collector (`Collectors.toMap` Duplicate Key Crash)
- **Written Requirement:** Build a `category -> latest FoundRecord title` lookup map (by `foundDate`) and compute average turnaround days for `HANDED_OVER` items per category.
- **Known Expected Result:** Titles `{CLOTHING=Gray Cotton Hoodie, ELECTRONICS=Sony Headphones, KEYS=Silver Scooter Key, OTHER=Wooden Umbrella}`; Avg Turnaround `{ELECTRONICS=1.5, KEYS=2.0}`.
- **AI-Generated Code (Flawed):**
  ```java
  Map<String, String> aiMap = dataset.stream()
      .collect(Collectors.toMap(FoundRecord::category, FoundRecord::title));
  ```
- **Errors Caught:** Two-argument `Collectors.toMap` crashes with `IllegalStateException: Duplicate key ELECTRONICS` whenever multiple items share a category.
- **Corrected Version:** `Collectors.groupingBy(FoundRecord::category, TreeMap::new, Collectors.collectingAndThen(Collectors.maxBy(Comparator.comparing(FoundRecord::foundDate)), opt -> opt.map(FoundRecord::title).orElse("")))` and `Collectors.averagingDouble(...)`.
- **Verified Output:** Exact match on both maps (`ELECTRONICS=1.5`, `KEYS=2.0`) (**PASS**).

### Stream Case 3 — Readability & Unsafe `Optional.get()` on Empty Stream
- **Written Requirement:** Return top 2 `REPORTED`/`MATCHED` lost items with `estimatedValue >= 50.00` for a department formatted as `ID:Title($Value)`, or `"NONE"` when empty.
- **Known Expected Result:** `"Computer Science"` $\rightarrow$ `"LOST-01:MacBook Air($1199.00), LOST-02:Sony XM4($348.00)"`; `"Electronics & Comm"` $\rightarrow$ `"NONE"`.
- **AI-Generated Code (Flawed):** Chained `.findFirst().get()` without `isPresent()` or `orElse(...)`, crashing with `NoSuchElementException` on `"Electronics & Comm"`.
- **Corrected Version:** Clean `topTwoLostSummary(...)` helper with `.sorted(...).limit(2).map(...).toList()` and `formatted.isEmpty() ? "NONE" : String.join(", ", formatted)`.
- **Verified Output:** `"Computer Science"` and `"Electronics & Comm"` (`"NONE"`) both matched (**PASS**).

---

## Part B: AI-Generated SQL Reports (3 Verified Cases)

Executed against `campus_lost_found` (`Project/database/schema.sql` + `Project/database/seed.sql`) via [`ai_sql_validation.sql`](ai_sql_validation.sql).

### SQL Case 1 — Wrong Join Filtering (`LEFT JOIN` + `WHERE` on Outer Table)
- **Written Requirement:** Return **all 7** categories with count of `CLAIM_PENDING` items (`0` when none).
- **Known Expected Row Count:** `7` rows (`4` with count `1`, `3` with count `0`).
- **AI Error Caught:** Placed `WHERE fi.status = 'CLAIM_PENDING'` after `LEFT JOIN found_item fi`, turning the outer join into an inner join and returning only **4 rows** (`BOOKS_STATIONERY`, `ELECTRONICS`, `ID_CARDS_WALLETS` dropped!).
- **Fix:** Moved `AND fi.status = 'CLAIM_PENDING'` into the `LEFT JOIN ... ON` predicate.
- **Verified Result:** `7` rows returned with exact `0` counts (**PASS**).

### SQL Case 2 — Missing `GROUP BY` Columns & M:N Join Fan-Out
- **Written Requirement:** Report `lost_reports_count`, `found_items_count`, and `total_lost_value_at_risk` across all `10` campus locations.
- **Known Expected Totals:** `SUM(lost)=25`, `SUM(found)=33`, `SUM(value)=3147.00`.
- **AI Errors Caught:**
  1. Omitted `l.location_code, l.building_name` from `GROUP BY` (`ONLY_FULL_GROUP_BY` error in MySQL 8.0).
  2. Joined `lost_report` and `found_item` directly to `location`, causing Cartesian `lost x found` inflation (e.g., `LOC-LIB-01` inflated from `5` lost / `6` found / `1392.00` to **`30` / `30` / `8352.00`**!).
- **Fix:** Pre-aggregated `lost_report` and `found_item` in separate derived tables per `location_id` before joining `location`.
- **Verified Result:** `10` rows, `sum_lost=25`, `sum_found=33`, `sum_val=3147.00` (**PASS**).

### SQL Case 3 — `HAVING` vs `WHERE` Misuse & `COUNT(*)` Null Trap
- **Written Requirement:** For items found on or after `'2026-11-15'`, list categories with $\ge 3$ found items, showing `found_count` and `handed_over_count`.
- **Known Expected Result:** `5` rows (`ELECTRONICS` 9/7, `BOOKS_STATIONERY` 5/3, `CLOTHING_ACCESSORIES` 4/3, `ID_CARDS_WALLETS` 3/2, `KEYS` 3/2).
- **AI Errors Caught:**
  1. Placed row-level filter `fi.found_date >= '2026-11-15'` inside `HAVING`, failing with `Column "fi.found_date" must be in the GROUP BY list`.
  2. Used `COUNT(*)` instead of `COUNT(h.handover_id)`, counting unhanded `NULL` join rows as handed over.
- **Fix:** Moved `fi.found_date >= '2026-11-15'` to `WHERE`, kept `HAVING COUNT(fi.found_id) >= 3`, and counted `COUNT(h.handover_id)`.
- **Verified Result:** `5` rows with exact `found_count` and `handed_over_count` (**PASS**).
