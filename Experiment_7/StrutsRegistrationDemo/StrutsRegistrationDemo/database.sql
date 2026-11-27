-- =====================================================================
-- Experiment 7 : Struts 2 Web Application with Database Integration
-- Run this script once in MySQL Workbench / MySQL command line / phpMyAdmin
-- =====================================================================

CREATE DATABASE IF NOT EXISTS strutsdb;
USE strutsdb;

CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    dob         DATE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Demo user (plain-text password, for learning only)
INSERT IGNORE INTO users (username, email, password, dob)
VALUES ('admin', 'admin@example.com', 'admin123', '1990-01-01');

-- Check the data
SELECT * FROM users;
