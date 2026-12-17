-- =============================================================================
-- Campus Lost & Found Portal (JFS-40) — Seed Data (Day 19)
-- >= 20 rows per main transactional/entity table:
--   app_user (25), user_role (27), lost_report (25), found_item (33),
--   match_suggestion (22), claim (27), handover (20), notification (25)
-- =============================================================================

USE campus_lost_found;

-- 1. Roles (4)
INSERT INTO role (role_id, role_code, role_name, description) VALUES
(1, 'ADMIN',         'Campus Administrator',   'Manages taxonomies, recovery KPIs, and 60-day donation batches'),
(2, 'SECURITY_DESK', 'Security Desk Officer',  'Manages physical custody lockers, claim verification, and handovers'),
(3, 'STUDENT',       'Student Member',         'Reports lost/found items and submits ownership claims'),
(4, 'STAFF',         'Faculty & Staff Member', 'Reports lost/found items across academic blocks');

-- 2. Categories (7)
INSERT INTO category (category_id, category_code, display_name, default_expiry_days) VALUES
(1, 'ELECTRONICS',          'Electronics & Gadgets',      60),
(2, 'BOOKS_STATIONERY',     'Books & Stationery',         60),
(3, 'CLOTHING_ACCESSORIES', 'Clothing & Accessories',     60),
(4, 'ID_CARDS_WALLETS',     'ID Cards & Wallets',         60),
(5, 'KEYS',                 'Keys & Keychains',           60),
(6, 'SPORTS_EQUIPMENT',     'Sports & Fitness Gear',      60),
(7, 'OTHER',                'Umbrellas & Miscellaneous',  60);

-- 3. Campus Locations (10)
INSERT INTO location (location_id, location_code, building_name, floor_or_zone, custody_desk_ref) VALUES
(1,  'LOC-LIB-01', 'Main Library',          '1st Floor Reading Room',   'DESK-LIB-A'),
(2,  'LOC-SCI-02', 'Science Block',         'Lab 302 Corridor',         'DESK-SCI-B'),
(3,  'LOC-ENG-01', 'Engineering Quad',      'Open Lawn & Benches',      'DESK-MAIN-GATE'),
(4,  'LOC-CAF-01', 'Student Cafeteria',     'Food Court Seating',       'DESK-MAIN-GATE'),
(5,  'LOC-SPT-01', 'Indoor Sports Complex', 'Badminton Court 2',        'DESK-SPORTS-C'),
(6,  'LOC-HST-A1', 'Hostel Block A',        'Ground Floor Lobby',       'DESK-HOSTEL-A'),
(7,  'LOC-ADM-01', 'Admin Building',        'Ground Floor Atrium',      'DESK-MAIN-GATE'),
(8,  'LOC-AUD-01', 'Main Auditorium',       'Balcony Entrance',         'DESK-MAIN-GATE'),
(9,  'LOC-LAB-CS', 'CS Research Center',    'AI Computing Lab 4',       'DESK-SCI-B'),
(10, 'LOC-PRK-01', 'West Two-Wheeler Park', 'Gate 2 Shelter',           'DESK-MAIN-GATE');

-- 4. Application Users (25 rows)
INSERT INTO app_user (user_id, username, full_name, email, phone, department, password_hash, is_active) VALUES
('USR-001', 'asmitha_student',  'Asmitha B',           'asmitha@campus.edu',        '9876500001', 'Computer Science',       '$2a$10$hash001', TRUE),
('USR-002', 'rahul_student',    'Rahul Hariharan P',   'rahul@campus.edu',          '9876500002', 'Computer Science',       '$2a$10$hash002', TRUE),
('USR-003', 'kavya_student',    'Kavya M',             'kavya@campus.edu',          '9876500003', 'Data Science',           '$2a$10$hash003', TRUE),
('USR-004', 'officer_murthy',   'Officer K. Murthy',   'murthy.sec@campus.edu',     '9876500004', 'Campus Security',        '$2a$10$hash004', TRUE),
('USR-005', 'admin_sharma',     'Dean R. Sharma',      'sharma.admin@campus.edu',   '9876500005', 'Administration',         '$2a$10$hash005', TRUE),
('USR-006', 'arun_staff',       'Dr. Arun Kumar',      'arun.kumar@campus.edu',     '9876500006', 'Physics',                '$2a$10$hash006', TRUE),
('USR-007', 'priya_student',    'Priya S',             'priya@campus.edu',          '9876500007', 'Electronics & Comm',     '$2a$10$hash007', TRUE),
('USR-008', 'vikram_student',   'Vikram R',            'vikram@campus.edu',         '9876500008', 'Mechanical Engg',        '$2a$10$hash008', TRUE),
('USR-009', 'sneha_student',    'Sneha K',             'sneha@campus.edu',          '9876500009', 'Information Tech',       '$2a$10$hash009', TRUE),
('USR-010', 'warden_shanti',    'Warden Shanti Devi',  'shanti.warden@campus.edu',  '9876500010', 'Hostel Security',        '$2a$10$hash010', TRUE),
('USR-011', 'charumathi_stu',   'Charumathi S',        'charumathi@campus.edu',     '9876500011', 'AI & Data Science',      '$2a$10$hash011', TRUE),
('USR-012', 'karthik_stu',      'Karthikeyan R',       'karthikeyan@campus.edu',    '9876500012', 'AI & Data Science',      '$2a$10$hash012', TRUE),
('USR-013', 'sabarish_stu',     'Sabarish V',          'sabarish@campus.edu',       '9876500013', 'AI & Data Science',      '$2a$10$hash013', TRUE),
('USR-014', 'santhiya_stu',     'Santhiya S',          'santhiya@campus.edu',       '9876500014', 'AI & Data Science',      '$2a$10$hash014', TRUE),
('USR-015', 'kabilan_stu',      'Kabilan D',           'kabilan@campus.edu',        '9876500015', 'Computer Design',        '$2a$10$hash015', TRUE),
('USR-016', 'naveen_stu',       'Naveen KS',           'naveen@campus.edu',         '9876500016', 'Computer Design',        '$2a$10$hash016', TRUE),
('USR-017', 'pranesh_stu',      'Praneshraj S',        'pranesh@campus.edu',        '9876500017', 'Computer Design',        '$2a$10$hash017', TRUE),
('USR-018', 'rithika_stu',      'Rithika Sri K',       'rithika@campus.edu',        '9876500018', 'Computer Design',        '$2a$10$hash018', TRUE),
('USR-019', 'baavana_stu',      'Baavana M',           'baavana@campus.edu',        '9876500019', 'Computer Science',       '$2a$10$hash019', TRUE),
('USR-020', 'deepa_staff',      'Prof. Deepa N',       'deepa.staff@campus.edu',    '9876500020', 'Mathematics',            '$2a$10$hash020', TRUE),
('USR-021', 'coach_kumar',      'Coach S. Kumar',      'kumar.sports@campus.edu',   '9876500021', 'Physical Education',     '$2a$10$hash021', TRUE),
('USR-022', 'officer_raju',     'Officer Raju M',      'raju.sec@campus.edu',       '9876500022', 'Campus Security',        '$2a$10$hash022', TRUE),
('USR-023', 'divya_faculty',    'Dr. P. Dhivya',       'dhivya@campus.edu',         '9876500023', 'AI & Data Science',      '$2a$10$hash023', TRUE),
('USR-024', 'madhu_stu',        'Madhumitha S',        'madhumitha@campus.edu',     '9876500024', 'Electronics & Comm',     '$2a$10$hash024', TRUE),
('USR-025', 'alumni_guest',     'Anand V (Inactive)',  'anand.old@campus.edu',      NULL,         'Mechanical Engg',        '$2a$10$hash025', FALSE);

