CREATE TABLE category (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_code VARCHAR(40) NOT NULL UNIQUE,
    display_name VARCHAR(80) NOT NULL,
    default_expiry_days INT NOT NULL DEFAULT 60
);

CREATE TABLE location (
    location_id INT AUTO_INCREMENT PRIMARY KEY,
    location_code VARCHAR(30) NOT NULL UNIQUE,
    building_name VARCHAR(100) NOT NULL,
    floor_or_zone VARCHAR(80) NOT NULL,
    custody_desk_ref VARCHAR(60) NOT NULL
);

CREATE TABLE lost_report (
    lost_id VARCHAR(20) PRIMARY KEY,
    reporter_user_id VARCHAR(20) NOT NULL,
    category_id INT NOT NULL,
    location_id INT NOT NULL,
    title VARCHAR(140) NOT NULL,
    description TEXT NOT NULL,
    lost_date DATE NOT NULL,
    estimated_value DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(30) NOT NULL DEFAULT 'REPORTED',
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lost_cat FOREIGN KEY (category_id) REFERENCES category(category_id),
    CONSTRAINT fk_lost_loc FOREIGN KEY (location_id) REFERENCES location(location_id)
);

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
    original_photo_url VARCHAR(255),
    masked_photo_url VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'IN_CUSTODY',
    expiry_date DATE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_found_cat FOREIGN KEY (category_id) REFERENCES category(category_id),
    CONSTRAINT fk_found_loc FOREIGN KEY (location_id) REFERENCES location(location_id)
);
