-- =============================================================================
-- Assessment 2 (Day 24) — SQL Checkpoint: Campus Lost & Found Portal (JFS-40)
-- Database: campus_lost_found (MySQL 8.0, 3NF Normalized Schema)
-- Covers A2 SQL Rubric:
--   * Filtering & Sorting (WHERE, BETWEEN, IN, LIKE, IS NULL, ORDER BY, LIMIT)
--   * Multi-Table Joins (INNER, LEFT, M:N junction, pre-aggregated subqueries)
--   * Aggregations & Grouping (COUNT, SUM, AVG, GROUP BY, HAVING)
--   * Subqueries, Views, Composite Indexes & EXPLAIN
--   * ACID Transactions (START TRANSACTION, SELECT ... FOR UPDATE, COMMIT,
--     SAVEPOINT, Forced Failure ROLLBACK)
-- =============================================================================

USE campus_lost_found;

-- -----------------------------------------------------------------------------
-- Q1 [FR1 — Filtering, Multi-Table INNER JOIN, BETWEEN, IN, ORDER BY]:
-- List active high-value lost reports (estimated_value BETWEEN 50.00 AND 1500.00
-- and status IN ('REPORTED', 'MATCHED')) with reporter name, category, and
-- campus location, ordered from highest value to lowest.
-- -----------------------------------------------------------------------------
SELECT
    lr.lost_id,
    lr.title,
    c.category_code,
    l.building_name,
    u.full_name       AS reporter_name,
    lr.estimated_value,
    lr.lost_date,
    lr.status
FROM lost_report lr
INNER JOIN category c ON c.category_id = lr.category_id
INNER JOIN location l ON l.location_id = lr.location_id
INNER JOIN app_user u ON u.user_id     = lr.reporter_user_id
WHERE lr.estimated_value BETWEEN 50.00 AND 1500.00
  AND lr.status IN ('REPORTED', 'MATCHED')
ORDER BY lr.estimated_value DESC, lr.lost_date DESC;

-- -----------------------------------------------------------------------------
-- Q2 [FR1 & FR3 — LEFT JOIN + IS NULL (Unmatched Gap Detection)]:
-- Identify all lost reports that currently have ZERO match suggestions in the
-- matching engine so security/admin staff can inspect them manually.
-- -----------------------------------------------------------------------------
SELECT
    lr.lost_id,
    lr.title,
    c.display_name   AS category_name,
    l.location_code,
    lr.lost_date,
    lr.estimated_value,
    lr.status
FROM lost_report lr
INNER JOIN category c         ON c.category_id = lr.category_id
INNER JOIN location l         ON l.location_id = lr.location_id
LEFT JOIN match_suggestion ms ON ms.lost_id    = lr.lost_id
WHERE ms.suggestion_id IS NULL
ORDER BY lr.lost_date DESC, lr.lost_id ASC;

-- -----------------------------------------------------------------------------
-- Q3 [FR8 — Category-Wise Recovery Rate KPI & Turnaround (GROUP BY + HAVING)]:
-- Calculate total found items, handed-over items, active custody count,
-- recovery rate %, and average days-to-handover per category for categories
-- with at least 3 found items (HAVING), plus verify the reporting VIEW.
-- -----------------------------------------------------------------------------
SELECT
    c.category_code,
    c.display_name                                                      AS category_name,
    COUNT(fi.found_id)                                                  AS total_found_items,
    COUNT(h.handover_id)                                                AS handed_over_items,
    SUM(CASE WHEN fi.status IN ('IN_CUSTODY', 'CLAIM_PENDING', 'CLAIM_APPROVED')
             THEN 1 ELSE 0 END)                                         AS active_custody_items,
    ROUND(COUNT(h.handover_id) * 100.0 / NULLIF(COUNT(fi.found_id), 0), 2)
                                                                        AS recovery_rate_pct,
    ROUND(AVG(TIMESTAMPDIFF(DAY, fi.found_date, CAST(h.handover_timestamp AS DATE))), 1)
                                                                        AS avg_days_to_handover
FROM category c
LEFT JOIN found_item fi ON fi.category_id = c.category_id
LEFT JOIN handover h    ON h.found_id     = fi.found_id
GROUP BY c.category_id, c.category_code, c.display_name
HAVING COUNT(fi.found_id) >= 3
ORDER BY recovery_rate_pct DESC, total_found_items DESC;