-- 5. User-Role Junction (27 rows)
INSERT INTO user_role (user_id, role_id) VALUES
('USR-001', 3), ('USR-002', 3), ('USR-003', 3), ('USR-004', 2), ('USR-005', 1),
('USR-005', 4), ('USR-006', 4), ('USR-007', 3), ('USR-008', 3), ('USR-009', 3),
('USR-010', 2), ('USR-010', 4), ('USR-011', 3), ('USR-012', 3), ('USR-013', 3),
('USR-014', 3), ('USR-015', 3), ('USR-016', 3), ('USR-017', 3), ('USR-018', 3),
('USR-019', 3), ('USR-020', 4), ('USR-021', 4), ('USR-022', 2), ('USR-023', 4),
('USR-024', 3), ('USR-025', 3);

-- 6. Lost Reports (25 rows)
INSERT INTO lost_report (lost_id, reporter_user_id, category_id, location_id, title, description, lost_date, brand, color, distinctive_features, estimated_value, status) VALUES
('LOST-1001', 'USR-001', 1, 1,  'MacBook Air M2 13-inch',            'Left on quiet reading desk',        '2026-11-28', 'Apple',      'Space Gray',  'Docker whale sticker on lid',           1199.00, 'MATCHED'),
('LOST-1002', 'USR-002', 1, 3,  'Sony WH-1000XM4 Headphones',        'Dropped near quad lawn bench',      '2026-11-29', 'Sony',       'Black',       'Red headband cushion mod',               348.00, 'MATCHED'),
('LOST-1003', 'USR-007', 2, 4,  'Algorithms 4th Edition Textbook',   'Forgotten at cafeteria table 4',    '2026-11-30', 'Pearson',    'Blue/White',  'Green highlights on chapter 3',           75.00, 'HANDED_OVER'),
('LOST-1004', 'USR-003', 4, 2,  'Brown Leather Fossil Wallet',       'Contains student ID ending 108',    '2026-12-01', 'Fossil',     'Brown',       'Student ID + campus bus pass inside',     45.00, 'MATCHED'),
('LOST-1005', 'USR-006', 3, 5,  'Titan Silver Analog Wristwatch',    'Removed before badminton match',    '2026-12-01', 'Titan',      'Silver',      'Clasp engraved B.A. 2024',               120.00, 'HANDED_OVER'),
('LOST-1006', 'USR-008', 5, 6,  'Honda Bike Keys with Carabiner',    'Fell near hostel elevator lobby',   '2026-12-02', 'Honda',      'Silver/Red',  'Red carabiner + guitar charm',            25.00, 'MATCHED'),
('LOST-1007', 'USR-009', 6, 5,  'Yonex Astrox 88D Badminton Racket', 'Left on court 2 bench',             '2026-12-02', 'Yonex',      'Ruby Red',    'Yellow grip tape, BG65 strings',        180.00, 'REPORTED'),
('LOST-1008', 'USR-011', 1, 9,  'Logitech MX Master 3S Mouse',       'Left beside AI lab workstation 12', '2026-11-25', 'Logitech',   'Graphite',    'Tiny scratch on thumb rest',              99.00, 'HANDED_OVER'),
('LOST-1009', 'USR-012', 4, 1,  'University Smart ID Lanyard',       'Dropped near scanner gate',         '2026-11-26', 'CampusID',   'Navy Blue',   'Roll no 7376232AD176 on card',            15.00, 'HANDED_OVER'),
('LOST-1010', 'USR-013', 2, 2,  'Casio FX-991EX Calculator',         'Left after electronics viva',       '2026-11-24', 'Casio',      'Black',       'Initials S.V. etched on slide cover',     32.00, 'HANDED_OVER'),
('LOST-1011', 'USR-014', 3, 8,  'Navy Blue Denim Jacket',            'Left on auditorium seat C-14',      '2026-11-22', 'Levis',      'Navy Blue',   'Enamel pin on left collar',               85.00, 'HANDED_OVER'),
('LOST-1012', 'USR-015', 1, 1,  'SanDisk 1TB Portable SSD',          'Unplugged from library terminal 8', '2026-11-21', 'SanDisk',    'Black/Orange','Orange rubber loop + label KD-2026',     110.00, 'HANDED_OVER'),
('LOST-1013', 'USR-016', 5, 10, 'Hostel Room + Locker Keyring',      'Dropped at Gate 2 bike stand',      '2026-11-20', 'Godrej',     'Brass',       'Blue silicone tag labeled B-214',         18.00, 'HANDED_OVER'),
('LOST-1014', 'USR-017', 7, 7,  'Hydro Flask 1L Insulated Bottle',   'Left near admin reception',         '2026-11-19', 'HydroFlask', 'Teal',        'NASA sticker near base',                  42.00, 'HANDED_OVER'),
('LOST-1015', 'USR-018', 1, 9,  'Apple Pencil 2nd Generation',       'Rolled off lab table',              '2026-11-18', 'Apple',      'White',       'Engraved RITHIKA K',                     129.00, 'HANDED_OVER'),
('LOST-1016', 'USR-019', 2, 1,  'Spiral Lab Record & Pen Case',      'Left on 1st floor study pod',       '2026-11-17', 'Classmate',  'Yellow',      'Contains fountain pen + sticky notes',    20.00, 'HANDED_OVER'),
('LOST-1017', 'USR-024', 3, 4,  'Ray-Ban Wayfarer Sunglasses',       'Left in black pouch at food court', '2026-11-16', 'Ray-Ban',    'Black',       'Microfiber cloth with initials MS',      165.00, 'HANDED_OVER'),
('LOST-1018', 'USR-001', 1, 9,  'Anker 65W GaN USB-C Charger',       'Still plugged into AI lab wall',    '2026-11-15', 'Anker',      'Black',       'Braided white 2m cable attached',         55.00, 'HANDED_OVER'),
('LOST-1019', 'USR-002', 6, 5,  'Nivia Basketball & Mesh Bag',       'Left outside court locker room',    '2026-11-14', 'Nivia',      'Orange',      'Name RH written near valve',              35.00, 'HANDED_OVER'),
('LOST-1020', 'USR-007', 4, 8,  'Blue Passport Holder & Metro Card', 'Dropped during seminar break',      '2026-11-13', 'Wildcraft',  'Blue',        'Chennai Metro smart card inside',         30.00, 'HANDED_OVER'),
('LOST-1021', 'USR-011', 1, 4,  'Samsung Galaxy Buds2 Pro',          'Left on cafeteria counter',         '2026-12-03', 'Samsung',    'Purple',      'Clear protective shell with star',       170.00, 'MATCHED'),
('LOST-1022', 'USR-012', 7, 7,  'Black Compact Folding Umbrella',    'Left in umbrella stand at atrium',  '2026-12-04', 'Decathlon',  'Black',       'Reflective silver trim',                  22.00, 'REPORTED'),
('LOST-1023', 'USR-013', 2, 1,  'Clean Code by Robert Martin',       'Borrowed desk reference left out',  '2026-12-04', 'Prentice',   'White/Blue',  'Bookmark from PyCon India',               48.00, 'REPORTED'),
('LOST-1024', 'USR-020', 1, 2,  'Dell 90W Laptop Power Adapter',     'Left in lecture hall 302',          '2026-12-05', 'Dell',       'Black',       'Yellow tape tag on DC brick',             60.00, 'REPORTED'),
('LOST-1025', 'USR-023', 4, 7,  'Faculty Access Badge & Keyfob',     'Dropped near ground atrium lift',   '2026-12-05', 'HID',        'White',       'Green faculty lanyard',                   20.00, 'MATCHED');

