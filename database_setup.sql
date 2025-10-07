-- MySQL Database Setup for Meal Prep Social App
-- Run this script in MySQL to create the database and user

-- Create database
CREATE DATABASE IF NOT EXISTS meal_prep_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create user (optional - you can use root user)
CREATE USER IF NOT EXISTS 'mealprep_user'@'localhost' IDENTIFIED BY 'secret';

-- Grant privileges
GRANT ALL PRIVILEGES ON meal_prep_db.* TO 'mealprep_user'@'localhost';
FLUSH PRIVILEGES;

-- Use the database
USE meal_prep_db;

-- Show tables (will be created by Hibernate)
SHOW TABLES;
