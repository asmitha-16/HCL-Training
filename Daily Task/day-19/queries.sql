-- =============================================================================
-- Campus Lost & Found Portal (JFS-40) — CRUD & Filtering Queries (Day 19)
-- Covers: SELECT with WHERE, IN, BETWEEN, LIKE, IS NULL, ORDER BY, LIMIT,
--         and safe INSERT / UPDATE / DELETE inside transactions.
-- =============================================================================

USE campus_lost_found;

-- 1. High-value lost reports (estimated_value BETWEEN 100 and 1500), highest value first
SELECT lost_id, title, brand, estimated_value, status
FROM lost_report
WHERE estimated_value BETWEEN 100.00 AND 1500.00
ORDER BY estimated_value DESC;

-- 2. Lost items reported in late November 2026 (DATE BETWEEN)
SELECT lost_id, title, lost_date, status
FROM lost_report
WHERE lost_date BETWEEN '2026-11-20' AND '2026-11-30'
ORDER BY lost_date ASC;

-- 3. Found items currently open or approved for pickup (IN)
SELECT found_id, title, custody_locker_id, status, expiry_date
FROM found_item
WHERE status IN ('IN_CUSTODY', 'CLAIM_PENDING', 'CLAIM_APPROVED')
ORDER BY found_date DESC;

-- 4. Search lost items mentioning Apple, Sony, or Dell in title/brand (LIKE)
SELECT lost_id, title, brand, color, status
FROM lost_report
WHERE title LIKE '%MacBook%'
   OR brand LIKE 'Apple%'
   OR brand LIKE 'Sony%'
ORDER BY lost_date DESC;

-- 5. Pending ownership claims not yet reviewed by a security officer (IS NULL)
SELECT claim_id, found_id, claimant_user_id, submitted_at, status
FROM claim
WHERE reviewed_by_officer_id IS NULL
  AND reviewed_at IS NULL
ORDER BY submitted_at ASC;

-- 6. Inactive campus users or users without phone numbers (IS NULL / BOOLEAN)
SELECT user_id, username, full_name, phone, is_active
FROM app_user
WHERE phone IS NULL OR is_active = FALSE;

-- 7. Top 5 most recent match suggestions with score >= 0.92 (WHERE + ORDER BY + LIMIT)
SELECT suggestion_id, lost_id, found_id, match_score, confidence_level
FROM match_suggestion
WHERE match_score >= 0.92 AND is_dismissed = FALSE
ORDER BY match_score DESC, suggested_at DESC
LIMIT 5;

-- 8. Unread notifications for security/admin users (WHERE + ORDER BY)
SELECT notification_id, recipient_user_id, title, notif_type, created_at
FROM notification
WHERE is_read = FALSE
ORDER BY created_at DESC
LIMIT 10;

-- 9. Items past 60-day expiry flagged for charity donation (WHERE + ORDER BY)
SELECT found_id, title, found_date, expiry_date, custody_locker_id
FROM found_item
WHERE status = 'EXPIRED_FOR_DONATION'
ORDER BY expiry_date ASC;

-- 10. Paginated found items catalog — Page 2 (10 items per page)
SELECT found_id, title, status, found_date, custody_locker_id
FROM found_item
ORDER BY found_date DESC, found_id ASC
LIMIT 10 OFFSET 10;

-- -----------------------------------------------------------------------------
-- Safe CRUD Write Operations inside Transactions (INSERT / UPDATE / DELETE)
-- -----------------------------------------------------------------------------

-- Safe INSERT + ROLLBACK demo (new lost report)
START TRANSACTION;
INSERT INTO lost_report (lost_id, reporter_user_id, category_id, location_id, title, description, lost_date, brand, color, distinctive_features, estimated_value, status)
VALUES ('LOST-9999', 'USR-001', 1, 1, 'Test iPad Air', 'Temp test entry', '2026-12-06', 'Apple', 'Blue', 'Clear case', 599.00, 'REPORTED');
SELECT * FROM lost_report WHERE lost_id = 'LOST-9999';
ROLLBACK;

-- Safe UPDATE with WHERE: mark unread notification NOTIF-6009 as read
START TRANSACTION;
UPDATE notification
SET is_read = TRUE
WHERE notification_id = 'NOTIF-6009' AND is_read = FALSE;
SELECT notification_id, is_read FROM notification WHERE notification_id = 'NOTIF-6009';
COMMIT;

-- Safe DELETE with WHERE (Demonstrating danger of omitting WHERE -> rolled back)
START TRANSACTION;
DELETE FROM notification WHERE notification_id = 'NOTIF-6025';
SELECT COUNT(*) AS remaining_notifications FROM notification;
ROLLBACK;
