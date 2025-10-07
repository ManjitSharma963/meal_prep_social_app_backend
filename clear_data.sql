USE meal_prep_db;

-- Show current data counts
SELECT 'BEFORE CLEARING:' as status;
SELECT 'Users' as table_name, COUNT(*) as count FROM users
UNION ALL SELECT 'Orders', COUNT(*) FROM orders
UNION ALL SELECT 'Recipes', COUNT(*) FROM recipes
UNION ALL SELECT 'Expenses', COUNT(*) FROM expenses
UNION ALL SELECT 'Staff', COUNT(*) FROM staff
UNION ALL SELECT 'Inventory', COUNT(*) FROM inventory_items
UNION ALL SELECT 'Order Items', COUNT(*) FROM order_items;

-- Disable foreign key checks
SET FOREIGN_KEY_CHECKS = 0;

-- Clear all data except users, roles, user_roles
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

-- Show data counts after clearing
SELECT 'AFTER CLEARING:' as status;
SELECT 'Users' as table_name, COUNT(*) as count FROM users
UNION ALL SELECT 'Orders', COUNT(*) FROM orders
UNION ALL SELECT 'Recipes', COUNT(*) FROM recipes
UNION ALL SELECT 'Expenses', COUNT(*) FROM expenses
UNION ALL SELECT 'Staff', COUNT(*) FROM staff
UNION ALL SELECT 'Inventory', COUNT(*) FROM inventory_items
UNION ALL SELECT 'Order Items', COUNT(*) FROM order_items;
