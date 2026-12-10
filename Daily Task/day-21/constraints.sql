-- =============================================================================
-- Day 21: Views, Indexing & Constraints (MySQL 8.0)
-- Covers:
--   Part A: Yesterday's E-Commerce DB (ecommerce_joins_db from Day 20)
--     1. Add PK/FK, UNIQUE, CHECK, NOT NULL, DEFAULT & ON DELETE CASCADE/SET NULL/RESTRICT
--     2. Create B-tree, composite & unique indexes + EXPLAIN before/after
--     3. Create reporting view & security view
--     4. Test cascading deletes (CASCADE / SET NULL / RESTRICT)
--     5. Prove EVERY constraint rejects bad data with a failing INSERT/DELETE
--   Part B: Project DB (campus_lost_found)
--     1. Verify 2 justified indexes (EXPLAIN) & 1 reporting view (vw_admin_recovery_dashboard)
--     2. Prove EVERY business-rule constraint (incl. FR6 guard) rejects bad data
--
-- Note: Because failing INSERT/DELETE statements intentionally raise SQL errors,
--       run with `mysql -f -u root -p < constraints.sql` in MySQL CLI to observe
--       all expected error rejections without halting at the first test.
-- =============================================================================

-- =============================================================================
-- PART A: E-COMMERCE DATABASE (ecommerce_joins_db)
-- =============================================================================
USE ecommerce_joins_db;

-- -----------------------------------------------------------------------------
-- A1. Add NOT NULL, DEFAULT, UNIQUE, CHECK, and FOREIGN KEY Constraints
-- -----------------------------------------------------------------------------

-- NOT NULL + DEFAULT rules
ALTER TABLE customers MODIFY email VARCHAR(100) NOT NULL;
ALTER TABLE customers MODIFY tier  VARCHAR(20)  NOT NULL DEFAULT 'STANDARD';
ALTER TABLE orders    MODIFY status VARCHAR(25) NOT NULL DEFAULT 'PENDING';
ALTER TABLE products  MODIFY stock_qty INT      NOT NULL DEFAULT 0;

-- UNIQUE constraints (also backed by Unique B-tree indexes in InnoDB)
ALTER TABLE categories ADD CONSTRAINT uq_cat_name   UNIQUE (category_name);
ALTER TABLE products   ADD CONSTRAINT uq_prod_sku   UNIQUE (sku);
ALTER TABLE customers  ADD CONSTRAINT uq_cust_email UNIQUE (email);
ALTER TABLE employees  ADD CONSTRAINT uq_emp_code   UNIQUE (emp_code);

-- CHECK constraints (domain & business-rule invariants)
ALTER TABLE products    ADD CONSTRAINT chk_prod_price     CHECK (unit_price > 0);
ALTER TABLE products    ADD CONSTRAINT chk_prod_stock     CHECK (stock_qty >= 0);
ALTER TABLE customers   ADD CONSTRAINT chk_cust_tier      CHECK (tier IN ('STANDARD', 'SILVER', 'GOLD', 'PLATINUM'));
ALTER TABLE customers   ADD CONSTRAINT chk_cust_email_fmt CHECK (email LIKE '%_@_%._%');
ALTER TABLE orders      ADD CONSTRAINT chk_ord_status     CHECK (status IN ('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED'));
ALTER TABLE orders      ADD CONSTRAINT chk_ord_discount   CHECK (discount_amount IS NULL OR discount_amount >= 0);
ALTER TABLE order_items ADD CONSTRAINT chk_oi_qty         CHECK (quantity > 0);
ALTER TABLE order_items ADD CONSTRAINT chk_oi_price       CHECK (unit_price > 0);

