-- Sample data for all tables. Run create_table.sql first.
-- Loads everything or nothing, and refuses to run twice. Existing users are kept.
-- Dates are relative to the day you run it, so overdue claims stay realistic.
BEGIN;

DO
$$
BEGIN
    IF EXISTS (SELECT 1 FROM claim WHERE claim_number = 'CLM-1001') THEN
        RAISE EXCEPTION 'Sample data is already loaded';
    END IF;
END
$$;


-- App User (all share one demo password; Kenji is inactive to show the deactivated message)
INSERT INTO app_user (email, password, first_name, last_name, role, active_flag)
SELECT v.email, 
       'f11c8b02d4aacd2461f184e3ccbdaf598fda298ba4ca629a7e2f7a73e74d67106a6fcca8530aa5704962e0ba5897c80fd6fb4f318e621ac7541ae3e1021ba9d6'
       , v.first_name, v.last_name, 'ADJUSTER', v.active_flag
FROM (VALUES
    ('mei.tan@example.com',     'Mei',   'Tan',    'Y'),
    ('arun.sharma@example.com', 'Arun',  'Sharma', 'Y'),
    ('siti.rahman@example.com', 'Siti',  'Rahman', 'Y'),
    ('nok.srisai@example.com',  'Nok',   'Srisai', 'Y'),
    ('grace.lim@example.com',   'Grace', 'Lim',    'Y'),
    ('kenji.sato@example.com',  'Kenji', 'Sato',   'N')
) AS v (email, first_name, last_name, active_flag)
ON CONFLICT (email) DO NOTHING;


-- Policy Holder
INSERT INTO policy_holder (first_name, last_name, email, phone, address, created_by, updated_by)
SELECT v.first_name, v.last_name, v.email, v.phone, v.address, u.user_id, u.user_id
FROM (VALUES
    ('Asha',    'Kumar',    'asha.kumar@example.com',    '+65 5550 0101',   '12 Sample Road, Singapore'),
    ('Daniel',  'Ong',      'daniel.ong@example.com',    '+65 5550 0102',   '45 Example Avenue, Singapore'),
    ('Farah',   'Aziz',     'farah.aziz@example.com',    '+60 5550 0103',   '8 Jalan Contoh, Kuala Lumpur'),
    ('Wei',     'Chong',    'wei.chong@example.com',     '+60 5550 0104',   '21 Jalan Contoh, Penang'),
    ('Somchai', 'Prasert',  'somchai.p@example.com',     '+66 5550 0105',   '99 Sample Soi, Bangkok'),
    ('Malee',   'Wong',     'malee.wong@example.com',    '+66 5550 0106',   '17 Sample Soi, Chiang Mai'),
    ('Ka Yan',  'Cheung',   'kayan.cheung@example.com',  '+852 5550 0107',  '3 Example Street, Hong Kong'),
    ('Peter',   'Lau',      'peter.lau@example.com',     '+852 5550 0108',  '60 Example Street, Hong Kong'),
    ('Budi',    'Santoso',  'budi.santoso@example.com',  '+62 5550 0109',   '5 Jalan Contoh, Jakarta'),
    ('Dewi',    'Lestari',  'dewi.lestari@example.com',  '+62 5550 0110',   '14 Jalan Contoh, Surabaya'),
    ('Olivia',  'Brown',    'olivia.brown@example.com',  '+61 5550 0111',   '7 Sample Street, Sydney'),
    ('Jack',    'Wilson',   'jack.wilson@example.com',   '+61 5550 0112',   '30 Sample Street, Melbourne')
) AS v (first_name, last_name, email, phone, address)
CROSS JOIN app_user u
WHERE u.email = 'mei.tan@example.com';


-- Policy (six markets: SG, MY, TH, HK, ID, AU)
INSERT INTO policy (policy_number, policy_holder_id, policy_type, market, currency, coverage_limit,
                    start_date, end_date, created_by, updated_by)
