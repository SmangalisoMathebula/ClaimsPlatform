-- Claims Platform: database schema
-- Run this once on a fresh MySQL 8 server. It is safe to run again,
-- because every statement checks whether the object already exists.

CREATE DATABASE IF NOT EXISTS claimsdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE claimsdb;


-- Users: customers, assessors and admins
-- Public registration always creates CUSTOMER accounts. ADMIN and
-- ASSESSOR roles are assigned with SQL (see the bottom of this file).

CREATE TABLE IF NOT EXISTS users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,              -- BCrypt hash, never the plain password
    role          ENUM('CUSTOMER','ASSESSOR','ADMIN') NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- Policies: what a customer is insured for

CREATE TABLE IF NOT EXISTS policies (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    policy_number VARCHAR(30) NOT NULL UNIQUE,
    customer_id   INT NOT NULL,
    policy_type   ENUM('MOTOR','HOME','HEALTH') NOT NULL,
    cover_amount  DECIMAL(12,2) NOT NULL,             -- the most that can be claimed
    excess        DECIMAL(10,2) NOT NULL DEFAULT 0,
    start_date    DATE NOT NULL,
    end_date      DATE NOT NULL,
    status        ENUM('ACTIVE','LAPSED','CANCELLED') NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (customer_id) REFERENCES users(id)
) ENGINE=InnoDB;


-- Claims
-- Workflow: SUBMITTED -> UNDER_REVIEW -> APPROVED or REJECTED
-- (PAID is reserved for a future payment step.)

CREATE TABLE IF NOT EXISTS claims (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    claim_number    VARCHAR(30) NOT NULL UNIQUE,      -- e.g. CLM-000001
    policy_id       INT NOT NULL,
    incident_date   DATE NOT NULL,
    description     TEXT NOT NULL,
    amount_claimed  DECIMAL(12,2) NOT NULL,
    status          ENUM('SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','PAID')
                    NOT NULL DEFAULT 'SUBMITTED',
    assessor_id     INT NULL,                         -- set when the admin assigns the claim
    approved_amount DECIMAL(12,2) NULL,               -- set only when approved
    decision_note   VARCHAR(500) NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (policy_id)   REFERENCES policies(id),
    FOREIGN KEY (assessor_id) REFERENCES users(id),
    INDEX idx_claims_status_assessor (status, assessor_id)   -- speeds up the work queues
) ENGINE=InnoDB;


-- Claim history: an audit trail of every status change

CREATE TABLE IF NOT EXISTS claim_history (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    claim_id    INT NOT NULL,
    old_status  VARCHAR(20) NULL,                     -- NULL for the first entry
    new_status  VARCHAR(20) NOT NULL,
    changed_by  INT NOT NULL,
    note        VARCHAR(500) NULL,
    changed_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (claim_id)   REFERENCES claims(id),
    FOREIGN KEY (changed_by) REFERENCES users(id)
) ENGINE=InnoDB;

-- ===============================================================
-- SETUP HELP (commented out: edit the emails, then run what you need)
-- ===============================================================

-- 1. Register the accounts on the website first, then promote them:
--
-- UPDATE users SET role = 'ADMIN'    WHERE email = 'your-admin@example.com';
-- UPDATE users SET role = 'ASSESSOR' WHERE email = 'your-assessor@example.com';

-- 2. Give a registered customer some sample policies
--    (use the customer's real email; if it does not match, nothing is inserted):
--
-- INSERT INTO policies (policy_number, customer_id, policy_type, cover_amount, excess, start_date, end_date, status)
-- SELECT 'POL-1001', id, 'MOTOR', 150000.00, 2500.00, '2026-01-01', '2026-12-31', 'ACTIVE'
-- FROM users WHERE email = 'your-customer@example.com';
--
-- INSERT INTO policies (policy_number, customer_id, policy_type, cover_amount, excess, start_date, end_date, status)
-- SELECT 'POL-1002', id, 'HOME', 800000.00, 5000.00, '2026-03-01', '2027-02-28', 'ACTIVE'
-- FROM users WHERE email = 'your-customer@example.com';
--
-- INSERT INTO policies (policy_number, customer_id, policy_type, cover_amount, excess, start_date, end_date, status)
-- SELECT 'POL-0950', id, 'HEALTH', 50000.00, 1000.00, '2025-01-01', '2025-12-31', 'LAPSED'
-- FROM users WHERE email = 'your-customer@example.com';