-- FOREIGN KEY constraints with explicit CASCADE / SET NULL / RESTRICT actions
ALTER TABLE products
    ADD CONSTRAINT fk_prod_cat FOREIGN KEY (category_id) REFERENCES categories(category_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;
ALTER TABLE products
    ADD CONSTRAINT fk_prod_sup FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
        ON UPDATE CASCADE ON DELETE SET NULL;

ALTER TABLE employees
    ADD CONSTRAINT fk_emp_mgr FOREIGN KEY (manager_id) REFERENCES employees(emp_id)
        ON UPDATE CASCADE ON DELETE SET NULL;

ALTER TABLE orders
    ADD CONSTRAINT fk_ord_cust FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;
ALTER TABLE orders
    ADD CONSTRAINT fk_ord_emp FOREIGN KEY (handled_by_emp_id) REFERENCES employees(emp_id)
        ON UPDATE CASCADE ON DELETE SET NULL;

ALTER TABLE order_items
    ADD CONSTRAINT fk_oi_ord FOREIGN KEY (order_id) REFERENCES orders(order_id)
        ON UPDATE CASCADE ON DELETE CASCADE;
ALTER TABLE order_items
    ADD CONSTRAINT fk_oi_prod FOREIGN KEY (product_id) REFERENCES products(product_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

-- -----------------------------------------------------------------------------
-- A2. Composite & B-Tree Indexing + EXPLAIN Before / After
-- -----------------------------------------------------------------------------

-- EXPLAIN BEFORE composite index (expected: full table scan, type = ALL, key = NULL)
EXPLAIN
SELECT order_id, customer_id, order_date, status
FROM orders
WHERE status = 'DELIVERED'
  AND order_date BETWEEN '2026-11-01' AND '2026-12-10'
ORDER BY order_date DESC;

-- Create composite B-tree index (covers filter + range sort + selected customer_id)
CREATE INDEX idx_orders_status_date_cust
    ON orders (status, order_date, customer_id);

-- Secondary composite B-tree index for customer tier + city segmentation
CREATE INDEX idx_cust_tier_city
    ON customers (tier, city);

-- EXPLAIN AFTER composite index (expected: range/index scan on idx_orders_status_date_cust)
EXPLAIN
SELECT order_id, customer_id, order_date, status
FROM orders
WHERE status = 'DELIVERED'
  AND order_date BETWEEN '2026-11-01' AND '2026-12-10'
ORDER BY order_date DESC;

-- -----------------------------------------------------------------------------
-- A3. Reporting View & Security View
-- -----------------------------------------------------------------------------

-- Reporting View: pre-aggregated category revenue excluding cancelled orders
CREATE OR REPLACE VIEW vw_category_sales_summary AS
SELECT
    cat.category_id,
    cat.category_name,
    COUNT(DISTINCT p.product_id)                                        AS catalog_products,
    COUNT(DISTINCT active_oi.order_id)                                  AS active_orders,
    COALESCE(SUM(active_oi.quantity), 0)                                AS total_units_sold,
    ROUND(COALESCE(SUM(active_oi.quantity * active_oi.unit_price), 0), 2) AS gross_revenue
FROM categories cat
LEFT JOIN products p
    ON p.category_id = cat.category_id
LEFT JOIN (
    SELECT oi.product_id, oi.order_id, oi.quantity, oi.unit_price
    FROM order_items oi
    INNER JOIN orders o ON o.order_id = oi.order_id
    WHERE o.status <> 'CANCELLED'
) AS active_oi
    ON active_oi.product_id = p.product_id
GROUP BY cat.category_id, cat.category_name;

-- Security View: exposes non-PII customer profile attributes (omits email)
CREATE OR REPLACE VIEW vw_customer_public_directory AS
SELECT
    customer_id,
    full_name,
    city,
    tier,
    signup_date
FROM customers;

SELECT * FROM vw_category_sales_summary ORDER BY gross_revenue DESC;
SELECT * FROM vw_customer_public_directory ORDER BY customer_id ASC;

-- -----------------------------------------------------------------------------
-- A4. Cascading Delete Tests & DEFAULT Proof (Safely rolled back)
-- -----------------------------------------------------------------------------

-- Proof of DEFAULT: insert customer omitting `tier` -> automatically becomes 'STANDARD'
START TRANSACTION;
INSERT INTO customers (customer_id, full_name, email, city, signup_date)
VALUES (99, 'Default Tier Test', 'default.test@shop.in', 'Salem', '2026-12-10');
SELECT customer_id, full_name, tier FROM customers WHERE customer_id = 99;
ROLLBACK;

-- Proof of ON DELETE CASCADE: deleting order 101 automatically removes its 2 order_items
START TRANSACTION;
SELECT COUNT(*) AS order_101_items_before FROM order_items WHERE order_id = 101;
DELETE FROM orders WHERE order_id = 101;
SELECT COUNT(*) AS order_101_items_after_cascade FROM order_items WHERE order_id = 101;
ROLLBACK;

-- Proof of ON DELETE SET NULL: deleting employee 4 sets orders.handled_by_emp_id = NULL
START TRANSACTION;
SELECT COUNT(*) AS orders_handled_by_emp4_before FROM orders WHERE handled_by_emp_id = 4;
DELETE FROM employees WHERE emp_id = 4;
SELECT COUNT(*) AS orders_with_null_handler_after FROM orders WHERE order_id IN (101, 102, 108, 112, 116) AND handled_by_emp_id IS NULL;
ROLLBACK;

-- -----------------------------------------------------------------------------
-- A5. Failing Constraint Tests (Every Constraint Proven to Reject Bad Data)
-- -----------------------------------------------------------------------------

-- [FAIL TEST A1] PRIMARY KEY violation: duplicate customer_id = 1
INSERT INTO customers (customer_id, full_name, email, city, tier, signup_date)
VALUES (1, 'Duplicate PK User', 'dup.pk@shop.in', 'Chennai', 'STANDARD', '2026-12-10');

-- [FAIL TEST A2] NOT NULL violation: NULL email in customers
INSERT INTO customers (customer_id, full_name, email, city, tier, signup_date)
VALUES (100, 'Null Email User', NULL, 'Chennai', 'STANDARD', '2026-12-10');

-- [FAIL TEST A3] UNIQUE violation: duplicate email 'asmitha.b@shop.in'
INSERT INTO customers (customer_id, full_name, email, city, tier, signup_date)
VALUES (101, 'Duplicate Email User', 'asmitha.b@shop.in', 'Chennai', 'GOLD', '2026-12-10');

-- [FAIL TEST A4] UNIQUE violation: duplicate SKU 'SKU-EL-101'
INSERT INTO products (sku, product_name, category_id, supplier_id, unit_price, stock_qty)
VALUES ('SKU-EL-101', 'Fake Laptop', 1, 1, 500.00, 5);

-- [FAIL TEST A5] CHECK violation: negative unit_price (-10.00)
INSERT INTO products (sku, product_name, category_id, supplier_id, unit_price, stock_qty)
VALUES ('SKU-BAD-01', 'Negative Price Item', 1, 1, -10.00, 5);

-- [FAIL TEST A6] CHECK violation: negative stock_qty (-3)
INSERT INTO products (sku, product_name, category_id, supplier_id, unit_price, stock_qty)
VALUES ('SKU-BAD-02', 'Negative Stock Item', 1, 1, 100.00, -3);

-- [FAIL TEST A7] CHECK violation: order_items quantity = 0 (must be > 0)
INSERT INTO order_items (order_id, product_id, quantity, unit_price)
VALUES (101, 1, 0, 950.00);

-- [FAIL TEST A8] CHECK violation: invalid order status 'ARCHIVED'
INSERT INTO orders (order_id, customer_id, handled_by_emp_id, order_date, status)
VALUES (999, 1, 4, '2026-12-10', 'ARCHIVED');

-- [FAIL TEST A9] CHECK violation: invalid customer tier 'DIAMOND'
INSERT INTO customers (customer_id, full_name, email, city, tier, signup_date)
VALUES (102, 'Bad Tier User', 'bad.tier@shop.in', 'Chennai', 'DIAMOND', '2026-12-10');

-- [FAIL TEST A10] FOREIGN KEY violation: non-existent customer_id = 9999
INSERT INTO orders (order_id, customer_id, handled_by_emp_id, order_date, status)
VALUES (998, 9999, 4, '2026-12-10', 'PENDING');

-- [FAIL TEST A11] ON DELETE RESTRICT violation: cannot delete customer 1 who has orders
DELETE FROM customers WHERE customer_id = 1;


-- =============================================================================
-- PART B: PROJECT SCHEMA VERIFICATION (campus_lost_found)
-- Prerequisite: Project/database/schema.sql + Project/database/seed.sql loaded
-- =============================================================================
USE campus_lost_found;

-- -----------------------------------------------------------------------------
-- B1. EXPLAIN Verification for the 2 Justified Project Indexes & Reporting View
-- -----------------------------------------------------------------------------

-- Index 1 (idx_found_status_expiry): FR7 expiry & active custody sweep
EXPLAIN
SELECT found_id, title, custody_locker_id, expiry_date
FROM found_item
WHERE status IN ('IN_CUSTODY', 'CLAIM_PENDING')
  AND expiry_date <= '2027-02-05'
ORDER BY expiry_date ASC;

-- Index 2 (idx_claim_status_submitted): FR4/FR5 Security Desk FIFO queue
EXPLAIN
SELECT claim_id, found_id, claimant_user_id, submitted_at
FROM claim
WHERE status = 'PENDING_VERIFICATION'
ORDER BY submitted_at ASC;

-- Reporting View (vw_admin_recovery_dashboard): FR8 Recovery Rate Dashboard
SELECT * FROM vw_admin_recovery_dashboard ORDER BY recovery_rate_pct DESC;

-- -----------------------------------------------------------------------------
-- B2. Cascading Delete & SET NULL Tests on Project Tables (Rolled back)
-- -----------------------------------------------------------------------------

-- ON DELETE CASCADE (lost_report -> match_suggestion) + ON DELETE SET NULL (lost_report -> claim.lost_id)
START TRANSACTION;
SELECT COUNT(*) AS sugg_before FROM match_suggestion WHERE lost_id = 'LOST-1007';
SELECT claim_id, lost_id AS claim_lost_before FROM claim WHERE claim_id = 'CLM-3024';
DELETE FROM lost_report WHERE lost_id = 'LOST-1007';
SELECT COUNT(*) AS sugg_after_cascade FROM match_suggestion WHERE lost_id = 'LOST-1007';
SELECT claim_id, lost_id AS claim_lost_after_set_null FROM claim WHERE claim_id = 'CLM-3024';
ROLLBACK;

-- -----------------------------------------------------------------------------
-- B3. Failing Constraint Tests on campus_lost_found (All Business Rules)
-- -----------------------------------------------------------------------------

-- [FAIL TEST P1] chk_user_email_format: invalid email format
INSERT INTO app_user (user_id, username, full_name, email, department, password_hash)
VALUES ('USR-999', 'bad_user', 'Bad Email', 'not-a-valid-email', 'CS', '$2a$10$bad');

-- [FAIL TEST P2] chk_cat_expiry_days: default_expiry_days <= 0
INSERT INTO category (category_code, display_name, default_expiry_days)
VALUES ('INVALID_CAT', 'Zero Expiry', 0);

-- [FAIL TEST P3] chk_lost_value: negative estimated_value
INSERT INTO lost_report (lost_id, reporter_user_id, category_id, location_id, title, description, lost_date, estimated_value, status)
VALUES ('LOST-9901', 'USR-001', 1, 1, 'Bad Value Item', 'Negative price', '2026-12-06', -25.00, 'REPORTED');

-- [FAIL TEST P4] chk_lost_status: invalid lifecycle status 'STOLEN'
INSERT INTO lost_report (lost_id, reporter_user_id, category_id, location_id, title, description, lost_date, estimated_value, status)
VALUES ('LOST-9902', 'USR-001', 1, 1, 'Bad Status Item', 'Invalid status', '2026-12-06', 50.00, 'STOLEN');

-- [FAIL TEST P5] chk_found_status: invalid lifecycle status 'DISPOSED'
INSERT INTO found_item (found_id, finder_user_id, category_id, location_id, title, description, found_date, custody_locker_id, secret_verification_hint, status, expiry_date)
VALUES ('FOUND-9901', 'USR-004', 1, 1, 'Bad Found Status', 'Test', '2026-12-06', 'LOCKER-X', 'Hint', 'DISPOSED', '2027-02-04');

-- [FAIL TEST P6] chk_found_expiry_after_found: expiry_date < found_date
INSERT INTO found_item (found_id, finder_user_id, category_id, location_id, title, description, found_date, custody_locker_id, secret_verification_hint, status, expiry_date)
VALUES ('FOUND-9902', 'USR-004', 1, 1, 'Bad Expiry Date', 'Test', '2026-12-06', 'LOCKER-X', 'Hint', 'IN_CUSTODY', '2026-11-01');

-- [FAIL TEST P7] chk_match_score: match_score > 1.00
INSERT INTO match_suggestion (suggestion_id, lost_id, found_id, match_score, confidence_level, rationale)
VALUES ('SUGG-9901', 'LOST-1022', 'FOUND-2028', 1.25, 'HIGH', 'Score out of bounds');

-- [FAIL TEST P8] chk_match_confidence: invalid confidence_level 'EXTREME'
INSERT INTO match_suggestion (suggestion_id, lost_id, found_id, match_score, confidence_level, rationale)
VALUES ('SUGG-9902', 'LOST-1022', 'FOUND-2028', 0.85, 'EXTREME', 'Invalid confidence');

-- [FAIL TEST P9] chk_claim_status: invalid claim status 'MAYBE'
INSERT INTO claim (claim_id, found_id, claimant_user_id, quiz_answer_secret, status)
VALUES ('CLM-9901', 'FOUND-2028', 'USR-001', 'Secret', 'MAYBE');

-- [FAIL TEST P10] chk_claim_review_time: reviewed_at earlier than submitted_at
INSERT INTO claim (claim_id, found_id, claimant_user_id, reviewed_by_officer_id, quiz_answer_secret, status, submitted_at, reviewed_at)
VALUES ('CLM-9902', 'FOUND-2028', 'USR-001', 'USR-004', 'Secret', 'REJECTED', '2026-12-06 12:00:00', '2026-12-05 10:00:00');

-- [FAIL TEST P11] FR6 uq_fr6_single_approved_claim: second APPROVED claim on FOUND-2021 rejected!
INSERT INTO claim (claim_id, found_id, claimant_user_id, reviewed_by_officer_id, quiz_answer_secret, status, submitted_at, reviewed_at)
VALUES ('CLM-9903', 'FOUND-2021', 'USR-002', 'USR-004', 'Duplicate claim attempt', 'APPROVED', '2026-12-06 12:00:00', '2026-12-06 12:30:00');

-- [FAIL TEST P12] Handover 1:1 UNIQUE constraint: second handover for FOUND-2001 rejected!
INSERT INTO handover (handover_id, claim_id, found_id, officer_user_id, recipient_name, recipient_gov_id_no, signature_hash, locker_released)
VALUES ('HND-9901', 'CLM-3021', 'FOUND-2001', 'USR-004', 'Imposter', 'ID-999', 'SIG-FAKE', 'LOCKER-SEC-A01');

-- [FAIL TEST P13] chk_notif_type: invalid notif_type 'PROMO_SPAM'
INSERT INTO notification (notification_id, recipient_user_id, title, message, notif_type)
VALUES ('NOTIF-9901', 'USR-001', 'Promo', 'Invalid type', 'PROMO_SPAM');

-- [FAIL TEST P14] ON DELETE RESTRICT: cannot delete FOUND-2001 referenced by claim/handover
DELETE FROM found_item WHERE found_id = 'FOUND-2001';