-- 7. Found Items (33 rows: 20 HANDED_OVER, 3 CLAIM_APPROVED, 4 CLAIM_PENDING, 3 IN_CUSTODY, 3 EXPIRED_FOR_DONATION)
INSERT INTO found_item (found_id, finder_user_id, category_id, location_id, title, description, found_date, custody_locker_id, secret_verification_hint, masked_photo_url, status, expiry_date) VALUES
('FOUND-2001', 'USR-004', 1, 1,  'Apple MacBook Air 13-inch',            'Found on library quiet desk',       '2026-11-28', 'LOCKER-SEC-A01', 'Docker whale sticker on lid',        '/photos/masked/2001.png', 'HANDED_OVER',          '2027-01-27'),
('FOUND-2002', 'USR-022', 1, 3,  'Black Wireless Over-Ear Headphones',   'Found on quad bench',               '2026-11-29', 'LOCKER-SEC-A02', 'Sony XM4 with red headband pad',     '/photos/masked/2002.png', 'HANDED_OVER',          '2027-01-28'),
('FOUND-2003', 'USR-020', 2, 4,  'Algorithms 4th Edition Book',          'Found at cafeteria table 4',        '2026-11-30', 'LOCKER-SEC-B01', 'Green highlights in chapter 3',      '/photos/masked/2003.png', 'HANDED_OVER',          '2027-01-29'),
('FOUND-2004', 'USR-004', 4, 2,  'Brown Bi-fold Leather Wallet',         'Found in science block corridor',   '2026-12-01', 'LOCKER-SEC-B02', 'College ID ending 108 inside',       '/photos/masked/2004.png', 'HANDED_OVER',          '2027-01-30'),
('FOUND-2005', 'USR-021', 3, 5,  'Silver Analog Watch with Metal Strap', 'Found near badminton court 2',      '2026-12-01', 'LOCKER-SEC-C01', 'Clasp engraved B.A. 2024',           '/photos/masked/2005.png', 'HANDED_OVER',          '2027-01-30'),
('FOUND-2006', 'USR-010', 5, 6,  'Motorcycle Keys with Red Carabiner',   'Found in hostel block A lobby',     '2026-12-02', 'LOCKER-SEC-C02', 'Red clip with guitar charm',         '/photos/masked/2006.png', 'HANDED_OVER',          '2027-01-31'),
('FOUND-2007', 'USR-004', 1, 9,  'Logitech Wireless Ergonomic Mouse',    'Found at AI lab desk 12',           '2026-11-25', 'LOCKER-SEC-A03', 'MX Master 3S with thumb scratch',    '/photos/masked/2007.png', 'HANDED_OVER',          '2027-01-24'),
('FOUND-2008', 'USR-004', 4, 1,  'Navy Lanyard Campus ID Card',          'Found near library entry gate',     '2026-11-26', 'LOCKER-SEC-B03', 'Roll number 7376232AD176',           '/photos/masked/2008.png', 'HANDED_OVER',          '2027-01-25'),
('FOUND-2009', 'USR-020', 2, 2,  'Casio Scientific Calculator',          'Found in lab 302 drawer',           '2026-11-24', 'LOCKER-SEC-B04', 'Etched initials S.V. on cover',      '/photos/masked/2009.png', 'HANDED_OVER',          '2027-01-23'),
('FOUND-2010', 'USR-022', 3, 8,  'Navy Blue Denim Jacket',               'Found in auditorium row C',         '2026-11-22', 'LOCKER-SEC-C03', 'Levis jacket with collar pin',       '/photos/masked/2010.png', 'HANDED_OVER',          '2027-01-21'),
('FOUND-2011', 'USR-004', 1, 1,  'SanDisk Extreme Portable SSD',         'Found on library terminal 8',       '2026-11-21', 'LOCKER-SEC-A04', 'Orange loop labeled KD-2026',        '/photos/masked/2011.png', 'HANDED_OVER',          '2027-01-20'),
('FOUND-2012', 'USR-022', 5, 10, 'Brass Keyring with Blue Tag',          'Found near Gate 2 bike rack',       '2026-11-20', 'LOCKER-SEC-C04', 'Blue silicone tag B-214',            '/photos/masked/2012.png', 'HANDED_OVER',          '2027-01-19'),
('FOUND-2013', 'USR-004', 7, 7,  'Teal Insulated Water Bottle',          'Found at admin ground floor',       '2026-11-19', 'LOCKER-SEC-D01', 'HydroFlask with NASA sticker',       '/photos/masked/2013.png', 'HANDED_OVER',          '2027-01-18'),
('FOUND-2014', 'USR-020', 1, 9,  'White Stylus Pen (Apple Pencil)',      'Found under AI lab workstation',    '2026-11-18', 'LOCKER-SEC-A05', 'Engraving reads RITHIKA K',          '/photos/masked/2014.png', 'HANDED_OVER',          '2027-01-17'),
('FOUND-2015', 'USR-004', 2, 1,  'Yellow Notebook & Fountain Pen Case',  'Found in 1st floor study pod',      '2026-11-17', 'LOCKER-SEC-B05', 'Classmate book with sticky notes',   '/photos/masked/2015.png', 'HANDED_OVER',          '2027-01-16'),
('FOUND-2016', 'USR-022', 3, 4,  'Black Sunglasses in Pouch',            'Found at cafeteria booth',          '2026-11-16', 'LOCKER-SEC-C05', 'Ray-Ban cloth with MS initials',     '/photos/masked/2016.png', 'HANDED_OVER',          '2027-01-15'),
('FOUND-2017', 'USR-020', 1, 9,  'Black USB-C Fast Charger',             'Found plugged into wall socket',    '2026-11-15', 'LOCKER-SEC-A06', 'Anker 65W with white braided cable', '/photos/masked/2017.png', 'HANDED_OVER',          '2027-01-14'),
('FOUND-2018', 'USR-021', 6, 5,  'Orange Basketball in Mesh Bag',        'Found outside court locker room',   '2026-11-14', 'LOCKER-SEC-D02', 'Initials RH near air valve',         '/photos/masked/2018.png', 'HANDED_OVER',          '2027-01-13'),
('FOUND-2019', 'USR-022', 4, 8,  'Blue Travel Card Pouch',               'Found in auditorium lobby',         '2026-11-13', 'LOCKER-SEC-B06', 'Wildcraft pouch with Metro card',    '/photos/masked/2019.png', 'HANDED_OVER',          '2027-01-12'),
('FOUND-2020', 'USR-004', 1, 4,  'Samsung Wireless Earbuds Case',        'Found on cafeteria pickup counter', '2026-12-03', 'LOCKER-SEC-A07', 'Purple Galaxy Buds2 Pro star shell', '/photos/masked/2020.png', 'HANDED_OVER',          '2027-02-01'),
('FOUND-2021', 'USR-004', 4, 7,  'Green Lanyard Faculty Access Card',    'Found near ground floor lift',      '2026-12-05', 'LOCKER-SEC-B07', 'HID badge for AI & DS faculty',      '/photos/masked/2021.png', 'CLAIM_APPROVED',       '2027-02-03'),
('FOUND-2022', 'USR-022', 1, 2,  'Dell Black Laptop Charger Brick',      'Found in lecture hall 302',         '2026-12-05', 'LOCKER-SEC-A08', 'Yellow tape tag on 90W brick',       '/photos/masked/2022.png', 'CLAIM_APPROVED',       '2027-02-03'),
('FOUND-2023', 'USR-004', 2, 1,  'Clean Code Hardcover Book',            'Found on library study table',      '2026-12-04', 'LOCKER-SEC-B08', 'PyCon India bookmark inside',        '/photos/masked/2023.png', 'CLAIM_APPROVED',       '2027-02-02'),
('FOUND-2024', 'USR-021', 6, 5,  'Red/Black Yonex Badminton Racket',     'Found at court 2 seating',          '2026-12-02', 'LOCKER-SEC-D03', 'Yellow overgrip + BG65 string',      '/photos/masked/2024.png', 'CLAIM_PENDING',        '2027-01-31'),
('FOUND-2025', 'USR-022', 7, 7,  'Black Compact Folding Umbrella',       'Found at admin atrium stand',       '2026-12-04', 'LOCKER-SEC-D04', 'Decathlon silver reflective trim',   '/photos/masked/2025.png', 'CLAIM_PENDING',        '2027-02-02'),
('FOUND-2026', 'USR-010', 3, 6,  'Gray Cotton Hoodie (Size M)',          'Found in hostel study room',        '2026-12-03', 'LOCKER-SEC-C06', 'Zipper pull replaced with cord',     '/photos/masked/2026.png', 'CLAIM_PENDING',        '2027-02-01'),
('FOUND-2027', 'USR-004', 5, 3,  'Silver Yamaha Scooter Key',            'Found on engineering quad path',    '2026-12-03', 'LOCKER-SEC-C07', 'Black leather fob stamped Y',        '/photos/masked/2027.png', 'CLAIM_PENDING',        '2027-02-01'),
('FOUND-2028', 'USR-022', 1, 1,  'TP-Link Nano Wi-Fi USB Adapter',       'Found at library workstation 3',    '2026-12-05', 'LOCKER-SEC-A09', 'Tiny blue LED cap intact',           '/photos/masked/2028.png', 'IN_CUSTODY',           '2027-02-03'),
('FOUND-2029', 'USR-010', 2, 6,  'Graphite Mechanical Pencil 0.5mm',     'Found at hostel common table',      '2026-12-06', 'LOCKER-SEC-B09', 'Pentel GraphGear 1000 silver',       '/photos/masked/2029.png', 'IN_CUSTODY',           '2027-02-04'),
('FOUND-2030', 'USR-021', 6, 5,  'Blue Gym Towel & Wristbands',          'Found near fitness room bench',     '2026-12-06', 'LOCKER-SEC-D05', 'Nivia logo stitched in white',       '/photos/masked/2030.png', 'IN_CUSTODY',           '2027-02-04'),
('FOUND-2031', 'USR-004', 7, 7,  'Blue Wooden-Handle Umbrella',          'Unclaimed 65+ days at atrium',      '2026-09-25', 'LOCKER-SEC-D06', 'Carved initials K.R. on handle',     '/photos/masked/2031.png', 'EXPIRED_FOR_DONATION', '2026-11-24'),
('FOUND-2032', 'USR-022', 3, 4,  'Black Woollen Scarf',                  'Unclaimed 70+ days at cafeteria',   '2026-09-18', 'LOCKER-SEC-C08', 'Tartan red stripe border',           '/photos/masked/2032.png', 'EXPIRED_FOR_DONATION', '2026-11-17'),
('FOUND-2033', 'USR-010', 2, 8,  'Hardbound Grid Sketchbook',            'Unclaimed 68+ days at auditorium',  '2026-09-20', 'LOCKER-SEC-B10', 'Watercolor cover sketch',            '/photos/masked/2033.png', 'EXPIRED_FOR_DONATION', '2026-11-19');