SELECT v.policy_number, h.policy_holder_id, v.policy_type, v.market, v.currency, v.coverage_limit,
       CURRENT_DATE - 240, CURRENT_DATE + 124, u.user_id, u.user_id
FROM (VALUES
    ('POL-5001', 'asha.kumar@example.com',   'MOTOR',    'SG', 'SGD', 80000),
    ('POL-5002', 'asha.kumar@example.com',   'PROPERTY', 'SG', 'SGD', 500000),
    ('POL-5003', 'daniel.ong@example.com',   'MOTOR',    'SG', 'SGD', 60000),
    ('POL-5004', 'farah.aziz@example.com',   'MOTOR',    'MY', 'MYR', 150000),
    ('POL-5005', 'wei.chong@example.com',    'PROPERTY', 'MY', 'MYR', 900000),
    ('POL-5006', 'somchai.p@example.com',    'MOTOR',    'TH', 'THB', 1500000),
    ('POL-5007', 'malee.wong@example.com',   'PROPERTY', 'TH', 'THB', 6000000),
    ('POL-5008', 'kayan.cheung@example.com', 'MOTOR',    'HK', 'HKD', 400000),
    ('POL-5009', 'peter.lau@example.com',    'PROPERTY', 'HK', 'HKD', 3000000),
    ('POL-5010', 'budi.santoso@example.com', 'MOTOR',    'ID', 'IDR', 500000000),
    ('POL-5011', 'dewi.lestari@example.com', 'PROPERTY', 'ID', 'IDR', 4000000000),
    ('POL-5012', 'olivia.brown@example.com', 'MOTOR',    'AU', 'AUD', 70000),
    ('POL-5013', 'jack.wilson@example.com',  'PROPERTY', 'AU', 'AUD', 800000)
) AS v (policy_number, holder_email, policy_type, market, currency, coverage_limit)
JOIN policy_holder h ON h.email = v.holder_email
CROSS JOIN app_user u
WHERE u.email = 'mei.tan@example.com';


-- Claimant: policyholders claiming for themselves
INSERT INTO claimant (policy_holder_id, first_name, last_name, email, phone, created_by, updated_by)
SELECT h.policy_holder_id, h.first_name, h.last_name, h.email, h.phone, h.created_by, h.updated_by
FROM policy_holder h
WHERE EXISTS (SELECT 1 FROM policy p WHERE p.policy_holder_id = h.policy_holder_id AND p.policy_number LIKE 'POL-50%');

-- Claimant: third parties with no policy
INSERT INTO claimant (first_name, last_name, email, phone, created_by, updated_by)
SELECT v.first_name, v.last_name, v.email, v.phone, u.user_id, u.user_id
FROM (VALUES
    ('Ben',    'Lee',     'ben.lee@example.com',     '+65 5550 0201'),
    ('Raj',    'Pillai',  'raj.pillai@example.com',  '+65 5550 0202'),
    ('Aminah', 'Hassan',  'aminah.h@example.com',    '+60 5550 0203'),
    ('Niran',  'Suksai',  'niran.s@example.com',     NULL),
    ('Chris',  'Ho',      'chris.ho@example.com',    '+852 5550 0205'),
    ('Emma',   'Davis',   'emma.davis@example.com',  '+61 5550 0206')
) AS v (first_name, last_name, email, phone)
CROSS JOIN app_user u
WHERE u.email = 'mei.tan@example.com';


-- Claim (*_ago and due_in are days from today; a negative due_in is overdue)
INSERT INTO claim (claim_number, policy_id, claimant_id, adjuster_id, status, priority, incident_date, reported_date,
                   due_date, incident_location, description, currency, reserve_amount, paid_amount,
                   created_by, created_on, updated_by, updated_on)
