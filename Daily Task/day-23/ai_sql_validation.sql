-- =============================================================================
-- Day 23: AI Integration (SQL Joins & Aggregations Validation)
-- Database: campus_lost_found (MySQL 8.0)
-- Validates 3 Copilot-generated SQL reports against known seed.sql answers:
--   SQL Case 1: Wrong Join Type (INNER JOIN / WHERE on outer table drops 0-count rows)
--   SQL Case 2: Missing GROUP BY columns & M:N Join Fan-Out inflating sums/counts
--   SQL Case 3: HAVING vs WHERE misuse & COUNT(*) vs COUNT(col) null trap
-- =============================================================================

USE campus_lost_found;

-- =============================================================================
-- SQL CASE 1: Wrong Join Type & Outer-Filter Trap
-- Requirement: Return ALL 7 item categories with the count of items currently
-- in CLAIM_PENDING status (must return 7 rows, showing 0 where none pending).
-- Known Expected Answer (from seed.sql):
--   7 rows total; 4 categories have count=1 (CLOTHING_ACCESSORIES, KEYS, OTHER,
--   SPORTS_EQUIPMENT), and 3 categories have count=0.
-- =============================================================================

-- [AI-GENERATED BUGGY SQL]:
-- Uses LEFT JOIN, then filters `WHERE fi.status = 'CLAIM_PENDING'`, which silently
-- eliminates NULL outer rows and turns LEFT JOIN into INNER JOIN (only 4 rows!).
SELECT
    c.category_code,
    COUNT(fi.found_id) AS pending_claim_items
FROM category c
LEFT JOIN found_item fi
    ON fi.category_id = c.category_id
WHERE fi.status = 'CLAIM_PENDING'
GROUP BY c.category_id, c.category_code
ORDER BY pending_claim_items DESC, c.category_code ASC;

-- [CORRECTED SQL]:
-- Move the outer-table status filter into the LEFT JOIN ON clause so all 7
-- categories are preserved with pending_claim_items = 0 when unmatched.
SELECT
    c.category_code,
    COUNT(fi.found_id) AS pending_claim_items
FROM category c
LEFT JOIN found_item fi
    ON fi.category_id = c.category_id
   AND fi.status = 'CLAIM_PENDING'
GROUP BY c.category_id, c.category_code
ORDER BY pending_claim_items DESC, c.category_code ASC;

-- =============================================================================
-- SQL CASE 2: Missing GROUP BY Columns & Join Fan-Out Inflation
-- Requirement: For every campus location (10 rows), report total lost_reports,
-- total found_items, and total lost estimated_value_at_risk.
-- Known Expected Totals across all 10 locations (from seed.sql):
--   SUM(lost_reports) = 25, SUM(found_items) = 33, SUM(lost_value) = 3147.00
-- =============================================================================

-- [AI-GENERATED BUGGY SQL]:
-- Defect A: Joins lost_report and found_item directly to location in one query,
-- causing M x N row multiplication (e.g., Main Library: 4 lost * 4 found = 16 rows,
-- inflating lost_reports=16, found_items=16, and value 4x!).
-- Defect B: Omits l.location_code and l.building_name from GROUP BY (fails ONLY_FULL_GROUP_BY).
/*
SELECT
    l.location_code,
    l.building_name,
    COUNT(lr.lost_id)         AS lost_count,
    COUNT(fi.found_id)        AS found_count,
    SUM(lr.estimated_value)   AS inflated_lost_value
FROM location l
LEFT JOIN lost_report lr ON lr.location_id = l.location_id
LEFT JOIN found_item  fi ON fi.location_id = l.location_id
GROUP BY l.location_id;
*/

-- [CORRECTED SQL]:
-- Pre-aggregate lost_report and found_item independently per location_id (or
-- unify via UNION ALL), and include all non-aggregated SELECT columns in GROUP BY.
SELECT
    l.location_code,
    l.building_name,
    COALESCE(lr_agg.lost_count, 0)         AS lost_reports_count,
    COALESCE(fi_agg.found_count, 0)        AS found_items_count,
    COALESCE(lr_agg.total_lost_value, 0.00) AS total_lost_value_at_risk
FROM location l
LEFT JOIN (
    SELECT location_id,
           COUNT(*)                   AS lost_count,
           SUM(estimated_value)       AS total_lost_value
    FROM lost_report
    GROUP BY location_id
) AS lr_agg ON lr_agg.location_id = l.location_id
LEFT JOIN (
    SELECT location_id,
           COUNT(*) AS found_count
    FROM found_item
    GROUP BY location_id
) AS fi_agg ON fi_agg.location_id = l.location_id
ORDER BY (COALESCE(lr_agg.lost_count, 0) + COALESCE(fi_agg.found_count, 0)) DESC,
         l.location_code ASC;

-- =============================================================================
-- SQL CASE 3: HAVING vs WHERE Misuse & COUNT(*) vs COUNT(col) Null Trap
-- Requirement: For items found on or after '2026-11-15', show categories with
-- at least 3 found items, returning found_count and handed_over_count.
-- Known Expected Answer (from seed.sql, found_date >= '2026-11-15'):
--   ELECTRONICS (9 found, 7 handed), BOOKS_STATIONERY (5 found, 3 handed),
--   CLOTHING_ACCESSORIES (4 found, 3 handed), ID_CARDS_WALLETS (3 found, 2 handed),
--   KEYS (3 found, 2 handed) -> 5 rows total!
-- =============================================================================

-- [AI-GENERATED BUGGY SQL]:
-- Defect A: Uses COUNT(h.handover_id) replaced by COUNT(*) — counts rows where
-- handover_id is NULL (unhanded items) as 1, making handed_over_count = found_count!
-- Defect B: Places row-level filter fi.found_date >= '2026-11-15' in HAVING
-- (invalid under ONLY_FULL_GROUP_BY because fi.found_date is not in GROUP BY).
/*
SELECT
    c.category_code,
    COUNT(*) AS found_count,
    COUNT(*) AS wrong_handed_over_count
FROM category c
INNER JOIN found_item fi ON fi.category_id = c.category_id
LEFT JOIN handover h     ON h.found_id = fi.found_id
GROUP BY c.category_id, c.category_code
HAVING fi.found_date >= '2026-11-15'
   AND COUNT(*) >= 3;
*/

-- [CORRECTED SQL]:
-- Row-level predicate goes in WHERE; aggregate threshold goes in HAVING;
-- COUNT(h.handover_id) counts only non-NULL joined handover records.
SELECT
    c.category_code,
    COUNT(fi.found_id)  AS found_count,
    COUNT(h.handover_id) AS handed_over_count
FROM category c
INNER JOIN found_item fi ON fi.category_id = c.category_id
LEFT JOIN handover h     ON h.found_id = fi.found_id
WHERE fi.found_date >= '2026-11-15'
GROUP BY c.category_id, c.category_code
HAVING COUNT(fi.found_id) >= 3
ORDER BY found_count DESC, c.category_code ASC;
