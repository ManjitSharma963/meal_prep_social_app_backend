-- Check oil inventory items
SELECT id, name, product_id, stock, unit, type, status 
FROM inventory_items 
WHERE LOWER(name) LIKE '%oil%'
ORDER BY name;

-- Check oil ingredients in recipes
SELECT i.id, i.name, i.quantity, i.unit, r.title as recipe_name, r.servings
FROM ingredients i
JOIN recipes r ON i.recipe_id = r.id
WHERE LOWER(i.name) LIKE '%oil%'
ORDER BY i.name, r.title;

-- Check recent oil transactions
SELECT id, transaction_type, recipe_name, ingredient_name, quantity_deducted, unit, 
       servings_ordered, stock_before, stock_after, transaction_date
FROM inventory_transactions
WHERE LOWER(ingredient_name) LIKE '%oil%'
ORDER BY transaction_date DESC
LIMIT 20;

