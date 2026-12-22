INSERT INTO category (category_code, display_name, default_expiry_days) VALUES
('ELECTRONICS', 'Electronics & Gadgets', 60),
('ID_CARDS_WALLETS', 'ID Cards & Wallets', 60),
('KEYS', 'Keys & Lanyards', 60),
('BAGS', 'Bags & Water Bottles', 60);

INSERT INTO location (location_code, building_name, floor_or_zone, custody_desk_ref) VALUES
('LOC-LIB-01', 'Main Library', '2nd Floor Carrels', 'Security Desk North'),
('LOC-SCI-03', 'Science Hall', 'Auditorium B', 'Security Desk Central'),
('LOC-GYM-01', 'Sports Complex', 'Main Locker Corridor', 'Security Desk South');

INSERT INTO lost_report (lost_id, reporter_user_id, category_id, location_id, title, description, lost_date, brand, color, estimated_value, status) VALUES
('LOST-101', 'USR-STU-01', 1, 1, 'MacBook Air 13 Space Gray', 'Left near window carrel #14 with GitHub sticker', '2026-12-13', 'Apple', 'Space Gray', 999.00, 'REPORTED'),
('LOST-102', 'USR-STF-01', 3, 3, 'Honda Car Keys with Blue Lanyard', 'Keychain with two brass house keys', '2026-12-14', 'Honda', 'Silver', 120.00, 'REPORTED');

INSERT INTO found_item (found_id, finder_user_id, category_id, location_id, title, description, found_date, custody_locker_id, secret_verification_hint, masked_photo_url, status, expiry_date) VALUES
('FND-201', 'USR-SEC-01', 1, 1, 'Apple MacBook Air 13', 'Found on 2nd floor reading carrel #14', '2026-12-14', 'LOCKER-E10', 'GitHub Octocat sticker on lid', 'https://campus.local/photos/masked/fnd-201.png', 'IN_CUSTODY', '2027-02-12'),
('FND-202', 'USR-SEC-01', 2, 2, 'Brown Leather Wallet with Student ID', 'Found near Science Hall Auditorium B', '2026-10-01', 'LOCKER-W04', 'Student ID ending 4421', 'https://campus.local/photos/masked/fnd-202.png', 'IN_CUSTODY', '2026-11-30');
