-- Check inventory items with their units
SELECT id, name, product_id, stock, unit, status, business_id 
FROM inventory_items 
ORDER BY name;

-- Check ingredients with their units
SELECT i.id, i.name, i.quantity, i.unit, r.title as recipe_name
FROM ingredients i
JOIN recipes r ON i.recipe_id = r.id
ORDER BY i.name, r.title;

-- Find potential unit mismatches between ingredients and inventory
SELECT 
    DISTINCT i.name as ingredient_name,
    i.unit as ingredient_unit,
    inv.unit as inventory_unit,
    CASE 
        WHEN i.unit != inv.unit THEN 'UNIT MISMATCH'
        ELSE 'MATCH'
    END as status
FROM ingredients i
LEFT JOIN inventory_items inv ON LOWER(i.name) = LOWER(inv.name)
WHERE inv.id IS NOT NULL
AND (i.unit IS NULL OR inv.unit IS NULL OR UPPER(TRIM(i.unit)) != UPPER(TRIM(inv.unit)));