SELECT v.claim_number, p.policy_id, c.claimant_id, a.user_id, v.status, v.priority,
       CURRENT_DATE - v.incident_ago, CURRENT_DATE - v.reported_ago, CURRENT_DATE + v.due_in,
       v.location, v.description, p.currency, v.reserve, v.paid,
       u.user_id, CURRENT_DATE - v.reported_ago + TIME '09:00', u.user_id, CURRENT_DATE - v.reported_ago + TIME '09:00'
FROM (VALUES
    ('CLM-1001', 'POL-5001', 'ben.lee@example.com',      'mei.tan@example.com',     'UNDER_REVIEW',  'HIGH',   16, 14,  -5, 'Orchard Road',        'Rear bumper and tail light damaged in a collision at a junction.', 8000, 3000),
    ('CLM-1002', 'POL-5002', 'asha.kumar@example.com',   'mei.tan@example.com',     'APPROVED',      'HIGH',   30, 28,   2, 'Bedok',               'Kitchen fire. Cabinets, wiring and ceiling need replacing.', 65000, 20000),
    ('CLM-1003', 'POL-5003', 'daniel.ong@example.com',   'mei.tan@example.com',     'AWAITING_INFO', 'MEDIUM', 12, 10,  -1, 'Pan Island Expressway', 'Windscreen cracked by debris from a truck.', 2400, 0),
    ('CLM-1004', 'POL-5003', 'raj.pillai@example.com',   'mei.tan@example.com',     'NEW',           'HIGH',    3,  2,   5, 'Tampines',            'Insured car hit a parked motorcycle.', 5500, 0),
    ('CLM-1005', 'POL-5001', 'asha.kumar@example.com',   'mei.tan@example.com',     'SETTLED',       'LOW',    50, 48,  -8, 'Jurong East',         'Side mirror damaged in a car park.', 900, 900),
    ('CLM-1006', 'POL-5002', 'asha.kumar@example.com',   'mei.tan@example.com',     'UNDER_REVIEW',  'MEDIUM',  9,  7,   7, 'Bedok',               'Water leak from the unit above damaged the bedroom floor.', 12000, 0),
    ('CLM-1007', 'POL-5003', 'daniel.ong@example.com',   NULL,                      'NEW',           'MEDIUM',  2,  1,  12, 'Woodlands',           'Front door dented in a car park.', 1800, 0),
    ('CLM-1008', 'POL-5004', 'farah.aziz@example.com',   'siti.rahman@example.com', 'APPROVED',      'MEDIUM', 25, 23,   3, 'Kuala Lumpur',        'Front collision. Bonnet and radiator damaged.', 18500, 6000),
    ('CLM-1009', 'POL-5004', 'aminah.h@example.com',     'siti.rahman@example.com', 'UNDER_REVIEW',  'HIGH',   11,  9,  -2, 'Petaling Jaya',       'Multi-car collision. Third-party vehicle needs major repair.', 42000, 0),
    ('CLM-1010', 'POL-5005', 'wei.chong@example.com',    'siti.rahman@example.com', 'AWAITING_INFO', 'HIGH',   20, 18,  -4, 'George Town',         'Roof damaged in a storm. Waiting for the surveyor report.', 95000, 0),
    ('CLM-1011', 'POL-5005', 'wei.chong@example.com',    'siti.rahman@example.com', 'REJECTED',      'LOW',    40, 38, -10, 'George Town',         'Wall cracks reported after renovation work.', 0, 0),
    ('CLM-1012', 'POL-5006', 'niran.s@example.com',      'nok.srisai@example.com',  'UNDER_REVIEW',  'MEDIUM',  8,  6,   6, 'Sukhumvit Road',      'Insured car hit a food stall while reversing.', 85000, 0),
    ('CLM-1013', 'POL-5006', 'somchai.p@example.com',    'nok.srisai@example.com',  'CLOSED',        'LOW',    60, 58, -20, 'Bangkok',             'Tyre and rim damaged by a pothole.', 14000, 14000),
    ('CLM-1014', 'POL-5007', 'malee.wong@example.com',   'nok.srisai@example.com',  'APPROVED',      'HIGH',   22, 20,  -3, 'Chiang Mai',          'Flood damage to the ground floor and furniture.', 780000, 250000),
    ('CLM-1015', 'POL-5007', 'malee.wong@example.com',   NULL,                      'NEW',           'LOW',     3,  1,  14, 'Chiang Mai',          'Garden wall damaged by a fallen tree.', 60000, 0),
    ('CLM-1016', 'POL-5008', 'kayan.cheung@example.com', 'grace.lim@example.com',   'UNDER_REVIEW',  'LOW',     7,  5,   9, 'Causeway Bay',        'Paintwork scratched along the driver side.', 9500, 0),
    ('CLM-1017', 'POL-5008', 'chris.ho@example.com',     'grace.lim@example.com',   'APPROVED',      'HIGH',   19, 17,   1, 'Kowloon',             'Rear-end collision. Third-party taxi off the road.', 68000, 25000),
    ('CLM-1018', 'POL-5009', 'peter.lau@example.com',    'grace.lim@example.com',   'AWAITING_INFO', 'MEDIUM', 15, 13,   4, 'Sha Tin',             'Burglary. Waiting for the police report and receipts.', 120000, 0),
    ('CLM-1019', 'POL-5010', 'budi.santoso@example.com', 'siti.rahman@example.com', 'NEW',           'HIGH',    4,  3,   3, 'Jakarta',             'Car swept into a barrier during heavy rain.', 75000000, 0),
    ('CLM-1020', 'POL-5011', 'dewi.lestari@example.com', 'siti.rahman@example.com', 'UNDER_REVIEW',  'MEDIUM', 14, 12,  -1, 'Surabaya',            'Electrical short circuit damaged appliances.', 38000000, 0),
    ('CLM-1021', 'POL-5010', 'budi.santoso@example.com', 'siti.rahman@example.com', 'SETTLED',       'MEDIUM', 45, 43, -12, 'Jakarta',             'Headlight and fender replaced after a minor collision.', 12500000, 12500000),
    ('CLM-1022', 'POL-5012', 'olivia.brown@example.com', 'arun.sharma@example.com', 'APPROVED',      'MEDIUM', 18, 16,   5, 'Sydney',              'Hail damage to roof and bonnet.', 7200, 2500),
    ('CLM-1023', 'POL-5012', 'emma.davis@example.com',   'arun.sharma@example.com', 'UNDER_REVIEW',  'HIGH',   10,  8,  -2, 'Parramatta',          'Insured car failed to give way. Third-party door and airbags damaged.', 15800, 0),
    ('CLM-1024', 'POL-5013', 'jack.wilson@example.com',  'arun.sharma@example.com', 'NEW',           'HIGH',    2,  1,   6, 'Melbourne',           'Burst pipe flooded the living room.', 28000, 0),
    ('CLM-1025', 'POL-5013', 'jack.wilson@example.com',  'arun.sharma@example.com', 'CLOSED',        'LOW',    70, 68, -30, 'Melbourne',           'Fence damage caused by wear and tear, not covered.', 0, 0)
) AS v (claim_number, policy_number, claimant_email, adjuster_email, status, priority, incident_ago, reported_ago,
        due_in, location, description, reserve, paid)
