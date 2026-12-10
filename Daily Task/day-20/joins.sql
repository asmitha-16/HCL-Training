-- =============================================================================
-- Day 20: Joins & Aggregations (MySQL 8.0)
-- Database: ecommerce_joins_db
-- Covers:
--   * Join types with Venn intuition: INNER, LEFT, RIGHT, FULL OUTER (via UNION), SELF JOIN
--   * GROUP BY rules (every non-aggregated SELECT column must be in GROUP BY)
--   * WHERE (row-level pre-filter) vs HAVING (group-level post-filter)
--   * COUNT(*) (all rows incl. NULLs) vs COUNT(col) (non-NULL only), SUM, AVG
--   * 10 Reporting Questions with verified row counts and zero join-duplicate inflation
-- =============================================================================

DROP DATABASE IF EXISTS ecommerce_joins_db;
CREATE DATABASE ecommerce_joins_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE ecommerce_joins_db;

-- -----------------------------------------------------------------------------
-- 1. Schema Creation (Base structure; Day 21 adds UNIQUE/CHECK/DEFAULT/FK rules)
-- -----------------------------------------------------------------------------
CREATE TABLE categories (
    category_id   INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(60) NOT NULL,
    description   VARCHAR(200) NULL
) ENGINE=InnoDB;

