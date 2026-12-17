-- =============================================================================
-- Campus Lost & Found Portal (JFS-40) — 5 Business Reports (Day 20)
-- Aligned with Functional Requirements FR1–FR8
-- Rules enforced: JOIN + GROUP BY / HAVING, accurate row counts, ZERO duplicate
-- rows from multi-table M:N fan-out.
-- =============================================================================

USE campus_lost_found;

-- -----------------------------------------------------------------------------
-- Report 1 [FR8 & FR2]: Admin Recovery Rate & Turnaround Time by Item Category
-- Join path: category (1) -> found_item (N) -> handover (0..1 via UNIQUE found_id)
-- Zero duplicate risk because found_item:handover is strictly 1:1.
-- -----------------------------------------------------------------------------
SELECT
    c.category_code,
    c.display_name                                                       AS category_name,
    COUNT(fi.found_id)                                                   AS total_found_items,
    COUNT(h.handover_id)                                                 AS handed_over_items,
    SUM(CASE WHEN fi.status IN ('IN_CUSTODY', 'CLAIM_PENDING', 'CLAIM_APPROVED')
             THEN 1 ELSE 0 END)                                          AS active_custody_items,
    SUM(CASE WHEN fi.status = 'EXPIRED_FOR_DONATION' THEN 1 ELSE 0 END)  AS expired_for_donation,
    ROUND(COUNT(h.handover_id) * 100.0 / NULLIF(COUNT(fi.found_id), 0), 2)
                                                                         AS recovery_rate_pct,
    ROUND(AVG(TIMESTAMPDIFF(DAY, fi.found_date, CAST(h.handover_timestamp AS DATE))), 1)
                                                                         AS avg_days_to_handover
FROM category c
LEFT JOIN found_item fi
    ON fi.category_id = c.category_id
LEFT JOIN handover h
    ON h.found_id = fi.found_id
GROUP BY c.category_id, c.category_code, c.display_name
HAVING COUNT(fi.found_id) >= 1
ORDER BY recovery_rate_pct DESC, total_found_items DESC;

-- -----------------------------------------------------------------------------
-- Report 2 [FR1 & FR2]: Campus Incident Hotspots (>= 4 Combined Lost + Found)
-- Avoids Cartesian fan-out (lost_count * found_count) by unifying lost & found
-- events via UNION ALL before joining location and grouping.
-- -----------------------------------------------------------------------------
SELECT
    l.location_code,
    l.building_name,
    l.custody_desk_ref,
    SUM(CASE WHEN ev.event_type = 'LOST'  THEN 1 ELSE 0 END)            AS lost_reports_count,
    SUM(CASE WHEN ev.event_type = 'FOUND' THEN 1 ELSE 0 END)            AS found_items_count,
    COUNT(ev.event_id)                                                  AS total_incidents,
    ROUND(SUM(ev.est_value), 2)                                         AS total_lost_value_at_risk
FROM location l
INNER JOIN (
    SELECT location_id, 'LOST' AS event_type, lost_id AS event_id, estimated_value AS est_value
    FROM lost_report
    UNION ALL
    SELECT location_id, 'FOUND' AS event_type, found_id AS event_id, 0.00 AS est_value
    FROM found_item
) AS ev
    ON ev.location_id = l.location_id
GROUP BY l.location_id, l.location_code, l.building_name, l.custody_desk_ref
HAVING COUNT(ev.event_id) >= 4
ORDER BY total_incidents DESC, total_lost_value_at_risk DESC;

-- -----------------------------------------------------------------------------
-- Report 3 [FR3 & FR4]: Match Engine Precision & Claim Conversion by Category
-- Evaluates active match_suggestion scores (WHERE is_dismissed = FALSE) and
-- tracks how many suggestions converted into verified/handed-over claims.
-- -----------------------------------------------------------------------------
SELECT
    c.category_code,
    c.display_name                                                       AS category_name,
    ms.confidence_level,
    COUNT(DISTINCT ms.suggestion_id)                                     AS active_suggestions,
    ROUND(AVG(ms.match_score), 3)                                        AS avg_match_score,
    COUNT(DISTINCT cl.claim_id)                                          AS converted_claims,
    COUNT(DISTINCT CASE WHEN cl.status IN ('APPROVED', 'HANDED_OVER')
                        THEN cl.claim_id END)                            AS approved_or_handed_claims