-- Cross-check full 7-category reporting view defined in schema.sql
SELECT * FROM vw_admin_recovery_dashboard ORDER BY total_found_items DESC, category_code ASC;

-- -----------------------------------------------------------------------------
-- Q4 [FR1 & FR2 — Campus Incident Hotspots via UNION ALL (Zero Fan-Out)]:
-- Identify campus locations with >= 4 combined lost + found incidents without
-- Cartesian lost x found row multiplication.
-- -----------------------------------------------------------------------------
SELECT
    l.location_code,
    l.building_name,
    l.custody_desk_ref,
    SUM(CASE WHEN ev.event_type = 'LOST'  THEN 1 ELSE 0 END) AS lost_reports_count,
    SUM(CASE WHEN ev.event_type = 'FOUND' THEN 1 ELSE 0 END) AS found_items_count,
    COUNT(ev.event_id)                                       AS total_incidents,
    ROUND(SUM(ev.est_value), 2)                              AS total_lost_value_at_risk
FROM location l
INNER JOIN (
    SELECT location_id, 'LOST'  AS event_type, lost_id  AS event_id, estimated_value AS est_value FROM lost_report
    UNION ALL
    SELECT location_id, 'FOUND' AS event_type, found_id AS event_id, 0.00            AS est_value FROM found_item
) AS ev ON ev.location_id = l.location_id
GROUP BY l.location_id, l.location_code, l.building_name, l.custody_desk_ref
HAVING COUNT(ev.event_id) >= 4
ORDER BY total_incidents DESC, total_lost_value_at_risk DESC;

-- -----------------------------------------------------------------------------
-- Q5 [FR5 & FR6 — Security Desk Officer Audit (Pre-Aggregated Derived Table)]:
-- Report every SECURITY_DESK officer's completed handovers, total claims
-- reviewed, and claims approved/handed over without handover x claim inflation.
-- -----------------------------------------------------------------------------
SELECT
    u.user_id,
    u.full_name                         AS officer_name,
    u.department,
    COUNT(h.handover_id)                AS handovers_completed,
    COALESCE(MAX(cr.reviewed_claims), 0) AS claims_reviewed,
    COALESCE(MAX(cr.approved_count), 0)  AS claims_approved_or_handed,
    MAX(h.handover_timestamp)           AS latest_handover_at
FROM app_user u
INNER JOIN user_role ur ON ur.user_id = u.user_id
INNER JOIN role r       ON r.role_id  = ur.role_id
LEFT JOIN handover h    ON h.officer_user_id = u.user_id
LEFT JOIN (
    SELECT
        reviewed_by_officer_id,
        COUNT(*) AS reviewed_claims,
        SUM(CASE WHEN status IN ('APPROVED', 'HANDED_OVER') THEN 1 ELSE 0 END) AS approved_count
    FROM claim
    WHERE reviewed_by_officer_id IS NOT NULL
    GROUP BY reviewed_by_officer_id
) AS cr ON cr.reviewed_by_officer_id = u.user_id
WHERE r.role_code = 'SECURITY_DESK'
GROUP BY u.user_id, u.full_name, u.department
ORDER BY handovers_completed DESC, u.user_id ASC;

-- -----------------------------------------------------------------------------
-- Q6 [FR1 — Correlated Subquery: Lost Items Above Their Category Average Value]:
-- Find all lost reports whose estimated_value strictly exceeds the average
-- estimated_value of lost reports in the same category.
-- -----------------------------------------------------------------------------
SELECT
    lr.lost_id,
    lr.title,
    c.category_code,
    lr.estimated_value,
    ROUND((SELECT AVG(lr2.estimated_value)
           FROM lost_report lr2
           WHERE lr2.category_id = lr.category_id), 2) AS category_avg_value,
    u.full_name AS reporter_name
FROM lost_report lr
INNER JOIN category c ON c.category_id = lr.category_id
INNER JOIN app_user u ON u.user_id     = lr.reporter_user_id
WHERE lr.estimated_value > (
    SELECT AVG(lr2.estimated_value)
    FROM lost_report lr2
    WHERE lr2.category_id = lr.category_id
)
ORDER BY lr.estimated_value DESC;

