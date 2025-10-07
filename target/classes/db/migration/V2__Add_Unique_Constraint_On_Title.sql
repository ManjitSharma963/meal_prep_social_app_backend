-- Add unique constraint on recipe title to prevent duplicates
-- This will be applied when the application starts with hibernate.ddl-auto=update

-- First, remove any existing duplicates (keep the latest one)
DELETE r1 FROM recipes r1
INNER JOIN recipes r2 
WHERE r1.id < r2.id 
AND r1.title = r2.title;

-- Add unique constraint
ALTER TABLE recipes ADD CONSTRAINT UK_recipe_title UNIQUE (title);