-- 8. Match Suggestions (22 rows)
INSERT INTO match_suggestion (suggestion_id, lost_id, found_id, match_score, confidence_level, rationale, is_dismissed) VALUES
('SUGG-4001', 'LOST-1001', 'FOUND-2001', 0.96, 'HIGH',     'Exact category ELECTRONICS + Main Library + same day + Apple MacBook match', FALSE),
('SUGG-4002', 'LOST-1002', 'FOUND-2002', 0.91, 'HIGH',     'Exact category ELECTRONICS + Engineering Quad + headband keyword match',     FALSE),
('SUGG-4003', 'LOST-1003', 'FOUND-2003', 0.94, 'HIGH',     'Exact category BOOKS_STATIONERY + Cafeteria + Algorithms 4th Ed match',     FALSE),
('SUGG-4004', 'LOST-1004', 'FOUND-2004', 0.93, 'HIGH',     'Exact category ID_CARDS_WALLETS + Science Block + Brown leather wallet',   FALSE),
('SUGG-4005', 'LOST-1005', 'FOUND-2005', 0.95, 'HIGH',     'Exact category CLOTHING_ACCESSORIES + Sports Complex + Silver analog watch',FALSE),
('SUGG-4006', 'LOST-1006', 'FOUND-2006', 0.92, 'HIGH',     'Exact category KEYS + Hostel Block A + Red carabiner keywords',            FALSE),
('SUGG-4007', 'LOST-1007', 'FOUND-2024', 0.95, 'HIGH',     'Exact category SPORTS_EQUIPMENT + Sports Complex + Yonex racket',          FALSE),
('SUGG-4008', 'LOST-1008', 'FOUND-2007', 0.90, 'HIGH',     'Exact category ELECTRONICS + CS Research Center + Logitech mouse',         FALSE),
('SUGG-4009', 'LOST-1009', 'FOUND-2008', 0.94, 'HIGH',     'Exact category ID_CARDS_WALLETS + Main Library + Navy lanyard ID',         FALSE),
('SUGG-4010', 'LOST-1010', 'FOUND-2009', 0.92, 'HIGH',     'Exact category BOOKS_STATIONERY + Science Block + Casio calculator',       FALSE),
('SUGG-4011', 'LOST-1011', 'FOUND-2010', 0.95, 'HIGH',     'Exact category CLOTHING_ACCESSORIES + Main Auditorium + Navy denim jacket',FALSE),
('SUGG-4012', 'LOST-1012', 'FOUND-2011', 0.93, 'HIGH',     'Exact category ELECTRONICS + Main Library + SanDisk SSD match',            FALSE),
('SUGG-4013', 'LOST-1013', 'FOUND-2012', 0.91, 'HIGH',     'Exact category KEYS + West Parking + Blue tag keyring',                    FALSE),
('SUGG-4014', 'LOST-1014', 'FOUND-2013', 0.90, 'HIGH',     'Exact category OTHER + Admin Building + Teal HydroFlask bottle',           FALSE),
('SUGG-4015', 'LOST-1015', 'FOUND-2014', 0.94, 'HIGH',     'Exact category ELECTRONICS + CS Research Center + Apple Pencil',           FALSE),
('SUGG-4016', 'LOST-1016', 'FOUND-2015', 0.89, 'HIGH',     'Exact category BOOKS_STATIONERY + Main Library + Yellow notebook',         FALSE),
('SUGG-4017', 'LOST-1017', 'FOUND-2016', 0.92, 'HIGH',     'Exact category CLOTHING_ACCESSORIES + Cafeteria + Black sunglasses',       FALSE),
('SUGG-4018', 'LOST-1018', 'FOUND-2017', 0.91, 'HIGH',     'Exact category ELECTRONICS + CS Research Center + Anker USB-C charger',    FALSE),
('SUGG-4019', 'LOST-1019', 'FOUND-2018', 0.93, 'HIGH',     'Exact category SPORTS_EQUIPMENT + Sports Complex + Nivia basketball',      FALSE),
('SUGG-4020', 'LOST-1020', 'FOUND-2019', 0.88, 'HIGH',     'Exact category ID_CARDS_WALLETS + Main Auditorium + Blue pouch',           FALSE),
('SUGG-4021', 'LOST-1021', 'FOUND-2020', 0.92, 'HIGH',     'Exact category ELECTRONICS + Cafeteria + Samsung earbuds',               FALSE),
('SUGG-4022', 'LOST-1025', 'FOUND-2021', 0.95, 'HIGH',     'Exact category ID_CARDS_WALLETS + Admin Building + Faculty green lanyard', FALSE);

