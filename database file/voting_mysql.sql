-- ============================================================
--  MySQL Database Schema for Online Voting System
--  Database : voting
-- ============================================================

-- Step 1: Create the database
CREATE DATABASE IF NOT EXISTS voting;
USE voting;

-- Step 2: Voter table (registration info + one-vote enforcement)
CREATE TABLE IF NOT EXISTS Voter (
    voter_id      VARCHAR(20)  NOT NULL PRIMARY KEY,
    password      VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL,
    phone         VARCHAR(15),
    address       VARCHAR(255),
    dob           VARCHAR(20),
    nationality   VARCHAR(50),
    has_voted     TINYINT      NOT NULL DEFAULT 0
);

-- Step 3: Voting Panels table (stores each election/poll)
CREATE TABLE IF NOT EXISTS votingPanel (
    voting_panel_id   INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    panel_Name        VARCHAR(100) NOT NULL,
    panel_Dsc         VARCHAR(255)
);

-- Step 4: Candidates table (stores candidates per panel)
CREATE TABLE IF NOT EXISTS Candidate (
    candidate_id    INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_Name  VARCHAR(100) NOT NULL,
    candidate_Dsc   VARCHAR(255)
);

-- Step 5: Result table (live vote counts — updated on each vote)
CREATE TABLE IF NOT EXISTS Result (
    result_id       INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_Name  VARCHAR(100) NOT NULL,
    panel_Name      VARCHAR(100),
    vote_count      INT          DEFAULT 0
);

-- Step 6: Admin table (hidden — only known to the system administrator)
CREATE TABLE IF NOT EXISTS Admin (
    admin_id   VARCHAR(30)  NOT NULL PRIMARY KEY,
    password   VARCHAR(100) NOT NULL,
    full_name  VARCHAR(100) NOT NULL DEFAULT 'System Administrator'
);

-- ============================================================
-- Seed Data
-- ============================================================

-- Default voting panel
INSERT INTO votingPanel (panel_Name, panel_Dsc) VALUES
    ('Election Commission of India', 'Vote for your preferred political party');

-- Default candidates
INSERT INTO Candidate (candidate_Name, candidate_Dsc) VALUES
    ('BJP',      'Bharatiya Janata Party'),
    ('Congress', 'Indian National Congress'),
    ('Shivsena', 'Shiv Sena Party'),
    ('BSP',      'Bahujan Samaj Party'),
    ('Others',   'Other registered parties');

-- Default result rows (one per candidate)
INSERT INTO Result (candidate_Name, panel_Name, vote_count) VALUES
    ('BJP',      'Election Commission of India', 0),
    ('Congress', 'Election Commission of India', 0),
    ('Shivsena', 'Election Commission of India', 0),
    ('BSP',      'Election Commission of India', 0),
    ('Others',   'Election Commission of India', 0);

-- Default admin account (change password after first login!)
-- Admin ID : ADMIN2026
-- Password : admin@123
INSERT INTO Admin (admin_id, password, full_name) VALUES
    ('ADMIN2026', 'admin@123', 'System Administrator');