JOIN policy p ON p.policy_number = v.policy_number
JOIN claimant c ON c.email = v.claimant_email
LEFT JOIN app_user a ON a.email = v.adjuster_email
CROSS JOIN app_user u
WHERE u.email = 'mei.tan@example.com';


-- Claim Event: creation and assignment
INSERT INTO claim_event (claim_id, event_type, old_value, new_value, reason, created_by, created_on)
SELECT claim_id, 'CLAIM_CREATED', NULL, 'NEW', NULL, created_by, created_on
FROM claim
WHERE claim_number LIKE 'CLM-10%';

INSERT INTO claim_event (claim_id, event_type, old_value, new_value, reason, created_by, created_on)
SELECT c.claim_id, 'ASSIGNED', NULL, a.first_name || ' ' || a.last_name, NULL, c.created_by, c.created_on + INTERVAL '1 hour'
FROM claim c
JOIN app_user a ON a.user_id = c.adjuster_id
WHERE c.claim_number LIKE 'CLM-10%';

-- Claim Event: the status steps that lead to each claim's current status
INSERT INTO claim_event (claim_id, event_type, old_value, new_value, reason, created_by, created_on)
SELECT c.claim_id, 'STATUS_CHANGED', s.old_status, s.new_status, s.reason, c.adjuster_id,
       c.created_on + s.days * INTERVAL '1 day' + INTERVAL '2 hours'
