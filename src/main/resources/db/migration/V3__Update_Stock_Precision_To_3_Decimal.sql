-- Migration to update stock column precision from 2 to 3 decimal places
-- This allows for more precise inventory tracking

-- Update stock column in inventory_items table
ALTER TABLE inventory_items MODIFY COLUMN stock DECIMAL(10,3) NOT NULL;

-- Update low_stock_threshold column in inventory_items table  
ALTER TABLE inventory_items MODIFY COLUMN low_stock_threshold DECIMAL(10,3);

-- Update quantity_deducted column in inventory_transactions table
ALTER TABLE inventory_transactions MODIFY COLUMN quantity_deducted DECIMAL(10,3) NOT NULL;

-- Update stock_before and stock_after columns in inventory_transactions table
ALTER TABLE inventory_transactions MODIFY COLUMN stock_before DECIMAL(10,3);
ALTER TABLE inventory_transactions MODIFY COLUMN stock_after DECIMAL(10,3);