-- 9. Ownership Claims (27 rows: 20 HANDED_OVER, 3 APPROVED, 4 PENDING_VERIFICATION)
INSERT INTO claim (claim_id, found_id, lost_id, claimant_user_id, reviewed_by_officer_id, quiz_answer_secret, proof_description, status, review_remarks, submitted_at, reviewed_at) VALUES
('CLM-3001', 'FOUND-2001', 'LOST-1001', 'USR-001', 'USR-004', 'Docker whale sticker on lid',        'Serial suffix M2-8841',         'HANDED_OVER', 'Verified sticker & serial',    '2026-11-28 14:00:00', '2026-11-28 15:30:00'),
('CLM-3002', 'FOUND-2002', 'LOST-1002', 'USR-002', 'USR-022', 'Red headband cushion padding',       'Sony Connect app paired phone', 'HANDED_OVER', 'Bluetooth pairing verified',   '2026-11-29 16:00:00', '2026-11-29 17:15:00'),
('CLM-3003', 'FOUND-2003', 'LOST-1003', 'USR-007', 'USR-004', 'Green highlights in chapter 3',      'Name on inside cover',          'HANDED_OVER', 'Verified textbook markings',   '2026-11-30 12:10:00', '2026-11-30 13:00:00'),
('CLM-3004', 'FOUND-2004', 'LOST-1004', 'USR-003', 'USR-004', 'College ID ending 108 inside',       'Bus pass photo match',          'HANDED_OVER', 'ID photo matched claimant',    '2026-12-01 11:20:00', '2026-12-01 12:05:00'),
('CLM-3005', 'FOUND-2005', 'LOST-1005', 'USR-006', 'USR-022', 'Engraved initials B.A. 2024',        'Purchase bill photo',           'HANDED_OVER', 'Engraving matched receipt',    '2026-12-01 17:00:00', '2026-12-01 18:10:00'),
('CLM-3006', 'FOUND-2006', 'LOST-1006', 'USR-008', 'USR-010', 'Red carabiner with guitar charm',    'Honda RC match',                'HANDED_OVER', 'Key tested on bike',           '2026-12-02 09:30:00', '2026-12-02 10:15:00'),
('CLM-3007', 'FOUND-2007', 'LOST-1008', 'USR-011', 'USR-004', 'Thumb rest scratch on MX Master 3S', 'Unifying receiver in laptop',   'HANDED_OVER', 'Receiver paired live',         '2026-11-25 15:10:00', '2026-11-25 16:00:00'),
('CLM-3008', 'FOUND-2008', 'LOST-1009', 'USR-012', 'USR-004', 'Roll number 7376232AD176',           'College ERP profile',           'HANDED_OVER', 'ID card matched student',      '2026-11-26 10:45:00', '2026-11-26 11:30:00'),
('CLM-3009', 'FOUND-2009', 'LOST-1010', 'USR-013', 'USR-004', 'Etched initials S.V. on slide cover','Lab exam hall ticket',          'HANDED_OVER', 'Verified etched initials',     '2026-11-24 14:20:00', '2026-11-24 15:00:00'),
('CLM-3010', 'FOUND-2010', 'LOST-1011', 'USR-014', 'USR-022', 'Levis jacket with enamel collar pin','Photo wearing jacket',          'HANDED_OVER', 'Visual proof accepted',        '2026-11-22 16:40:00', '2026-11-22 17:20:00'),
('CLM-3011', 'FOUND-2011', 'LOST-1012', 'USR-015', 'USR-004', 'Orange loop labeled KD-2026',        'Encrypted volume password',     'HANDED_OVER', 'Drive unlocked by claimant',   '2026-11-21 13:15:00', '2026-11-21 14:00:00'),
('CLM-3012', 'FOUND-2012', 'LOST-1013', 'USR-016', 'USR-022', 'Blue silicone tag B-214',            'Hostel allotment slip',         'HANDED_OVER', 'Hostel room B-214 verified',   '2026-11-20 18:00:00', '2026-11-20 18:45:00'),
('CLM-3013', 'FOUND-2013', 'LOST-1014', 'USR-017', 'USR-004', 'NASA sticker near base',             'Dented bottom rim',             'HANDED_OVER', 'Markings verified',            '2026-11-19 12:30:00', '2026-11-19 13:15:00'),
('CLM-3014', 'FOUND-2014', 'LOST-1015', 'USR-018', 'USR-004', 'Engraving reads RITHIKA K',          'iPad magnetic pair check',      'HANDED_OVER', 'Paired with owner iPad',       '2026-11-18 15:20:00', '2026-11-18 16:05:00'),
('CLM-3015', 'FOUND-2015', 'LOST-1016', 'USR-019', 'USR-004', 'Classmate book with sticky notes',   'Handwriting sample match',      'HANDED_OVER', 'Handwriting verified',         '2026-11-17 11:00:00', '2026-11-17 11:45:00'),
('CLM-3016', 'FOUND-2016', 'LOST-1017', 'USR-024', 'USR-022', 'Ray-Ban cloth with MS initials',     'Prescription card inside',      'HANDED_OVER', 'Initials MS confirmed',        '2026-11-16 14:30:00', '2026-11-16 15:10:00'),
('CLM-3017', 'FOUND-2017', 'LOST-1018', 'USR-001', 'USR-004', 'Anker 65W with white braided cable', 'Amazon invoice on phone',       'HANDED_OVER', 'Invoice matched model',        '2026-11-15 16:15:00', '2026-11-15 17:00:00'),
('CLM-3018', 'FOUND-2018', 'LOST-1019', 'USR-002', 'USR-022', 'Initials RH near air valve',         'Team jersey photo',             'HANDED_OVER', 'Valve marking confirmed',      '2026-11-14 17:45:00', '2026-11-14 18:30:00'),
('CLM-3019', 'FOUND-2019', 'LOST-1020', 'USR-007', 'USR-022', 'Wildcraft pouch with Metro card',    'Metro card last 4 digits 9912', 'HANDED_OVER', 'Card digits matched',          '2026-11-13 13:00:00', '2026-11-13 13:50:00'),
('CLM-3020', 'FOUND-2020', 'LOST-1021', 'USR-011', 'USR-004', 'Purple Galaxy Buds2 Pro star shell', 'Galaxy Wearable serial match',  'HANDED_OVER', 'Bluetooth serial verified',    '2026-12-03 15:00:00', '2026-12-03 16:00:00'),
('CLM-3021', 'FOUND-2021', 'LOST-1025', 'USR-023', 'USR-004', 'HID badge green faculty lanyard',    'Faculty ID Dr. P. Dhivya',      'APPROVED',    'Approved — ready for pickup',  '2026-12-05 11:00:00', '2026-12-05 11:45:00'),
('CLM-3022', 'FOUND-2022', 'LOST-1024', 'USR-020', 'USR-022', 'Yellow tape tag on 90W brick',       'Dell service tag on laptop',    'APPROVED',    'Approved — ready for pickup',  '2026-12-05 14:20:00', '2026-12-05 15:00:00'),
('CLM-3023', 'FOUND-2023', 'LOST-1023', 'USR-013', 'USR-004', 'PyCon India bookmark inside',        'Name pencil note page 1',       'APPROVED',    'Approved — ready for pickup',  '2026-12-04 16:30:00', '2026-12-04 17:15:00'),
('CLM-3024', 'FOUND-2024', 'LOST-1007', 'USR-009', NULL,      'Yellow overgrip with BG65 string',   'Tournament registration receipt','PENDING_VERIFICATION', NULL,                  '2026-12-06 09:00:00', NULL),
('CLM-3025', 'FOUND-2025', 'LOST-1022', 'USR-012', NULL,      'Decathlon silver reflective trim',   'Purchased from sports store',   'PENDING_VERIFICATION', NULL,                  '2026-12-06 10:15:00', NULL),
('CLM-3026', 'FOUND-2026', NULL,        'USR-019', NULL,      'Replaced cord zipper pull',          'Hostel room 104 resident',      'PENDING_VERIFICATION', NULL,                  '2026-12-06 11:30:00', NULL),
('CLM-3027', 'FOUND-2027', NULL,        'USR-008', NULL,      'Black leather fob stamped Y',        'Scooter key spare match',       'PENDING_VERIFICATION', NULL,                  '2026-12-06 12:00:00', NULL);