-- -----------------------------------------------------------------------------
-- Q7 [FR7 & FR4 — Composite Index Usage (EXPLAIN) & Operational Queues]:
-- (a) 60-day expiry sweep & active custody items using idx_found_status_expiry
-- (b) Security desk FIFO pending verification queue using idx_claim_status_submitted
-- -----------------------------------------------------------------------------
EXPLAIN
SELECT found_id, title, status, expiry_date, custody_locker_id
FROM found_item
WHERE status IN ('IN_CUSTODY', 'CLAIM_PENDING', 'EXPIRED_FOR_DONATION')
  AND expiry_date <= '2027-02-05'
ORDER BY expiry_date ASC;

SELECT
    fi.found_id,
    fi.title,
    c.category_code,
    fi.status,
    fi.found_date,
    fi.expiry_date,
    fi.custody_locker_id
FROM found_item fi
INNER JOIN category c ON c.category_id = fi.category_id
WHERE fi.status IN ('IN_CUSTODY', 'CLAIM_PENDING', 'EXPIRED_FOR_DONATION')
  AND fi.expiry_date <= '2027-02-05'
ORDER BY
    CASE fi.status WHEN 'EXPIRED_FOR_DONATION' THEN 1 WHEN 'CLAIM_PENDING' THEN 2 ELSE 3 END,
    fi.expiry_date ASC;

EXPLAIN
SELECT claim_id, found_id, claimant_user_id, submitted_at
FROM claim
WHERE status = 'PENDING_VERIFICATION'
ORDER BY submitted_at ASC;

SELECT
    cl.claim_id,
    cl.found_id,
    fi.title       AS found_item_title,
    u.full_name    AS claimant_name,
    cl.submitted_at
FROM claim cl
INNER JOIN found_item fi ON fi.found_id = cl.found_id
INNER JOIN app_user u    ON u.user_id   = cl.claimant_user_id
WHERE cl.status = 'PENDING_VERIFICATION'
ORDER BY cl.submitted_at ASC;

-- -----------------------------------------------------------------------------
-- Q8 [FR3 & FR4 — Match Suggestion Precision & Claim Conversion Funnel]:
-- Analyze active match_suggestion scores by category and confidence tier, and
-- track conversion into submitted & approved/handed-over claims.
-- -----------------------------------------------------------------------------
SELECT
    c.category_code,
    ms.confidence_level,
    COUNT(DISTINCT ms.suggestion_id) AS active_suggestions,
    ROUND(AVG(ms.match_score), 3)    AS avg_match_score,
    COUNT(DISTINCT cl.claim_id)      AS total_claims_raised,
    COUNT(DISTINCT CASE WHEN cl.status IN ('APPROVED', 'HANDED_OVER')
                        THEN cl.claim_id END) AS verified_claims
FROM category c
INNER JOIN lost_report lr      ON lr.category_id = c.category_id
INNER JOIN match_suggestion ms ON ms.lost_id     = lr.lost_id
LEFT JOIN claim cl             ON cl.lost_id     = ms.lost_id AND cl.found_id = ms.found_id
WHERE ms.is_dismissed = FALSE
GROUP BY c.category_id, c.category_code, ms.confidence_level
HAVING COUNT(DISTINCT ms.suggestion_id) >= 2
ORDER BY avg_match_score DESC, active_suggestions DESC;

-- -----------------------------------------------------------------------------
-- Q9 [RBAC M:N & Notification Audit — Multi-Role Users & Unread Alerts]:
-- (a) List users assigned more than 1 role via M:N user_role (GROUP BY + HAVING)
-- (b) Summarize unread notification counts per recipient user
-- -----------------------------------------------------------------------------
SELECT
    u.user_id,
    u.full_name,
    u.department,
    COUNT(ur.role_id)                                  AS role_count,
    GROUP_CONCAT(r.role_code ORDER BY r.role_code)     AS assigned_roles
FROM app_user u
INNER JOIN user_role ur ON ur.user_id = u.user_id
INNER JOIN role r       ON r.role_id  = ur.role_id
GROUP BY u.user_id, u.full_name, u.department
HAVING COUNT(ur.role_id) > 1
ORDER BY u.user_id ASC;