FROM claim c
JOIN (VALUES
    ('NEW',          'UNDER_REVIEW',  'Policy is valid on the incident date',   1),
    ('UNDER_REVIEW', 'AWAITING_INFO', 'Supporting documents are missing',       2),
    ('UNDER_REVIEW', 'APPROVED',      'Damage confirmed and covered by policy', 4),
    ('UNDER_REVIEW', 'REJECTED',      'Damage is not covered by the policy',    4),
    ('APPROVED',     'SETTLED',       'Final payment made',                     8),
    ('SETTLED',      'CLOSED',        'No further action needed',              10),
    ('REJECTED',     'CLOSED',        'Claimant informed, no appeal received', 10)
) AS s (old_status, new_status, reason, days)
  ON (s.new_status = 'UNDER_REVIEW' AND c.status <> 'NEW')
  OR (s.new_status = 'AWAITING_INFO' AND c.status = 'AWAITING_INFO')
  OR (s.new_status = 'APPROVED' AND (c.status IN ('APPROVED', 'SETTLED') OR (c.status = 'CLOSED' AND c.paid_amount > 0)))
  OR (s.new_status = 'REJECTED' AND (c.status = 'REJECTED' OR (c.status = 'CLOSED' AND c.paid_amount = 0)))
  OR (s.new_status = 'SETTLED' AND (c.status = 'SETTLED' OR (c.status = 'CLOSED' AND c.paid_amount > 0)))
  OR (s.old_status = 'SETTLED' AND s.new_status = 'CLOSED' AND c.status = 'CLOSED' AND c.paid_amount > 0)
  OR (s.old_status = 'REJECTED' AND s.new_status = 'CLOSED' AND c.status = 'CLOSED' AND c.paid_amount = 0)
WHERE c.claim_number LIKE 'CLM-10%';

-- Claim Event: reserve raised on approved claims
INSERT INTO claim_event (claim_id, event_type, old_value, new_value, reason, created_by, created_on)
SELECT claim_id, 'RESERVE_CHANGED', ROUND(reserve_amount * 0.6, 2)::TEXT, reserve_amount::TEXT,
       'Updated after the repair quote', adjuster_id, created_on + INTERVAL '3 days 5 hours'
FROM claim
WHERE claim_number LIKE 'CLM-10%' AND status = 'APPROVED';


-- Claim Note
INSERT INTO claim_note (claim_id, note_text, created_by, created_on, updated_by, updated_on)
SELECT c.claim_id, v.note_text, c.adjuster_id, c.created_on + v.hours * INTERVAL '1 hour',
       c.adjuster_id, c.created_on + v.hours * INTERVAL '1 hour'