-- 10. Custody Handovers (20 rows — 1:1 with CLM-3001..CLM-3020 and FOUND-2001..FOUND-2020)
INSERT INTO handover (handover_id, claim_id, found_id, officer_user_id, recipient_name, recipient_gov_id_no, signature_hash, locker_released, verification_notes, handover_timestamp) VALUES
('HND-5001', 'CLM-3001', 'FOUND-2001', 'USR-004', 'Asmitha B',         '7376231CD108', 'SIG-SHA256-5001', 'LOCKER-SEC-A01', 'Photo ID & serial verified',    '2026-11-28 16:00:00'),
('HND-5002', 'CLM-3002', 'FOUND-2002', 'USR-022', 'Rahul Hariharan P', '7376231CS271', 'SIG-SHA256-5002', 'LOCKER-SEC-A02', 'Student ID & audio pair check', '2026-11-29 18:00:00'),
('HND-5003', 'CLM-3003', 'FOUND-2003', 'USR-004', 'Priya S',           '7376231EC201', 'SIG-SHA256-5003', 'LOCKER-SEC-B01', 'Book markings verified',        '2026-11-30 14:15:00'),
('HND-5004', 'CLM-3004', 'FOUND-2004', 'USR-004', 'Kavya M',           '7376231CD108', 'SIG-SHA256-5004', 'LOCKER-SEC-B02', 'Wallet contents matched',       '2026-12-01 13:00:00'),
('HND-5005', 'CLM-3005', 'FOUND-2005', 'USR-022', 'Dr. Arun Kumar',    'EMP-PHY-902',  'SIG-SHA256-5005', 'LOCKER-SEC-C01', 'Faculty ID & engraving checked','2026-12-01 19:00:00'),
('HND-5006', 'CLM-3006', 'FOUND-2006', 'USR-010', 'Vikram R',          '7376231ME114', 'SIG-SHA256-5006', 'LOCKER-SEC-C02', 'Key verified at parking gate',  '2026-12-02 11:00:00'),
('HND-5007', 'CLM-3007', 'FOUND-2007', 'USR-004', 'Charumathi S',      '7376232AD121', 'SIG-SHA256-5007', 'LOCKER-SEC-A03', 'USB receiver paired live',      '2026-11-25 16:45:00'),
('HND-5008', 'CLM-3008', 'FOUND-2008', 'USR-004', 'Karthikeyan R',     '7376232AD176', 'SIG-SHA256-5008', 'LOCKER-SEC-B03', 'ID verified visually',          '2026-11-26 12:15:00'),
('HND-5009', 'CLM-3009', 'FOUND-2009', 'USR-004', 'Sabarish V',        '7376232AD227', 'SIG-SHA256-5009', 'LOCKER-SEC-B04', 'Etching matched ID',            '2026-11-24 15:40:00'),
('HND-5010', 'CLM-3010', 'FOUND-2010', 'USR-022', 'Santhiya S',        '7376232AD241', 'SIG-SHA256-5010', 'LOCKER-SEC-C03', 'Student ID checked',            '2026-11-22 18:10:00'),
('HND-5011', 'CLM-3011', 'FOUND-2011', 'USR-004', 'Kabilan D',         '7376231CD119', 'SIG-SHA256-5011', 'LOCKER-SEC-A04', 'SSD password unlocked',         '2026-11-21 14:45:00'),
('HND-5012', 'CLM-3012', 'FOUND-2012', 'USR-022', 'Naveen KS',         '7376231CD132', 'SIG-SHA256-5012', 'LOCKER-SEC-C04', 'Hostel slip verified',          '2026-11-20 19:15:00'),
('HND-5013', 'CLM-3013', 'FOUND-2013', 'USR-004', 'Praneshraj S',      '7376231CD138', 'SIG-SHA256-5013', 'LOCKER-SEC-D01', 'Student ID verified',           '2026-11-19 14:00:00'),
('HND-5014', 'CLM-3014', 'FOUND-2014', 'USR-004', 'Rithika Sri K',     '7376231CD142', 'SIG-SHA256-5014', 'LOCKER-SEC-A05', 'Stylus paired with iPad',       '2026-11-18 16:40:00'),
('HND-5015', 'CLM-3015', 'FOUND-2015', 'USR-004', 'Baavana M',         '7376231CS119', 'SIG-SHA256-5015', 'LOCKER-SEC-B05', 'Notebook verified',             '2026-11-17 12:30:00'),
('HND-5016', 'CLM-3016', 'FOUND-2016', 'USR-022', 'Madhumitha S',      '7376231EC204', 'SIG-SHA256-5016', 'LOCKER-SEC-C05', 'Student ID checked',            '2026-11-16 15:50:00'),
('HND-5017', 'CLM-3017', 'FOUND-2017', 'USR-004', 'Asmitha B',         '7376231CD108', 'SIG-SHA256-5017', 'LOCKER-SEC-A06', 'Purchase invoice checked',      '2026-11-15 17:35:00'),
('HND-5018', 'CLM-3018', 'FOUND-2018', 'USR-022', 'Rahul Hariharan P', '7376231CS271', 'SIG-SHA256-5018', 'LOCKER-SEC-D02', 'Student ID verified',           '2026-11-14 19:00:00'),
('HND-5019', 'CLM-3019', 'FOUND-2019', 'USR-022', 'Priya S',           '7376231EC201', 'SIG-SHA256-5019', 'LOCKER-SEC-B06', 'Metro card verified',           '2026-11-13 14:20:00'),
('HND-5020', 'CLM-3020', 'FOUND-2020', 'USR-004', 'Charumathi S',      '7376232AD121', 'SIG-SHA256-5020', 'LOCKER-SEC-A07', 'Bluetooth serial verified',     '2026-12-03 16:45:00');

