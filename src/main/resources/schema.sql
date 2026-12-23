CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    national_id VARCHAR(10) NOT NULL UNIQUE,
    password_hash VARCHAR(60) NOT NULL,
    role VARCHAR(15) NOT NULL CHECK (role IN ('OWNER', 'PASSENGER', 'OFFICER')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS boats (
    boat_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    boat_name VARCHAR(80) NOT NULL,
    registration_no VARCHAR(30) NOT NULL UNIQUE,
    capacity INT NOT NULL CHECK (capacity > 0),
    boat_type VARCHAR(50) NOT NULL,
    status VARCHAR(15) NOT NULL CHECK (status IN ('ACTIVE', 'INACTIVE', 'MAINTENANCE')),
    FOREIGN KEY (owner_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS trip_permits (
    trip_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    boat_id BIGINT NOT NULL,
    reviewed_by BIGINT,
    trip_type VARCHAR(15) NOT NULL CHECK (trip_type IN ('FISHING', 'DIVING', 'RECREATIONAL')),
    departure_port VARCHAR(100) NOT NULL,
    departure_time TIMESTAMP NOT NULL,
    expected_return_time TIMESTAMP NOT NULL,
    actual_return_time TIMESTAMP,
    permit_status VARCHAR(15) NOT NULL CHECK (permit_status IN ('PENDING', 'APPROVED', 'REJECTED', 'ACTIVE', 'COMPLETED', 'OVERDUE')),
    review_reason VARCHAR(1000),
    last_lat DOUBLE CHECK (last_lat BETWEEN -90 AND 90),
    last_lng DOUBLE CHECK (last_lng BETWEEN -180 AND 180),
    gps_updated_at TIMESTAMP,
    FOREIGN KEY (boat_id) REFERENCES boats(boat_id),
    FOREIGN KEY (reviewed_by) REFERENCES users(user_id),
    CHECK (expected_return_time > departure_time),
    CHECK (permit_status <> 'REJECTED' OR (review_reason IS NOT NULL AND CHAR_LENGTH(TRIM(review_reason)) > 0))
);

CREATE TABLE IF NOT EXISTS trip_passengers (
    manifest_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    passenger_id BIGINT,
    passenger_name VARCHAR(100) NOT NULL,
    national_id VARCHAR(10) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    emergency_contact_name VARCHAR(100) NOT NULL,
    emergency_contact_phone VARCHAR(20) NOT NULL,
    confirmation_status VARCHAR(15) NOT NULL CHECK (confirmation_status IN ('PENDING', 'CONFIRMED', 'DECLINED')),
    FOREIGN KEY (trip_id) REFERENCES trip_permits(trip_id),
    FOREIGN KEY (passenger_id) REFERENCES users(user_id),
    UNIQUE (trip_id, national_id)
);

CREATE TABLE IF NOT EXISTS alerts (
    alert_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    resolved_by BIGINT,
    acknowledged_by BIGINT,
    alert_type VARCHAR(15) NOT NULL CHECK (alert_type IN ('OVERDUE', 'SOS')),
    alert_status VARCHAR(15) NOT NULL CHECK (alert_status IN ('OPEN', 'ACKNOWLEDGED', 'RESOLVED')),
    triggered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    acknowledged_at TIMESTAMP,
    resolved_at TIMESTAMP,
    notes VARCHAR(1000),
    FOREIGN KEY (trip_id) REFERENCES trip_permits(trip_id),
    FOREIGN KEY (resolved_by) REFERENCES users(user_id),
    FOREIGN KEY (acknowledged_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    trip_id BIGINT NOT NULL,
    message VARCHAR(500) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (trip_id) REFERENCES trip_permits(trip_id)
);

CREATE INDEX idx_boats_owner ON boats(owner_id);
CREATE INDEX idx_permits_status_return ON trip_permits(permit_status, expected_return_time);
CREATE INDEX idx_permits_boat ON trip_permits(boat_id);
CREATE INDEX idx_manifest_passenger ON trip_passengers(passenger_id);
CREATE INDEX idx_alerts_status_trip ON alerts(alert_status, trip_id);
CREATE INDEX idx_notifications_user_read ON notifications(user_id, is_read);