FROM (VALUES
    ('CLM-1001', 28, 'Called Ben. He will send photos of the damage.'),
    ('CLM-1001', 75, 'Photos received. Asked the garage for a quote.'),
    ('CLM-1002', 30, 'Surveyor visit booked. Family is staying with relatives.'),
    ('CLM-1002', 124, 'First payment released for urgent repairs.'),
    ('CLM-1003', 52, 'Asked Daniel for the dashcam video.'),
    ('CLM-1006', 27, 'Building management confirmed the leak came from the unit above.'),
    ('CLM-1008', 50, 'Quote looks reasonable. No sign of earlier damage.'),
    ('CLM-1009', 29, 'Three vehicles involved. Waiting for liability to be agreed.'),
    ('CLM-1010', 53, 'Surveyor report is late. Will follow up this week.'),
    ('CLM-1014', 31, 'Ground floor not usable. Treat as urgent.'),
    ('CLM-1017', 49, 'Taxi owner is losing income. Asked the repairer to speed up.'),
    ('CLM-1018', 51, 'Police report requested from the claimant.'),
    ('CLM-1022', 28, 'Hail storm confirmed by weather records.'),
    ('CLM-1023', 30, 'Insured driver accepted fault.')
) AS v (claim_number, hours, note_text)
JOIN claim c ON c.claim_number = v.claim_number;


-- Document (details only: the files themselves do not exist yet)
INSERT INTO document (claim_id, file_name, content_type, file_size, storage_path, created_by, created_on, updated_by, updated_on)
SELECT c.claim_id, v.file_name, v.content_type, v.file_size, 'sample/' || c.claim_number || '/' || v.file_name,
       c.adjuster_id, c.created_on + INTERVAL '2 days 1 hour', c.adjuster_id, c.created_on + INTERVAL '2 days 1 hour'
FROM (VALUES
    ('CLM-1001', 'rear-damage.jpg',      'image/jpeg',      1843200),
    ('CLM-1001', 'accident-report.pdf',  'application/pdf',  412000),
    ('CLM-1002', 'kitchen-fire.jpg',     'image/jpeg',      2560000),
    ('CLM-1002', 'surveyor-report.pdf',  'application/pdf',  980000),
    ('CLM-1003', 'windscreen.jpg',       'image/jpeg',      1200000),
    ('CLM-1006', 'bedroom-floor.jpg',    'image/jpeg',      1650000),
    ('CLM-1008', 'repair-quote.pdf',     'application/pdf',  210000),
    ('CLM-1009', 'police-report.pdf',    'application/pdf',  640000),
    ('CLM-1014', 'flood-damage.jpg',     'image/jpeg',      3100000),
    ('CLM-1017', 'taxi-damage.jpg',      'image/jpeg',      1900000),
    ('CLM-1022', 'hail-damage.jpg',      'image/jpeg',      2200000),
    ('CLM-1023', 'third-party-door.jpg', 'image/jpeg',      1750000)
) AS v (claim_number, file_name, content_type, file_size)
JOIN claim c ON c.claim_number = v.claim_number;

INSERT INTO claim_event (claim_id, event_type, old_value, new_value, reason, created_by, created_on)
SELECT claim_id, 'DOCUMENT_ADDED', NULL, file_name, NULL, created_by, created_on
FROM document
WHERE storage_path LIKE 'sample/CLM-10%';