CREATE TABLE suppliers (
    supplier_id   INT AUTO_INCREMENT PRIMARY KEY,
    supplier_name VARCHAR(80) NOT NULL,
    country       VARCHAR(50) NOT NULL,
    contact_email VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE products (
    product_id   INT AUTO_INCREMENT PRIMARY KEY,
    sku          VARCHAR(20) NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    category_id  INT NOT NULL,
    supplier_id  INT NULL,
    unit_price   DECIMAL(10, 2) NOT NULL,
    stock_qty    INT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name   VARCHAR(80) NOT NULL,
    email       VARCHAR(100) NULL,
    city        VARCHAR(60) NOT NULL,
    tier        VARCHAR(20) NOT NULL,
    signup_date DATE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE employees (
    emp_id     INT AUTO_INCREMENT PRIMARY KEY,
    emp_code   VARCHAR(12) NOT NULL,
    full_name  VARCHAR(80) NOT NULL,
    job_title  VARCHAR(60) NOT NULL,
    manager_id INT NULL
) ENGINE=InnoDB;

CREATE TABLE orders (
    order_id          INT AUTO_INCREMENT PRIMARY KEY,
    customer_id       INT NOT NULL,
    handled_by_emp_id INT NULL,
    order_date        DATE NOT NULL,
    status            VARCHAR(25) NOT NULL,
    discount_amount   DECIMAL(10, 2) NULL
) ENGINE=InnoDB;

CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id      INT NOT NULL,
    product_id    INT NOT NULL,
    quantity      INT NOT NULL,
    unit_price    DECIMAL(10, 2) NOT NULL
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 2. Seed Data
-- -----------------------------------------------------------------------------
INSERT INTO categories (category_id, category_name, description) VALUES
(1, 'Electronics',       'Laptops, audio gear, and accessories'),
(2, 'Home Office',       'Ergonomic chairs, desks, and lighting'),
(3, 'Apparel',           'Everyday wear and outerwear'),
(4, 'Books & Media',     'Technical books and e-readers'),
(5, 'Fitness Gear',      'Home workout and sports equipment'),
(6, 'Clearance Bundles', 'Seasonal bundles (currently no active catalog items)');

INSERT INTO suppliers (supplier_id, supplier_name, country, contact_email) VALUES
(1, 'TechSource India',    'India',       'orders@techsource.in'),
(2, 'ErgoCraft Works',     'Germany',     'supply@ergocraft.de'),
(3, 'Loom & Thread Co.',   'India',       'b2b@loomthread.in'),
(4, 'PressHouse Books',    'UK',          'trade@presshouse.co.uk'),
(5, 'FitPulse Global',     'USA',         'sales@fitpulse.com'),
(6, 'Apex Packaging Co.',  'Singapore',   'hello@apexpack.sg'); -- Supplier with 0 products

INSERT INTO products (product_id, sku, product_name, category_id, supplier_id, unit_price, stock_qty) VALUES
(1,  'SKU-EL-101', 'ProBook 14 Laptop',          1, 1, 950.00, 18),
(2,  'SKU-EL-102', 'NoiseCancel Headphones',     1, 1, 220.00, 45),
(3,  'SKU-EL-103', 'USB-C 7-in-1 Hub',           1, 1,  49.00, 90),
(4,  'SKU-HO-201', 'ErgoMesh Office Chair',      2, 2, 340.00, 22),
(5,  'SKU-HO-202', 'Standing Desk Converter',    2, 2, 185.00, 15),
(6,  'SKU-HO-203', 'LED Architect Desk Lamp',    2, 2,  55.00, 60),
(7,  'SKU-AP-301', 'Merino Wool Sweater',        3, 3,  85.00, 40),
(8,  'SKU-AP-302', 'Waterproof Commuter Jacket', 3, 3, 130.00, 28),
(9,  'SKU-BK-401', 'SQL Performance Explained',  4, 4,  42.00, 75),
(10, 'SKU-BK-402', 'Designing Data Systems',     4, 4,  58.00, 50),
(11, 'SKU-FT-501', 'Adjustable Dumbbell Pair',   5, 5, 160.00, 20),
(12, 'SKU-FT-502', 'Pro Grip Yoga Mat',          5, 5,  38.00, 65),
(13, 'SKU-IH-901', 'Store Brand Desk Mat',       2, NULL, 24.00, 100), -- In-house product (no supplier)
(14, 'SKU-EL-104', 'Mechanical Keyboard TKL',    1, 1, 115.00, 34);

INSERT INTO customers (customer_id, full_name, email, city, tier, signup_date) VALUES
(1,  'Asmitha B',       'asmitha.b@shop.in',   'Coimbatore', 'GOLD',     '2025-11-10'),
(2,  'Rahul Hariharan', 'rahul.h@shop.in',     'Chennai',    'PLATINUM', '2025-10-02'),
(3,  'Kavya M',         'kavya.m@shop.in',     'Bengaluru',  'GOLD',     '2026-01-15'),
(4,  'Vikram R',        'vikram.r@shop.in',    'Hyderabad',  'SILVER',   '2026-02-20'),
(5,  'Priya S',         'priya.s@shop.in',     'Chennai',    'SILVER',   '2026-03-08'),
(6,  'Arjun Deshmukh',  'arjun.d@shop.in',     'Pune',       'STANDARD', '2026-05-11'),
(7,  'Sneha Iyer',      'sneha.i@shop.in',     'Kochi',      'GOLD',     '2026-06-19'),
(8,  'Karthikeyan R',   'karthik.r@shop.in',   'Madurai',    'STANDARD', '2026-08-04'),
(9,  'Meera Nair',      'meera.n@shop.in',     'Trivandrum', 'STANDARD', '2026-11-25'), -- 0 orders
(10, 'Tarun Bose',      'tarun.b@shop.in',     'Kolkata',    'SILVER',   '2026-12-01'); -- 0 orders

INSERT INTO employees (emp_id, emp_code, full_name, job_title, manager_id) VALUES
(1, 'EMP-101', 'Ananya Krishnan',  'VP of Commerce',         NULL),
(2, 'EMP-102', 'Rohan Kulkarni',   'Head of Fulfillment',    1),
(3, 'EMP-103', 'Deepa Narayanan',  'Regional Sales Manager', 1),
(4, 'EMP-104', 'Aarav Nair',       'Senior Order Specialist',2),
(5, 'EMP-105', 'Divya Menon',      'Order Specialist',       2),
(6, 'EMP-106', 'Nikhil Verma',     'Account Executive',      3),
(7, 'EMP-107', 'Akshaya Sundaram', 'Support & Order Rep',    3);

INSERT INTO orders (order_id, customer_id, handled_by_emp_id, order_date, status, discount_amount) VALUES
(101, 1, 4, '2026-10-05', 'DELIVERED', 50.00),
(102, 1, 4, '2026-11-12', 'DELIVERED', NULL),
(103, 2, 6, '2026-10-14', 'DELIVERED', 75.00),
(104, 2, 6, '2026-11-02', 'DELIVERED', 25.00),
(105, 2, 7, '2026-11-28', 'SHIPPED',   NULL),
(106, 3, 5, '2026-10-20', 'DELIVERED', 20.00),
(107, 3, 5, '2026-11-22', 'DELIVERED', NULL),
(108, 4, 4, '2026-11-04', 'DELIVERED', 15.00),
(109, 4, 7, '2026-11-29', 'CANCELLED', NULL), -- Cancelled: excluded from revenue reports
(110, 5, 6, '2026-11-08', 'DELIVERED', NULL),
(111, 6, 5, '2026-11-15', 'SHIPPED',   10.00),
(112, 7, 4, '2026-11-18', 'DELIVERED', 30.00),
(113, 7, 6, '2026-12-01', 'CONFIRMED', NULL),
(114, 8, 7, '2026-11-24', 'DELIVERED', NULL),
(115, 1, 5, '2026-12-03', 'DELIVERED', 15.00),
(116, 5, 4, '2026-12-05', 'CANCELLED', NULL); -- Cancelled

INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
-- Order 101 (Asmitha): ProBook + Hub = 950 + 98 = 1048
(101, 1, 1, 950.00),
(101, 3, 2,  49.00),
-- Order 102 (Asmitha): SQL book + Designing Data Systems = 42 + 58 = 100
(102, 9, 1,  42.00),
(102, 10, 1, 58.00),
-- Order 103 (Rahul): ErgoMesh Chair + Lamp = 340 + 55 = 395
(103, 4, 1, 340.00),
(103, 6, 1,  55.00),
-- Order 104 (Rahul): ProBook + Headphones = 950 + 220 = 1170
(104, 1, 1, 950.00),
(104, 2, 1, 220.00),
-- Order 105 (Rahul): Standing Desk + Keyboard = 185 + 115 = 300
(105, 5, 1, 185.00),
(105, 14, 1, 115.00),
-- Order 106 (Kavya): Dumbbell Pair + Yoga Mat = 160 + 76 = 236
(106, 11, 1, 160.00),
(106, 12, 2,  38.00),
-- Order 107 (Kavya): Headphones + Keyboard = 220 + 115 = 335
(107, 2, 1, 220.00),
(107, 14, 1, 115.00),
-- Order 108 (Vikram): Jacket + Sweater = 130 + 85 = 215
(108, 8, 1, 130.00),
(108, 7, 1,  85.00),
-- Order 109 (Vikram - CANCELLED): Chair = 340
(109, 4, 1, 340.00),
-- Order 110 (Priya): Sweater x2 = 170
(110, 7, 2,  85.00),
-- Order 111 (Arjun): SQL Book x2 = 84
(111, 9, 2,  42.00),
-- Order 112 (Sneha): ErgoMesh Chair + Desk Mat = 340 + 48 = 388
(112, 4, 1, 340.00),
(112, 13, 2, 24.00),
-- Order 113 (Sneha): Dumbbell Pair = 160
(113, 11, 1, 160.00),
-- Order 114 (Karthikeyan): Yoga Mat + Designing Data Systems = 38 + 58 = 96
(114, 12, 1, 38.00),
(114, 10, 1, 58.00),
-- Order 115 (Asmitha): Standing Desk = 185
(115, 5, 1, 185.00),
-- Order 116 (Priya - CANCELLED): Headphones = 220
(116, 2, 1, 220.00);

-- =============================================================================
-- 3. Ten Reporting Questions (Joins + Aggregations)
-- =============================================================================

-- Q1 [LEFT JOIN + IS NULL | Venn: Left-Only A \ B]
-- Find customers who have placed NO orders at all (expected: 2 rows — Meera Nair, Tarun Bose).
SELECT
    c.customer_id,
    c.full_name,
    c.email,
    c.city,
    c.tier,
    c.signup_date
FROM customers c
LEFT JOIN orders o
    ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id ASC;

-- Q2 [INNER JOIN + SUM + GROUP BY | Venn: Intersection A ∩ B]
-- Revenue and units sold per category across non-cancelled orders (ordered highest revenue first).
SELECT
    cat.category_id,
    cat.category_name,
    COUNT(DISTINCT o.order_id)               AS distinct_orders,
    SUM(oi.quantity)                         AS total_units_sold,
    ROUND(SUM(oi.quantity * oi.unit_price), 2) AS gross_revenue
FROM categories cat
INNER JOIN products p
    ON p.category_id = cat.category_id
INNER JOIN order_items oi
    ON oi.product_id = p.product_id
INNER JOIN orders o
    ON o.order_id = oi.order_id
WHERE o.status <> 'CANCELLED'
GROUP BY cat.category_id, cat.category_name
ORDER BY gross_revenue DESC;

-- Q3 [WHERE vs HAVING]
-- Categories whose average order revenue is > 250.00.
-- WHERE filters out CANCELLED orders BEFORE grouping;
-- HAVING filters grouped category averages AFTER aggregation.
-- Note: First aggregate per (category, order_id) so multi-item orders in the same category
--       are averaged per order rather than diluted per line item.
SELECT
    cat_orders.category_id,
    cat_orders.category_name,
    COUNT(*)                                AS category_order_count,
    ROUND(SUM(cat_orders.order_cat_rev), 2) AS total_category_revenue,
    ROUND(AVG(cat_orders.order_cat_rev), 2) AS avg_order_revenue
FROM (
    SELECT
        cat.category_id,
        cat.category_name,
        o.order_id,
        SUM(oi.quantity * oi.unit_price) AS order_cat_rev
    FROM categories cat
    INNER JOIN products p    ON p.category_id = cat.category_id
    INNER JOIN order_items oi ON oi.product_id = p.product_id
    INNER JOIN orders o      ON o.order_id = oi.order_id
    WHERE o.status <> 'CANCELLED'
    GROUP BY cat.category_id, cat.category_name, o.order_id
) AS cat_orders
GROUP BY cat_orders.category_id, cat_orders.category_name
HAVING AVG(cat_orders.order_cat_rev) > 250.00
ORDER BY avg_order_revenue DESC;

-- Q4 [SELF JOIN (LEFT JOIN)]
-- Employee–Manager hierarchy pairs (expected: all 7 employees; VP has NULL manager).
SELECT
    e.emp_code,
    e.full_name                         AS employee_name,
    e.job_title                         AS employee_role,
    COALESCE(m.emp_code, 'TOP-LEVEL')   AS manager_code,
    COALESCE(m.full_name, 'None (VP)')  AS manager_name,
    m.job_title                         AS manager_role
FROM employees e
LEFT JOIN employees m
    ON e.manager_id = m.emp_id
ORDER BY e.emp_id ASC;

-- Q5a [FULL OUTER JOIN emulated with UNION in MySQL | Venn: A ∪ B]
-- Complete product <-> supplier coverage: matched pairs + in-house product (NULL supplier)
-- + supplier with no products (NULL product).
SELECT
    p.product_id,
    p.sku,
    p.product_name,
    s.supplier_id,
    s.supplier_name,
    s.country
FROM products p
LEFT JOIN suppliers s
    ON p.supplier_id = s.supplier_id
UNION
SELECT
    p.product_id,
    p.sku,
    p.product_name,
    s.supplier_id,
    s.supplier_name,
    s.country
FROM products p
RIGHT JOIN suppliers s
    ON p.supplier_id = s.supplier_id
ORDER BY supplier_id ASC, product_id ASC;

-- Q5b [UNION]
-- Unified directory listing all products and suppliers in one combined result set (14 + 6 = 20 rows).
SELECT
    'PRODUCT'    AS entity_type,
    p.sku        AS code,
    p.product_name AS entity_name,
    CAST(p.unit_price AS CHAR(30)) AS detail_info
FROM products p
UNION ALL
SELECT
    'SUPPLIER'   AS entity_type,
    CONCAT('SUP-', s.supplier_id) AS code,
    s.supplier_name AS entity_name,
    s.country    AS detail_info
FROM suppliers s
ORDER BY entity_type ASC, code ASC;

-- Q6 [RIGHT JOIN | Venn: Right Table B preserved]
-- All suppliers and their supplied SKU count & inventory units (Apex Packaging Co. shows 0).
SELECT
    s.supplier_id,
    s.supplier_name,
    s.country,
    COUNT(p.product_id)             AS supplied_sku_count,
    COALESCE(SUM(p.stock_qty), 0)   AS total_stock_units
FROM products p
RIGHT JOIN suppliers s
    ON p.supplier_id = s.supplier_id
GROUP BY s.supplier_id, s.supplier_name, s.country
ORDER BY supplied_sku_count DESC, s.supplier_id ASC;

-- Q7 [COUNT(*) vs COUNT(col)]
-- Compare total orders (COUNT(*)) vs discounted orders (COUNT(o.discount_amount) ignores NULLs)
-- by customer tier, plus average discount when applied vs across all orders.
SELECT
    c.tier,
    COUNT(*)                                        AS total_orders,
    COUNT(o.discount_amount)                        AS discounted_orders,
    COUNT(*) - COUNT(o.discount_amount)             AS full_price_orders,
    ROUND(COALESCE(SUM(o.discount_amount), 0), 2)   AS total_discount_given,
    ROUND(AVG(o.discount_amount), 2)                AS avg_discount_when_used,
    ROUND(AVG(COALESCE(o.discount_amount, 0)), 2)   AS avg_discount_all_orders
FROM customers c
INNER JOIN orders o
    ON o.customer_id = c.customer_id
WHERE o.status <> 'CANCELLED'
GROUP BY c.tier
ORDER BY total_orders DESC;

-- Q8 [Multi-table INNER JOIN + GROUP BY + HAVING (No duplicate order counts)]
-- Repeat high-value customers with >= 2 non-cancelled orders and > 400.00 total spend.
SELECT
    c.customer_id,
    c.full_name,
    c.tier,
    COUNT(DISTINCT o.order_id)                 AS completed_orders,
    SUM(oi.quantity)                           AS total_items_bought,
    ROUND(SUM(oi.quantity * oi.unit_price), 2) AS total_spend
FROM customers c
INNER JOIN orders o
    ON o.customer_id = c.customer_id
INNER JOIN order_items oi
    ON oi.order_id = o.order_id
WHERE o.status <> 'CANCELLED'
GROUP BY c.customer_id, c.full_name, c.tier
HAVING COUNT(DISTINCT o.order_id) >= 2
   AND SUM(oi.quantity * oi.unit_price) > 400.00
ORDER BY total_spend DESC;

-- Q9 [LEFT JOIN + GROUP BY — Employee Order Handling Performance]
-- Shows all 7 employees (executives/managers show 0 direct orders) without duplicate order counts.
SELECT
    e.emp_code,
    e.full_name,
    e.job_title,
    COUNT(DISTINCT o.order_id)                            AS orders_handled,
    COALESCE(SUM(oi.quantity), 0)                         AS units_fulfilled,
    ROUND(COALESCE(SUM(oi.quantity * oi.unit_price), 0), 2) AS revenue_handled
FROM employees e
LEFT JOIN orders o
    ON o.handled_by_emp_id = e.emp_id
   AND o.status <> 'CANCELLED'
LEFT JOIN order_items oi
    ON oi.order_id = o.order_id
GROUP BY e.emp_id, e.emp_code, e.full_name, e.job_title
ORDER BY revenue_handled DESC, e.emp_id ASC;

-- Q10 [LEFT JOIN Coverage Verification — All 6 Categories with Zero Duplicate Inflation]
-- Pre-filters cancelled orders before joining products so cancelled order_items never
-- leak into revenue totals. Guarantees row count = 6 (Clearance Bundles = 0.00).
SELECT
    cat.category_id,
    cat.category_name,
    COUNT(DISTINCT p.product_id)                                     AS catalog_products,
    COUNT(DISTINCT active_oi.order_id)                               AS distinct_active_orders,
    COALESCE(SUM(active_oi.quantity), 0)                             AS total_units_sold,
    ROUND(COALESCE(SUM(active_oi.quantity * active_oi.unit_price), 0), 2) AS total_revenue
FROM categories cat
LEFT JOIN products p
    ON p.category_id = cat.category_id
LEFT JOIN (
    SELECT oi.product_id, oi.order_id, oi.quantity, oi.unit_price
    FROM order_items oi
    INNER JOIN orders o
        ON o.order_id = oi.order_id
    WHERE o.status <> 'CANCELLED'
) AS active_oi
    ON active_oi.product_id = p.product_id
GROUP BY cat.category_id, cat.category_name
ORDER BY cat.category_id ASC;
