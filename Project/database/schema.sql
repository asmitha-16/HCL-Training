-- =============================================================================
-- Campus Lost & Found Portal (JFS-40) — MySQL 8.0 3NF Schema (Day 19)
-- Covers all 10 Core DB Entities + user_role M:N junction table
-- Runs cleanly from scratch.
-- =============================================================================

DROP DATABASE IF EXISTS campus_lost_found;
CREATE DATABASE campus_lost_found
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE campus_lost_found;

-- 1. Role Master
CREATE TABLE role (
    role_id INT AUTO_INCREMENT PRIMARY KEY,
    role_code VARCHAR(30) NOT NULL UNIQUE,
    role_name VARCHAR(60) NOT NULL,
    description VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

-- 2. Application Users
CREATE TABLE app_user (
    user_id VARCHAR(20) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(25) NULL,
    department VARCHAR(80) NOT NULL,
    password_hash VARCHAR(120) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 3. User-Role Junction (M:N)
CREATE TABLE user_role (
    user_id VARCHAR(20) NOT NULL,
    role_id INT NOT NULL,
    assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES app_user(user_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES role(role_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 4. Item Categories
CREATE TABLE category (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_code VARCHAR(40) NOT NULL UNIQUE,
    display_name VARCHAR(80) NOT NULL,
    default_expiry_days INT NOT NULL DEFAULT 60 CHECK (default_expiry_days > 0)
) ENGINE=InnoDB;

-- 5. Campus Locations & Custody Desks
CREATE TABLE location (
    location_id INT AUTO_INCREMENT PRIMARY KEY,
    location_code VARCHAR(30) NOT NULL UNIQUE,
    building_name VARCHAR(100) NOT NULL,
    floor_or_zone VARCHAR(80) NOT NULL,
    custody_desk_ref VARCHAR(60) NOT NULL
) ENGINE=InnoDB;

-- 6. Lost Item Reports (FR1)
CREATE TABLE lost_report (
    lost_id VARCHAR(20) PRIMARY KEY,
    reporter_user_id VARCHAR(20) NOT NULL,
    category_id INT NOT NULL,
    location_id INT NOT NULL,
    title VARCHAR(140) NOT NULL,
    description TEXT NOT NULL,
    lost_date DATE NOT NULL,
    brand VARCHAR(60) NULL,
    color VARCHAR(40) NULL,
    distinctive_features VARCHAR(255) NULL,
    estimated_value DECIMAL(10, 2) NOT NULL DEFAULT 0.00 CHECK (estimated_value >= 0),
    status VARCHAR(30) NOT NULL DEFAULT 'REPORTED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lost_user FOREIGN KEY (reporter_user_id) REFERENCES app_user(user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_lost_cat FOREIGN KEY (category_id) REFERENCES category(category_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_lost_loc FOREIGN KEY (location_id) REFERENCES location(location_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 7. Found Item Inventory (FR2 & FR7)
CREATE TABLE found_item (
    found_id VARCHAR(20) PRIMARY KEY,
    finder_user_id VARCHAR(20) NOT NULL,
    category_id INT NOT NULL,
    location_id INT NOT NULL,
    title VARCHAR(140) NOT NULL,
    description TEXT NOT NULL,
    found_date DATE NOT NULL,
    custody_locker_id VARCHAR(30) NOT NULL,
    secret_verification_hint VARCHAR(255) NOT NULL,
    masked_photo_url VARCHAR(255) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'IN_CUSTODY',
    expiry_date DATE NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_found_user FOREIGN KEY (finder_user_id) REFERENCES app_user(user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_found_cat FOREIGN KEY (category_id) REFERENCES category(category_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_found_loc FOREIGN KEY (location_id) REFERENCES location(location_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 8. Match Suggestions (FR3 — M:N bridge between lost_report and found_item)
CREATE TABLE match_suggestion (
    suggestion_id VARCHAR(20) PRIMARY KEY,
    lost_id VARCHAR(20) NOT NULL,
    found_id VARCHAR(20) NOT NULL,
    match_score DECIMAL(4, 2) NOT NULL CHECK (match_score >= 0.00 AND match_score <= 1.00),
    confidence_level VARCHAR(20) NOT NULL,
    rationale VARCHAR(255) NOT NULL,
    is_dismissed BOOLEAN NOT NULL DEFAULT FALSE,
    suggested_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_match_pair UNIQUE (lost_id, found_id),
    CONSTRAINT fk_match_lost FOREIGN KEY (lost_id) REFERENCES lost_report(lost_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_match_found FOREIGN KEY (found_id) REFERENCES found_item(found_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- 9. Ownership Claims (FR4 & FR6)
CREATE TABLE claim (
    claim_id VARCHAR(20) PRIMARY KEY,
    found_id VARCHAR(20) NOT NULL,
    lost_id VARCHAR(20) NULL,
    claimant_user_id VARCHAR(20) NOT NULL,
    reviewed_by_officer_id VARCHAR(20) NULL,
    quiz_answer_secret TEXT NOT NULL,
    proof_description TEXT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_VERIFICATION',
    review_remarks VARCHAR(255) NULL,
    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME NULL,
    CONSTRAINT fk_claim_found FOREIGN KEY (found_id) REFERENCES found_item(found_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_claim_lost FOREIGN KEY (lost_id) REFERENCES lost_report(lost_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_claim_claimant FOREIGN KEY (claimant_user_id) REFERENCES app_user(user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_claim_officer FOREIGN KEY (reviewed_by_officer_id) REFERENCES app_user(user_id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- 10. Custody Handover Records (FR5 & FR6 1:1 enforcement via UNIQUE constraints)
CREATE TABLE handover (
    handover_id VARCHAR(20) PRIMARY KEY,
    claim_id VARCHAR(20) NOT NULL UNIQUE,
    found_id VARCHAR(20) NOT NULL UNIQUE,
    officer_user_id VARCHAR(20) NOT NULL,
    recipient_name VARCHAR(100) NOT NULL,
    recipient_gov_id_no VARCHAR(50) NOT NULL,
    signature_hash VARCHAR(128) NOT NULL,
    locker_released VARCHAR(30) NOT NULL,
    verification_notes TEXT NULL,
    handover_timestamp DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_handover_claim FOREIGN KEY (claim_id) REFERENCES claim(claim_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_handover_found FOREIGN KEY (found_id) REFERENCES found_item(found_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_handover_officer FOREIGN KEY (officer_user_id) REFERENCES app_user(user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 11. User Notifications
CREATE TABLE notification (
    notification_id VARCHAR(20) PRIMARY KEY,
    recipient_user_id VARCHAR(20) NOT NULL,
    title VARCHAR(140) NOT NULL,
    message TEXT NOT NULL,
    notif_type VARCHAR(40) NOT NULL,
    reference_id VARCHAR(30) NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (recipient_user_id) REFERENCES app_user(user_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;