-- Repairer (one motor and one property repairer per market, plus one inactive)
INSERT INTO repairer (name, repairer_type, email, phone, market, active_flag, created_by, updated_by)
SELECT v.name, v.repairer_type, v.email, v.phone, v.market, v.active_flag, u.user_id, u.user_id
FROM (VALUES
    ('City Auto Garage',       'MOTOR',    'city.auto@example.com',       '+65 5550 0301',  'SG', 'Y'),
    ('Lion Home Repairs',      'PROPERTY', 'lion.home@example.com',       '+65 5550 0302',  'SG', 'Y'),
    ('Old Town Motors',        'MOTOR',    'old.town@example.com',        '+65 5550 0303',  'SG', 'N'),
    ('Klang Valley Auto',      'MOTOR',    'klang.auto@example.com',      '+60 5550 0304',  'MY', 'Y'),
    ('Penang Builders',        'PROPERTY', 'penang.build@example.com',    '+60 5550 0305',  'MY', 'Y'),
    ('Bangkok Body Shop',      'MOTOR',    'bangkok.body@example.com',    '+66 5550 0306',  'TH', 'Y'),
    ('Northern Restoration',   'PROPERTY', 'northern.rest@example.com',   '+66 5550 0307',  'TH', 'Y'),
    ('Harbour Motor Works',    'MOTOR',    'harbour.motor@example.com',   '+852 5550 0308', 'HK', 'Y'),
    ('Kowloon Property Care',  'PROPERTY', 'kowloon.care@example.com',    '+852 5550 0309', 'HK', 'Y'),
    ('Jakarta Auto Service',   'MOTOR',    'jakarta.auto@example.com',    '+62 5550 0310',  'ID', 'Y'),
    ('Surabaya Home Fix',      'PROPERTY', 'surabaya.fix@example.com',    '+62 5550 0311',  'ID', 'Y'),
    ('Southern Cross Panels',  'MOTOR',    'southern.panel@example.com',  '+61 5550 0312',  'AU', 'Y'),
    ('Yarra Restoration',      'PROPERTY', 'yarra.rest@example.com',      '+61 5550 0313',  'AU', 'Y')
) AS v (name, repairer_type, email, phone, market, active_flag)
CROSS JOIN app_user u
WHERE u.email = 'mei.tan@example.com';


-- Repairer Message
INSERT INTO repairer_message (claim_id, repairer_id, message_text, status, retry_count, sent_on,
                              created_by, created_on, updated_by, updated_on)
SELECT c.claim_id, r.repairer_id, v.message_text, v.status, v.retry_count,
       CASE WHEN v.status = 'SENT' THEN c.created_on + v.hours * INTERVAL '1 hour' + INTERVAL '1 minute' END,
       c.adjuster_id, c.created_on + v.hours * INTERVAL '1 hour',
       c.adjuster_id, c.created_on + v.hours * INTERVAL '1 hour' + INTERVAL '1 minute'
FROM (VALUES
    ('CLM-1001', 'city.auto@example.com',      76, 'SENT',    0, 'Please send a quote for the rear bumper and tail light.'),
    ('CLM-1001', 'city.auto@example.com',     124, 'FAILED',  3, 'Any update on the quote?'),
    ('CLM-1002', 'lion.home@example.com',      54, 'SENT',    1, 'Please inspect the kitchen and send a repair plan.'),
    ('CLM-1006', 'lion.home@example.com',      98, 'PENDING', 0, 'Can you visit this week to check the bedroom floor?'),
    ('CLM-1008', 'klang.auto@example.com',     52, 'SENT',    0, 'Quote approved. Please start the repair.'),
    ('CLM-1010', 'penang.build@example.com',   77, 'FAILED',  3, 'Please put a temporary cover on the roof.'),
    ('CLM-1014', 'northern.rest@example.com', 100, 'SENT',    0, 'Please start drying the ground floor today.'),
    ('CLM-1017', 'harbour.motor@example.com',  74, 'SENT',    0, 'The taxi is urgent. When can it be ready?'),
    ('CLM-1022', 'southern.panel@example.com', 99, 'SENT',    2, 'Please confirm the hail repair date.'),
    ('CLM-1023', 'southern.panel@example.com', 101, 'PENDING', 0, 'Please quote for the door and airbags.')
) AS v (claim_number, repairer_email, hours, status, retry_count, message_text)
JOIN claim c ON c.claim_number = v.claim_number
JOIN repairer r ON r.email = v.repairer_email;


-- A claim was last updated when its latest event happened
UPDATE claim c
SET updated_on = e.last_event_on,
    updated_by = COALESCE(c.adjuster_id, c.created_by)
FROM (SELECT claim_id, MAX(created_on) AS last_event_on FROM claim_event GROUP BY claim_id) e
WHERE e.claim_id = c.claim_id
  AND c.claim_number LIKE 'CLM-10%';

COMMIT;
