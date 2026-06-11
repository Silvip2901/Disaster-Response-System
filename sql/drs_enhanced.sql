-- ============================================================
-- DRS-Enhanced database script (MySQL 8.0)
--
-- NOTE: The application creates this database, all tables,
-- and the seed data programmatically on first server start
-- (see drs.server.DatabaseManager). This script is provided
-- so the schema can also be created manually if required.
--
-- Passwords are stored as salted SHA-256 hashes and the
-- reporter phone/email columns hold AES encrypted values,
-- so user and report rows seeded by this script use
-- placeholder values. Start the server with empty tables to
-- get correctly hashed and encrypted seed data.
-- ============================================================

CREATE DATABASE IF NOT EXISTS drs_enhanced;
USE drs_enhanced;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    salt VARCHAR(32) NOT NULL,
    full_name VARCHAR(100),
    email VARCHAR(100),
    role VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS reports (
    report_id INT AUTO_INCREMENT PRIMARY KEY,
    reporter_name VARCHAR(100),
    reporter_phone VARCHAR(255),
    reporter_email VARCHAR(255),
    disaster_type VARCHAR(30) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    address VARCHAR(150),
    city VARCHAR(80),
    state VARCHAR(40),
    zip_code VARCHAR(15),
    latitude DOUBLE,
    longitude DOUBLE,
    description TEXT,
    affected_people INT,
    injuries BOOLEAN,
    infra_damage BOOLEAN,
    reported_at DATETIME,
    last_updated DATETIME,
    assessment_notes TEXT
) AUTO_INCREMENT = 1001;

CREATE TABLE IF NOT EXISTS report_departments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    report_id INT NOT NULL,
    department VARCHAR(30) NOT NULL,
    UNIQUE KEY uq_report_dept (report_id, department),
    FOREIGN KEY (report_id) REFERENCES reports(report_id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS departments (
    dept_id INT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(30) NOT NULL UNIQUE,
    contact_person VARCHAR(100),
    contact_phone VARCHAR(30),
    contact_email VARCHAR(100),
    available BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS response_teams (
    team_id INT AUTO_INCREMENT PRIMARY KEY,
    team_name VARCHAR(100) NOT NULL,
    report_id INT,
    team_leader VARCHAR(100),
    status VARCHAR(30)
);

CREATE TABLE IF NOT EXISTS shelters (
    shelter_id INT AUTO_INCREMENT PRIMARY KEY,
    shelter_name VARCHAR(100) NOT NULL,
    address VARCHAR(150),
    city VARCHAR(80),
    capacity INT NOT NULL,
    occupancy INT DEFAULT 0,
    status VARCHAR(10) NOT NULL,
    created_at DATETIME
);

CREATE TABLE IF NOT EXISTS resource_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    report_id INT NOT NULL,
    resource_type VARCHAR(30) NOT NULL,
    quantity INT NOT NULL,
    status VARCHAR(15) NOT NULL,
    requested_by VARCHAR(50),
    requested_at DATETIME,
    FOREIGN KEY (report_id) REFERENCES reports(report_id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS audit_log (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    log_time DATETIME NOT NULL,
    category VARCHAR(20) NOT NULL,
    username VARCHAR(50),
    message TEXT
);

-- Departments (same data the server seeds programmatically)
INSERT IGNORE INTO departments
    (type, contact_person, contact_phone, contact_email, available)
VALUES
    ('FIRE_AND_EMERGENCY', 'Chief R. Burns', '555-0101', 'fire@drs.gov', TRUE),
    ('HOSPITAL', 'Dr. S. Patel', '555-0102', 'hospital@drs.gov', TRUE),
    ('ELECTRICITY', 'Eng. T. Watts', '555-0103', 'power@drs.gov', TRUE),
    ('TRANSPORTATION', 'Dir. M. Roads', '555-0104', 'transport@drs.gov', TRUE),
    ('WASTE_MANAGEMENT', 'Mgr. W. Green', '555-0105', 'waste@drs.gov', TRUE),
    ('WATER_SUPPLY', 'Eng. A. Flow', '555-0106', 'water@drs.gov', TRUE),
    ('SCHOOLS', 'Supt. L. Teach', '555-0107', 'schools@drs.gov', TRUE),
    ('LAW_ENFORCEMENT', 'Sheriff J. Law', '555-0108', 'police@drs.gov', TRUE),
    ('SEARCH_AND_RESCUE', 'Capt. K. Brave', '555-0109', 'sar@drs.gov', TRUE),
    ('PUBLIC_HEALTH', 'Dr. H. Care', '555-0110', 'health@drs.gov', TRUE);

-- Shelters (same data the server seeds programmatically)
INSERT IGNORE INTO shelters
    (shelter_id, shelter_name, address, city, capacity, occupancy, status, created_at)
VALUES
    (1, 'Miami Convention Centre', '1901 Convention Center Dr', 'Miami', 500, 0, 'OPEN', NOW()),
    (2, 'Houston Community Hall', '820 Main Street', 'Houston', 250, 0, 'OPEN', NOW());
