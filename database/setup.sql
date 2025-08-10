-- Memoria Database Setup Script
-- Run this script in your MySQL database (via XAMPP phpMyAdmin or command line)

-- Create the database
CREATE DATABASE IF NOT EXISTS memoria_db;
USE memoria_db;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create entries table
CREATE TABLE IF NOT EXISTS entries (
    entry_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    encrypted_content TEXT,
    photo_path VARCHAR(500),
    tags VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX idx_user_entries ON entries(user_id);
CREATE INDEX idx_entry_created ON entries(created_at);
CREATE INDEX idx_entry_modified ON entries(modified_at);

-- Insert sample data (optional)
-- INSERT INTO users (username, email, password_hash) VALUES 
-- ('demo_user', 'demo@example.com', 'hashed_password_here');

COMMIT;
