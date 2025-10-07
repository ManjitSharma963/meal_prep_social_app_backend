-- Clear all data except Users table
-- This script will delete all records from all tables except users, roles, and user_roles

-- Disable foreign key checks temporarily
SET FOREIGN_KEY_CHECKS = 0;

-- Delete from all tables except users and roles
DELETE FROM order_items;
DELETE FROM orders;
DELETE FROM expenses;
DELETE FROM staff;
DELETE FROM inventory_items;
DELETE FROM recipe_tags;
DELETE FROM recipe_steps;
DELETE FROM recipe_ingredients;
DELETE FROM nutrition;
DELETE FROM steps;
DELETE FROM ingredients;
DELETE FROM recipes;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

-- Reset auto-increment counters
ALTER TABLE order_items AUTO_INCREMENT = 1;
ALTER TABLE orders AUTO_INCREMENT = 1;
ALTER TABLE expenses AUTO_INCREMENT = 1;
ALTER TABLE staff AUTO_INCREMENT = 1;
ALTER TABLE inventory_items AUTO_INCREMENT = 1;
ALTER TABLE recipes AUTO_INCREMENT = 1;
ALTER TABLE ingredients AUTO_INCREMENT = 1;
ALTER TABLE steps AUTO_INCREMENT = 1;
ALTER TABLE nutrition AUTO_INCREMENT = 1;

-- Show remaining data
SELECT 'Users count:' as table_name, COUNT(*) as count FROM users
UNION ALL
SELECT 'Roles count:', COUNT(*) FROM roles
UNION ALL
SELECT 'User roles count:', COUNT(*) FROM user_roles;
