-- Fix business_id column to be nullable
USE meal_prep_db;

-- Make business_id column nullable
ALTER TABLE users MODIFY COLUMN business_id BIGINT NULL;

-- Also make it nullable in recipes table if it exists
ALTER TABLE recipes MODIFY COLUMN business_id BIGINT NULL;