SELECT
    u.user_id,
    u.full_name,
    COUNT(n.notification_id) AS total_notifications,
    SUM(CASE WHEN n.is_read = FALSE THEN 1 ELSE 0 END) AS unread_count
FROM app_user u
INNER JOIN notification n ON n.recipient_user_id = u.user_id
GROUP BY u.user_id, u.full_name
HAVING SUM(CASE WHEN n.is_read = FALSE THEN 1 ELSE 0 END) >= 1
ORDER BY unread_count DESC, u.user_id ASC;

-- -----------------------------------------------------------------------------
-- Q10 [FR5 & FR6 — ACID Transactions: SELECT ... FOR UPDATE, COMMIT, ROLLBACK,
--      and SAVEPOINT on Critical Claim Approval & Handover Workflow]:
-- -----------------------------------------------------------------------------

-- 10a. Atomic Claim Approval with Pessimistic Row Lock (COMMIT)
START TRANSACTION;
    SELECT found_id, status FROM found_item WHERE found_id = 'FOUND-2024' FOR UPDATE;
    SELECT claim_id, status FROM claim      WHERE found_id = 'FOUND-2024' FOR UPDATE;

    UPDATE claim
    SET status = 'APPROVED',
        reviewed_by_officer_id = 'USR-004',
        review_remarks = 'A2 Verification: Tournament receipt matched',
        reviewed_at = '2026-12-06 10:30:00'
    WHERE claim_id = 'CLM-3024'
      AND status = 'PENDING_VERIFICATION';

    UPDATE found_item
    SET status = 'CLAIM_APPROVED'
    WHERE found_id = 'FOUND-2024';

    INSERT INTO notification (notification_id, recipient_user_id, title, message, notif_type, reference_id, is_read)
    VALUES ('NOTIF-6026', 'USR-009', 'Claim Approved: CLM-3024',
            'Collect Yonex Racket at DESK-SPORTS-C', 'HANDOVER_READY', 'CLM-3024', FALSE);
COMMIT;

SELECT found_id, status FROM found_item WHERE found_id = 'FOUND-2024';
SELECT claim_id, status, reviewed_by_officer_id FROM claim WHERE claim_id = 'CLM-3024';

-- 10b. Forced Failure & ROLLBACK (Atomicity Guarantee on Handover)
-- Note: Run with `mysql -f` to observe fk_handover_officer rejection + ROLLBACK.
START TRANSACTION;
    UPDATE claim      SET status = 'HANDED_OVER' WHERE claim_id = 'CLM-3024';
    UPDATE found_item SET status = 'HANDED_OVER' WHERE found_id = 'FOUND-2024';

    -- Intentional FK violation ('USR-999' does not exist in app_user)
    INSERT INTO handover (handover_id, claim_id, found_id, officer_user_id,
                          recipient_name, recipient_gov_id_no, signature_hash,
                          locker_released, verification_notes)
    VALUES ('HND-5099', 'CLM-3024', 'FOUND-2024', 'USR-999',
            'Sneha K', '7376231IT109', 'SIG-SHA256-FAIL', 'LOCKER-SEC-D03', 'Forced rollback test');
ROLLBACK;

-- Confirm data remains completely consistent after ROLLBACK
SELECT found_id, status FROM found_item WHERE found_id = 'FOUND-2024';
SELECT claim_id, status FROM claim      WHERE claim_id = 'CLM-3024';
SELECT COUNT(*) AS orphan_handovers FROM handover WHERE handover_id = 'HND-5099';

-- 10c. SAVEPOINT & ROLLBACK TO SAVEPOINT (Partial Undo inside Transaction)
START TRANSACTION;
    UPDATE notification SET is_read = TRUE WHERE notification_id = 'NOTIF-6009';
    SAVEPOINT sp_notif_read;

    UPDATE notification SET is_read = TRUE WHERE notification_id = 'NOTIF-6025';
    ROLLBACK TO SAVEPOINT sp_notif_read;
    RELEASE SAVEPOINT sp_notif_read;
COMMIT;

SELECT notification_id, is_read
FROM notification
WHERE notification_id IN ('NOTIF-6009', 'NOTIF-6025')
ORDER BY notification_id;
