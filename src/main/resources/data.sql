-- Fictional accounts for the local H2 demonstration only. BCrypt hashes.
INSERT INTO users (full_name, email, phone, national_id, password_hash, role) VALUES
('Tariq Al-Harbi', 'owner@seaguard.local', '0500000001', '1000000001', '$2a$10$Cafewz25HLXFTgHcDN3cs.3ERyzsGHX63dLSDiWYQeCWc1TJv4DSO', 'OWNER'),
('Ahmed Al-Ghamdi', 'passenger@seaguard.local', '0500000002', '1000000002', '$2a$10$DpnRvYfQGfshS5Bwb4XX4u7jttvcIrrXIh8hqiR0HSWW6tZMWkGk2', 'PASSENGER'),
('Officer Fahad Al-Zahrani', 'officer@seaguard.local', '0500000003', '1000000003', '$2a$10$UOKm8TERpBnev/xFjGWhOu1Cp3VN4q/RHJJSX29P/OzeIBmKQoYji', 'OFFICER');

INSERT INTO boats (owner_id, boat_name, registration_no, capacity, boat_type, status) VALUES
(1, 'Coral', 'JD-104', 6, 'Recreational', 'ACTIVE'),
(1, 'Blue Horizon', 'JD-205', 8, 'Fishing', 'ACTIVE'),
(1, 'Sea Breeze', 'JD-306', 5, 'Fishing', 'ACTIVE');

-- Relative dates keep the local demo usable on later launch days.
INSERT INTO trip_permits (boat_id, reviewed_by, trip_type, departure_port, departure_time, expected_return_time, permit_status, last_lat, last_lng, gps_updated_at) VALUES
(1, NULL, 'DIVING', 'Jeddah Marina', DATEADD('HOUR', 24, CURRENT_TIMESTAMP), DATEADD('HOUR', 28, CURRENT_TIMESTAMP), 'PENDING', NULL, NULL, NULL),
(1, 3, 'RECREATIONAL', 'Jeddah Marina', DATEADD('HOUR', 48, CURRENT_TIMESTAMP), DATEADD('HOUR', 52, CURRENT_TIMESTAMP), 'APPROVED', NULL, NULL, NULL),
(2, 3, 'FISHING', 'Jeddah Marina', DATEADD('HOUR', -1, CURRENT_TIMESTAMP), DATEADD('HOUR', 2, CURRENT_TIMESTAMP), 'ACTIVE', 21.62, 39.10, CURRENT_TIMESTAMP),
(3, 3, 'FISHING', 'Jeddah Marina', DATEADD('HOUR', -5, CURRENT_TIMESTAMP), DATEADD('HOUR', -1, CURRENT_TIMESTAMP), 'OVERDUE', 21.55, 39.08, CURRENT_TIMESTAMP);

INSERT INTO trip_passengers (trip_id, passenger_id, passenger_name, national_id, phone, emergency_contact_name, emergency_contact_phone, confirmation_status) VALUES
(1, 2, 'Ahmed Al-Ghamdi', '1000000002', '0500000002', 'Demo Contact', '0500000012', 'PENDING'),
(2, 2, 'Ahmed Al-Ghamdi', '1000000002', '0500000002', 'Demo Contact', '0500000012', 'CONFIRMED'),
(3, 2, 'Ahmed Al-Ghamdi', '1000000002', '0500000002', 'Demo Contact', '0500000012', 'CONFIRMED'),
(4, 2, 'Ahmed Al-Ghamdi', '1000000002', '0500000002', 'Demo Contact', '0500000012', 'CONFIRMED');

INSERT INTO alerts (trip_id, alert_type, alert_status, triggered_at) VALUES
(4, 'OVERDUE', 'OPEN', CURRENT_TIMESTAMP);

INSERT INTO notifications (user_id, trip_id, message) VALUES
(1, 2, 'Your recreational permit was approved.'),
(2, 1, 'You have been invited to a diving trip.'),
(2, 2, 'Your recreational trip permit was approved.');
