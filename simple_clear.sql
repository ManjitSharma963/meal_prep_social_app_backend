USE meal_prep_db;

SET FOREIGN_KEY_CHECKS = 0;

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

ALTER TABLE order_items AUTO_INCREMENT = 1;
ALTER TABLE orders AUTO_INCREMENT = 1;
ALTER TABLE expenses AUTO_INCREMENT = 1;
ALTER TABLE staff AUTO_INCREMENT = 1;
ALTER TABLE inventory_items AUTO_INCREMENT = 1;
ALTER TABLE recipes AUTO_INCREMENT = 1;
ALTER TABLE ingredients AUTO_INCREMENT = 1;
ALTER TABLE steps AUTO_INCREMENT = 1;
ALTER TABLE nutrition AUTO_INCREMENT = 1;

SET FOREIGN_KEY_CHECKS = 1;

SELECT 'Data cleared successfully!' as status;