-- 11. Notifications (25 rows)
INSERT INTO notification (notification_id, recipient_user_id, title, message, notif_type, reference_id, is_read) VALUES
('NOTIF-6001', 'USR-001', 'Match Suggested: Apple MacBook Air',   '96% match found at Main Library Desk',        'MATCH_SUGGESTION', 'SUGG-4001', TRUE),
('NOTIF-6002', 'USR-001', 'Handover Complete',                    'Item FOUND-2001 returned to Asmitha B',       'HANDOVER_SUCCESS', 'HND-5001',  TRUE),
('NOTIF-6003', 'USR-002', 'Match Suggested: Sony Headphones',     '91% match found at Engineering Quad',         'MATCH_SUGGESTION', 'SUGG-4002', TRUE),
('NOTIF-6004', 'USR-002', 'Handover Complete',                    'Item FOUND-2002 returned to Rahul',           'HANDOVER_SUCCESS', 'HND-5002',  TRUE),
('NOTIF-6005', 'USR-007', 'Match Suggested: Algorithms Book',     '94% match found at Student Cafeteria',        'MATCH_SUGGESTION', 'SUGG-4003', TRUE),
('NOTIF-6006', 'USR-003', 'Match Suggested: Fossil Wallet',       '93% match found at Science Block',            'MATCH_SUGGESTION', 'SUGG-4004', TRUE),
('NOTIF-6007', 'USR-006', 'Handover Complete',                    'Watch FOUND-2005 returned to Dr. Arun Kumar', 'HANDOVER_SUCCESS', 'HND-5005',  TRUE),
('NOTIF-6008', 'USR-008', 'Handover Complete',                    'Bike keys FOUND-2006 returned',               'HANDOVER_SUCCESS', 'HND-5006',  TRUE),
('NOTIF-6009', 'USR-009', 'Match Suggested: Yonex Racket',        '95% match found at Sports Complex',           'MATCH_SUGGESTION', 'SUGG-4007', FALSE),
('NOTIF-6010', 'USR-004', 'New Claim Submitted: CLM-3024',        'Sneha K submitted claim for FOUND-2024',      'CLAIM_UPDATE',     'CLM-3024',  FALSE),
('NOTIF-6011', 'USR-011', 'Handover Complete',                    'Mouse FOUND-2007 returned to Charumathi S',   'HANDOVER_SUCCESS', 'HND-5007',  TRUE),
('NOTIF-6012', 'USR-012', 'New Claim Submitted: CLM-3025',        'Claim queued for umbrella FOUND-2025',        'CLAIM_UPDATE',     'CLM-3025',  FALSE),
('NOTIF-6013', 'USR-013', 'Claim Approved: CLM-3023',             'Collect Clean Code book at Main Gate Desk',   'HANDOVER_READY',   'CLM-3023',  FALSE),
('NOTIF-6014', 'USR-014', 'Handover Complete',                    'Denim jacket FOUND-2010 returned',            'HANDOVER_SUCCESS', 'HND-5010',  TRUE),
('NOTIF-6015', 'USR-015', 'Handover Complete',                    'SanDisk SSD FOUND-2011 returned',             'HANDOVER_SUCCESS', 'HND-5011',  TRUE),
('NOTIF-6016', 'USR-016', 'Handover Complete',                    'Keyring FOUND-2012 returned',                 'HANDOVER_SUCCESS', 'HND-5012',  TRUE),
('NOTIF-6017', 'USR-017', 'Handover Complete',                    'Bottle FOUND-2013 returned',                  'HANDOVER_SUCCESS', 'HND-5013',  TRUE),
('NOTIF-6018', 'USR-018', 'Handover Complete',                    'Apple Pencil FOUND-2014 returned',            'HANDOVER_SUCCESS', 'HND-5014',  TRUE),
('NOTIF-6019', 'USR-019', 'New Claim Submitted: CLM-3026',        'Hoodie claim awaiting security review',       'CLAIM_UPDATE',     'CLM-3026',  FALSE),
('NOTIF-6020', 'USR-020', 'Claim Approved: CLM-3022',             'Collect Dell charger at Main Gate Desk',      'HANDOVER_READY',   'CLM-3022',  FALSE),
('NOTIF-6021', 'USR-023', 'Claim Approved: CLM-3021',             'Collect faculty badge at Main Gate Desk',     'HANDOVER_READY',   'CLM-3021',  FALSE),
('NOTIF-6022', 'USR-024', 'Handover Complete',                    'Sunglasses FOUND-2016 returned',              'HANDOVER_SUCCESS', 'HND-5016',  TRUE),
('NOTIF-6023', 'USR-005', '60-Day Expiry Alert: 3 Items',         'FOUND-2031..2033 flagged for charity batch',  'EXPIRY_ALERT',     'BATCH-101', FALSE),
('NOTIF-6024', 'USR-008', 'New Claim Submitted: CLM-3027',        'Scooter key claim queued for review',         'CLAIM_UPDATE',     'CLM-3027',  FALSE),
('NOTIF-6025', 'USR-004', 'Pending Claims Queue Reminder',        '4 claims pending verification at desk',       'DESK_REMINDER',    'QUEUE-04',  FALSE);