FROM category c
INNER JOIN lost_report lr
    ON lr.category_id = c.category_id
INNER JOIN match_suggestion ms
    ON ms.lost_id = lr.lost_id
LEFT JOIN claim cl
    ON cl.lost_id = ms.lost_id
   AND cl.found_id = ms.found_id
WHERE ms.is_dismissed = FALSE
GROUP BY c.category_id, c.category_code, c.display_name, ms.confidence_level
HAVING COUNT(DISTINCT ms.suggestion_id) >= 2
ORDER BY avg_match_score DESC, active_suggestions DESC;

-- -----------------------------------------------------------------------------
-- Report 4 [FR5 & FR6]: Security Desk Officer Handover & Claim Review Audit
-- Pre-aggregates reviewed claims per officer to prevent handover x claim
-- row multiplication when reporting per security officer.
-- -----------------------------------------------------------------------------
SELECT
    u.user_id,
    u.full_name                                                          AS officer_name,
    u.department,
    COUNT(h.handover_id)                                                 AS handovers_completed,
    COALESCE(MAX(cr.reviewed_claims), 0)                                 AS claims_reviewed,
    COALESCE(MAX(cr.approved_or_handed), 0)                              AS claims_approved_or_handed,
    MIN(h.handover_timestamp)                                            AS first_handover_at,
    MAX(h.handover_timestamp)                                            AS latest_handover_at
FROM app_user u
INNER JOIN user_role ur
    ON ur.user_id = u.user_id
INNER JOIN role r
    ON r.role_id = ur.role_id
LEFT JOIN handover h
    ON h.officer_user_id = u.user_id
LEFT JOIN (
    SELECT
        reviewed_by_officer_id,
        COUNT(*) AS reviewed_claims,
        SUM(CASE WHEN status IN ('APPROVED', 'HANDED_OVER') THEN 1 ELSE 0 END) AS approved_or_handed
    FROM claim
    WHERE reviewed_by_officer_id IS NOT NULL
    GROUP BY reviewed_by_officer_id
) AS cr
    ON cr.reviewed_by_officer_id = u.user_id
WHERE r.role_code = 'SECURITY_DESK'
GROUP BY u.user_id, u.full_name, u.department
HAVING COUNT(h.handover_id) >= 1
ORDER BY handovers_completed DESC, u.user_id ASC;

-- -----------------------------------------------------------------------------
-- Report 5 [FR7]: Custody Desk Unclaimed Backlog & 60-Day Expiry Summary
-- Groups unclaimed inventory by custody desk, category, and lifecycle status
-- so facilities & security teams can clear lockers and prepare donation batches.
-- -----------------------------------------------------------------------------
SELECT
    l.custody_desk_ref,
    c.category_code,
    fi.status                                                            AS custody_status,
    COUNT(fi.found_id)                                                   AS item_count,
    MIN(fi.found_date)                                                   AS earliest_found_date,
    MIN(fi.expiry_date)                                                  AS nearest_expiry_date
FROM found_item fi
INNER JOIN location l
    ON l.location_id = fi.location_id
INNER JOIN category c
    ON c.category_id = fi.category_id
WHERE fi.status IN ('IN_CUSTODY', 'CLAIM_PENDING', 'EXPIRED_FOR_DONATION')
GROUP BY l.custody_desk_ref, c.category_code, fi.status
HAVING COUNT(fi.found_id) >= 1
ORDER BY
    CASE fi.status
        WHEN 'EXPIRED_FOR_DONATION' THEN 1
        WHEN 'CLAIM_PENDING'        THEN 2
        ELSE 3
    END,
    nearest_expiry_date ASC,
    l.custody_desk_ref ASC;
