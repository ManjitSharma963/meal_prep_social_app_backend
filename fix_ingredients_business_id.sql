-- Fix ingredients business_id
-- This script assigns existing ingredients to the first available business

USE meal_prep_db;

-- First, let's see what we have
SELECT 'Current ingredients with business_id:' as info;
SELECT id, name, quantity, unit, business_id FROM ingredients LIMIT 10;

-- Get the first business ID
SET @first_business_id = (SELECT id FROM businesses ORDER BY id LIMIT 1);
SELECT CONCAT('First business ID: ', @first_business_id) as info;

-- Update ingredients that don't have a business_id
UPDATE ingredients 
SET business_id = @first_business_id 
WHERE business_id IS NULL;

-- Show the results
SELECT 'Updated ingredients:' as info;
SELECT id, name, quantity, unit, business_id FROM ingredients LIMIT 10;

-- Count ingredients by business
SELECT 'Ingredients count by business:' as info;
SELECT business_id, COUNT(*) as ingredient_count 
FROM ingredients 
GROUP BY business_id;
