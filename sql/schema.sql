-- Blockchain Trust Management Database Schema
-- Run this script in MySQL to set up the database

CREATE DATABASE IF NOT EXISTS block_chain;
USE block_chain;

-- Drop table if exists for fresh setup
DROP TABLE IF EXISTS register;

-- User registration table
CREATE TABLE register (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    uname VARCHAR(50) UNIQUE NOT NULL,
    pass VARCHAR(255) NOT NULL,
    skey VARCHAR(100) NOT NULL,
    s INT DEFAULT 0 COMMENT 'Status: 0=inactive, 1=active'
);

-- Insert sample users (optional)
INSERT INTO register (name, uname, pass, skey, s) VALUES 
('Node User 1', 'node1', 'pass1', 'key1', 0),
('Node User 2', 'node2', 'pass2', 'key2', 0),
('Node User 3', 'node3', 'pass3', 'key3', 0),
('Node User 4', 'node4', 'pass4', 'key4', 0);
