package com.mealprep.service;

import com.mealprep.entity.*;
import com.mealprep.repository.*;
import com.mealprep.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class InventoryDeductionService {

    @Autowired
    private InventoryItemRepository inventoryItemRepository;

    @Autowired
    private InventoryTransactionRepository inventoryTransactionRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private JwtUtils jwtUtils;

    // Get current business ID from JWT token
    private Long getCurrentBusinessId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getCredentials() instanceof String) {
            String token = (String) authentication.getCredentials();
            return jwtUtils.getBusinessIdFromJwtToken(token);
        }
        return null;
    }

    /**
     * Deduct inventory for an order
     * This method calculates the required ingredients based on serving size and
     * deducts from inventory
     */
    public List<InventoryTransaction> deductInventoryForOrder(Order order) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            throw new RuntimeException("Business ID not found in token");
        }

        System.out.println("=== STARTING INVENTORY DEDUCTION FOR ORDER #" + order.getId() + " ===");

        // Check if inventory deduction has already been done for this order
        List<InventoryTransaction> existingTransactions = inventoryTransactionRepository
                .findByOrderIdOrderByTransactionDateDesc(order.getId());
        if (!existingTransactions.isEmpty()) {
            System.out.println("WARNING: Inventory deduction already completed for order #" + order.getId() +
                    ". Found " + existingTransactions.size() + " existing transactions.");
            return existingTransactions;
        }

        List<InventoryTransaction> transactions = new ArrayList<>();

        for (OrderItem orderItem : order.getOrderItems()) {
            Recipe recipe = orderItem.getRecipe();
            Integer servingsOrdered = orderItem.getQuantity();

            // Get recipe ingredients
            List<Ingredient> ingredients = recipe.getIngredients();
            if (ingredients == null || ingredients.isEmpty()) {
                continue; // Skip if no ingredients
            }

            // Calculate per-serving quantities and deduct from inventory
            for (Ingredient ingredient : ingredients) {
                try {
                    /*
                     * InventoryTransaction transaction = deductIngredientForOrder(
                     * order, recipe, ingredient, servingsOrdered, businessId);
                     */
                    InventoryTransaction transaction = deductIngredientForOrderFromInventory(
                            order, recipe, ingredient, servingsOrdered, businessId);
                    if (transaction != null) {
                        transactions.add(transaction);
                    }
                } catch (Exception e) {
                    // Log error but continue with other ingredients
                    System.err.println("Error deducting ingredient " + ingredient.getName() +
                            " for order " + order.getId() + ": " + e.getMessage());
                }
            }
        }

        return transactions;
    }

    /**
     * Deduct a specific ingredient for an order
     */
    /*
     * private InventoryTransaction deductIngredientForOrder(Order order, Recipe
     * recipe,
     * Ingredient ingredient,
     * Integer servingsOrdered,
     * Long businessId) {
     * 
     * // Find matching inventory item by ingredient name
     * Optional<InventoryItem> inventoryItemOpt = inventoryItemRepository
     * .findByNameIgnoreCaseAndBusinessId(ingredient.getName(), businessId);
     * 
     * if (!inventoryItemOpt.isPresent()) {
     * // Try to find by partial name match (case insensitive)
     * List<InventoryItem> allItems =
     * inventoryItemRepository.findByBusinessId(businessId);
     * Optional<InventoryItem> partialMatch = allItems.stream()
     * .filter(item ->
     * item.getName().toLowerCase().contains(ingredient.getName().toLowerCase()) ||
     * ingredient.getName().toLowerCase().contains(item.getName().toLowerCase()))
     * .findFirst();
     * 
     * if (partialMatch.isPresent()) {
     * inventoryItemOpt = partialMatch;
     * System.out.println("Found partial match for ingredient '" +
     * ingredient.getName() +
     * "' with inventory item '" + partialMatch.get().getName() + "'");
     * } else {
     * // Create a transaction record for missing inventory item
     * System.out.println("No inventory item found for ingredient: " +
     * ingredient.getName());
     * return createMissingInventoryTransaction(order, recipe, ingredient,
     * servingsOrdered, businessId);
     * }
     * }
     * 
     * InventoryItem inventoryItem = inventoryItemOpt.get();
     * 
     * // Parse ingredient quantity (assuming it's in format like "500" or "500.5")
     * BigDecimal ingredientQuantity = parseQuantity(ingredient.getQuantity());
     * System.out.println("Parsed quantity for " + ingredient.getName() +
     * " from '" + ingredient.getQuantity() + "' to: " + ingredientQuantity);
     * 
     * if (ingredientQuantity == null ||
     * ingredientQuantity.compareTo(BigDecimal.ZERO) <= 0) {
     * System.out.println(
     * "Skipping ingredient " + ingredient.getName() + " due to invalid quantity: "
     * + ingredientQuantity);
     * return null; // Skip if quantity can't be parsed or is zero
     * }
     * 
     * // Calculate per-serving quantity: ingredient_quantity ÷ serving_capacity
     * BigDecimal perServingQuantity = ingredientQuantity
     * .divide(BigDecimal.valueOf(recipe.getServings()), 4, RoundingMode.HALF_UP);
     * 
     * // Calculate total quantity to deduct: per_serving_quantity ×
     * servings_ordered
     * BigDecimal totalQuantityToDeduct = perServingQuantity
     * .multiply(BigDecimal.valueOf(servingsOrdered))
     * .setScale(2, RoundingMode.HALF_UP);
     * 
     * 
     * if (inventoryItem.getStock().compareTo(totalQuantityToDeduct) < 0) {
     * System.out.println("WARNING: Insufficient stock for " + ingredient.getName()
     * +
     * ". Required: " + totalQuantityToDeduct +
     * ", Available: " + inventoryItem.getStock());
     * // For insufficient stock, deduct what's available and create alert
     * return createInsufficientStockTransaction(order, recipe, ingredient,
     * servingsOrdered, totalQuantityToDeduct,
     * inventoryItem, businessId);
     * }
     * 
     * // Safety check: Don't deduct if calculated amount is zero or negative
     * if (totalQuantityToDeduct.compareTo(BigDecimal.ZERO) <= 0) {
     * System.out.
     * println("SKIPPING: Calculated deduction amount is zero or negative for " +
     * ingredient.getName());
     * return null;
     * }
     * 
     * // Record stock before deduction
     * BigDecimal stockBefore = inventoryItem.getStock();
     * 
     * // Deduct from inventory
     * BigDecimal stockAfter = stockBefore.subtract(totalQuantityToDeduct);
     * inventoryItem.setStock(stockAfter);
     * inventoryItemRepository.save(inventoryItem);
     * 
     * // Check for low stock alert
     * boolean lowStockAlert = false;
     * if (inventoryItem.getLowStockThreshold() != null &&
     * stockAfter.compareTo(inventoryItem.getLowStockThreshold()) <= 0) {
     * lowStockAlert = true;
     * }
     * 
     * // Ensure we have a valid unit
     * String unit = getValidUnit(ingredient.getUnit(), inventoryItem.getUnit());
     * 
     * // Create transaction record
     * InventoryTransaction transaction = new InventoryTransaction(
     * "ORDER_DEDUCTION",
     * recipe.getTitle(),
     * ingredient.getName(),
     * totalQuantityToDeduct,
     * unit,
     * order.getId(),
     * servingsOrdered,
     * recipe.getServings(),
     * perServingQuantity,
     * stockBefore,
     * stockAfter,
     * lowStockAlert,
     * "Automatic deduction for order #" + order.getId());
     * 
     * transaction.setInventoryItem(inventoryItem);
     * Business business = new Business();
     * business.setId(businessId);
     * transaction.setBusiness(business);
     * 
     * return inventoryTransactionRepository.save(transaction);
     * }
     */
    private InventoryTransaction deductIngredientForOrderFromInventory(Order order, Recipe recipe,
            Ingredient ingredient,
            Integer servingsOrdered,
            Long businessId) {

        // Find matching inventory item by ingredient name
        System.out.println("=== INVENTORY MATCHING DEBUG ===");
        System.out.println("Looking for ingredient: '" + ingredient.getName() + "' in business: " + businessId);

                Optional<InventoryItem> inventoryItemOpt = inventoryItemRepository
                .findByNameIgnoreCaseAndBusinessId(ingredient.getName(), businessId);

        if (!inventoryItemOpt.isPresent()) {
            System.out.println("No exact match found, trying partial match...");
            // Try to find by partial name match (case insensitive)
            List<InventoryItem> allItems = inventoryItemRepository.findByBusinessId(businessId);
            System.out.println("Total inventory items in business: " + allItems.size());

            Optional<InventoryItem> partialMatch = allItems.stream()
                    .filter(item -> {
                        boolean matches = item.getName().toLowerCase().contains(ingredient.getName().toLowerCase()) ||
                                ingredient.getName().toLowerCase().contains(item.getName().toLowerCase());
                        if (matches) {
                            System.out.println("Partial match found: '" + item.getName() + "' matches '"
                                    + ingredient.getName() + "'");
                        }
                        return matches;
                    })
                    .findFirst();

            if (partialMatch.isPresent()) {
                inventoryItemOpt = partialMatch;
                System.out.println("Using partial match: '" + partialMatch.get().getName() + "'");
            } else {
                // Create a transaction record for missing inventory item
                System.out.println("No inventory item found for ingredient: " + ingredient.getName());
                System.out.println("Available inventory items:");
                allItems.forEach(item -> System.out.println("  - " + item.getName() + " (" + item.getUnit() + ")"));
                return createMissingInventoryTransaction(order, recipe, ingredient, servingsOrdered, businessId);
            }
        } else {
            System.out.println("Exact match found: '" + inventoryItemOpt.get().getName() + "'");
        }

                    InventoryItem inventoryItem = inventoryItemOpt.get();

        // Parse ingredient quantity
        BigDecimal ingredientQuantity = parseQuantity(ingredient.getQuantity());
        System.out.println("=== INGREDIENT PARSING DEBUG ===");
        System.out.println("Ingredient: " + ingredient.getName());
        System.out.println("Raw quantity: '" + ingredient.getQuantity() + "'");
        System.out.println("Parsed quantity: " + ingredientQuantity);
        System.out.println("Recipe servings: " + recipe.getServings());
        System.out.println("Servings ordered: " + servingsOrdered);

        if (ingredientQuantity == null || ingredientQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Skipping ingredient " + ingredient.getName() +
                    " due to invalid quantity: " + ingredientQuantity);
            return null; // Skip if quantity can't be parsed or is zero
        }

        // Calculate per-serving quantity: ingredient_quantity ÷ serving_capacity
        BigDecimal perServingQuantity = ingredientQuantity
                .divide(BigDecimal.valueOf(recipe.getServings()), 4, RoundingMode.HALF_UP);

        // Calculate total quantity to deduct: per_serving_quantity × servings_ordered
        BigDecimal totalQuantityToDeduct = perServingQuantity
                .multiply(BigDecimal.valueOf(servingsOrdered))
                .setScale(2, RoundingMode.HALF_UP);

        System.out.println("=== CALCULATION DEBUG ===");
        System.out.println("Per serving quantity: " + perServingQuantity);
        System.out.println("Total quantity to deduct: " + totalQuantityToDeduct);

        // CRITICAL: Convert units to match inventory item unit before deducting
        String ingredientUnit = ingredient.getUnit() != null ? ingredient.getUnit().trim().toUpperCase() : "";
        String inventoryUnit = inventoryItem.getUnit() != null ? inventoryItem.getUnit().trim().toUpperCase() : "";

        System.out.println("Unit conversion check - Ingredient unit: '" + ingredientUnit + "', Inventory unit: '"
                + inventoryUnit + "'");

        // Convert totalQuantityToDeduct to match inventory unit
        BigDecimal convertedQuantityToDeduct = convertUnit(
                totalQuantityToDeduct,
                ingredientUnit,
                inventoryUnit,
                ingredient.getName());

        System.out.println("Unit conversion - Original: " + totalQuantityToDeduct + " " + ingredientUnit +
                ", Converted: " + convertedQuantityToDeduct + " " + inventoryUnit);

        // Update totalQuantityToDeduct with converted value
        totalQuantityToDeduct = convertedQuantityToDeduct;

        // IMPORTANT: Keep higher precision for accurate calculations, only scale at the end
        // Don't round here as it causes precision loss in small quantities
        System.out.println("Final quantity to deduct (before scaling): " + totalQuantityToDeduct);

        // Debug logging for oil specifically
        if (ingredient.getName().toLowerCase().contains("oil")) {
            System.out.println("=== OIL DEDUCTION DEBUG ===");
            System.out.println("Oil: " + ingredient.getName());
            System.out.println("Stock before: " + inventoryItem.getStock() + " " + inventoryUnit);
            System.out.println("Quantity to deduct: " + totalQuantityToDeduct + " " + inventoryUnit);
            System.out.println("Stock after will be: " + inventoryItem.getStock().subtract(totalQuantityToDeduct));
        }

        // Check for insufficient stock
        if (inventoryItem.getStock().compareTo(totalQuantityToDeduct) < 0) {
            System.out.println("WARNING: Insufficient stock for " + ingredient.getName() +
                    ". Required: " + totalQuantityToDeduct +
                    ", Available: " + inventoryItem.getStock());
            // For insufficient stock, deduct what's available and create alert
            return createInsufficientStockTransaction(order, recipe, ingredient,
                    servingsOrdered, totalQuantityToDeduct, inventoryItem, businessId);
        }

        // Safety check: Don't deduct if calculated amount is zero or negative
        // But allow very small amounts (like 0.0002 KG) as they are valid after unit conversion
        if (totalQuantityToDeduct.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("SKIPPING: Calculated deduction amount is zero or negative for " +
                    ingredient.getName());
            return null;
        }
        
        // All calculated quantities are meaningful for cooking, no threshold check needed

        // Record stock before deduction
        BigDecimal stockBefore = inventoryItem.getStock();

        // Deduct from inventory with proper scaling
        BigDecimal stockAfter = stockBefore.subtract(totalQuantityToDeduct);
        
        System.out.println("=== DEDUCTION CALCULATION ===");
        System.out.println("Stock before: " + stockBefore);
        System.out.println("Quantity to deduct: " + totalQuantityToDeduct);
        System.out.println("Stock after (before scaling): " + stockAfter);

        // CRITICAL: Validate and scale stockAfter to match database constraints
        stockAfter = validateAndScaleStock(stockAfter);
        
        System.out.println("Stock after (after scaling): " + stockAfter);

        inventoryItem.setStock(stockAfter);

        // Update status based on new stock level
        if (stockAfter.compareTo(BigDecimal.ZERO) <= 0) {
            inventoryItem.setStatus(InventoryStatus.OUT_OF_STOCK);
        } else if (inventoryItem.getLowStockThreshold() != null &&
                stockAfter.compareTo(inventoryItem.getLowStockThreshold()) <= 0) {
            inventoryItem.setStatus(InventoryStatus.LOW_STOCK);
        } else {
            inventoryItem.setStatus(InventoryStatus.IN_STOCK);
        }

        inventoryItemRepository.save(inventoryItem);

        // Check for low stock alert
        boolean lowStockAlert = false;
        if (inventoryItem.getLowStockThreshold() != null &&
                stockAfter.compareTo(inventoryItem.getLowStockThreshold()) <= 0) {
            lowStockAlert = true;
        }

        // Ensure we have a valid unit
        String unit = getValidUnit(ingredient.getUnit(), inventoryItem.getUnit());

        // Create transaction record with original precision
        InventoryTransaction transaction = new InventoryTransaction(
                "ORDER_DEDUCTION",
                recipe.getTitle(),
                ingredient.getName(),
                totalQuantityToDeduct, // Use original precision, not scaled
                unit,
                order.getId(),
                servingsOrdered,
                recipe.getServings(),
                perServingQuantity,
                stockBefore,
                stockAfter, // Use scaled stock for final value
                lowStockAlert,
                "Automatic deduction for order #" + order.getId());

        transaction.setInventoryItem(inventoryItem);
        Business business = new Business();
        business.setId(businessId);
        transaction.setBusiness(business);

        return inventoryTransactionRepository.save(transaction);
    }

    /**
     * Create transaction for missing inventory item
     */
    private InventoryTransaction createMissingInventoryTransaction(Order order, Recipe recipe,
            Ingredient ingredient,
            Integer servingsOrdered,
            Long businessId) {
        // Ensure we have a valid unit
        String unit = getValidUnit(ingredient.getUnit(), "pieces");

        InventoryTransaction transaction = new InventoryTransaction(
                "MISSING_INVENTORY",
                recipe.getTitle(),
                ingredient.getName(),
                BigDecimal.ZERO,
                unit,
                order.getId(),
                servingsOrdered,
                recipe.getServings(),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                true, // Alert for missing inventory
                "Ingredient not found in inventory: " + ingredient.getName());

        Business business = new Business();
        business.setId(businessId);
        transaction.setBusiness(business);

        return inventoryTransactionRepository.save(transaction);
    }

    /**
     * Create transaction for insufficient stock
     */
    private InventoryTransaction createInsufficientStockTransaction(Order order, Recipe recipe,
            Ingredient ingredient,
            Integer servingsOrdered,
            BigDecimal requiredQuantity,
            InventoryItem inventoryItem,
            Long businessId) {
        // Ensure we have a valid unit
        String unit = getValidUnit(ingredient.getUnit(), inventoryItem.getUnit());

        // Record stock before deduction
        BigDecimal stockBefore = inventoryItem.getStock();

        // For insufficient stock, deduct the calculated amount (not all available
        // stock)
        BigDecimal actualDeduction = requiredQuantity.min(stockBefore);
        BigDecimal stockAfter = stockBefore.subtract(actualDeduction);

        // CRITICAL: Validate and scale stockAfter to match database constraints
        stockAfter = validateAndScaleStock(stockAfter);

        System.out.println("INSUFFICIENT STOCK: Deducting " + actualDeduction + " from " + stockBefore +
                " for " + ingredient.getName() + " (required: " + requiredQuantity + ")");

        // Update inventory
        inventoryItem.setStock(stockAfter);
        inventoryItemRepository.save(inventoryItem);

        InventoryTransaction transaction = new InventoryTransaction(
                "INSUFFICIENT_STOCK",
                recipe.getTitle(),
                ingredient.getName(),
                actualDeduction, // Deduct the calculated amount
                unit,
                order.getId(),
                servingsOrdered,
                recipe.getServings(),
                BigDecimal.ZERO,
                stockBefore,
                stockAfter,
                true, // Alert for insufficient stock
                "Insufficient stock. Required: " + requiredQuantity +
                        ", Available: " + stockBefore + ", Deducted: " + actualDeduction);

        transaction.setInventoryItem(inventoryItem);
        Business business = new Business();
        business.setId(businessId);
        transaction.setBusiness(business);

        return inventoryTransactionRepository.save(transaction);
    }

    /**
     * Parse ingredient quantity string to BigDecimal
     */
    private BigDecimal parseQuantity(String quantityStr) {
        if (quantityStr == null || quantityStr.trim().isEmpty()) {
            System.out.println("Warning: Empty quantity for ingredient");
            return BigDecimal.ZERO;
        }

        try {
            // Handle fractions like "1/2", "1/4", etc.
            if (quantityStr.contains("/")) {
                String[] parts = quantityStr.split("/");
                if (parts.length == 2) {
                    BigDecimal numerator = new BigDecimal(parts[0].trim());
                    BigDecimal denominator = new BigDecimal(parts[1].trim());
                    return numerator.divide(denominator, 4, RoundingMode.HALF_UP);
                }
            }

            // Remove any non-numeric characters except decimal point and spaces
            String cleanQuantity = quantityStr.replaceAll("[^0-9.\\s]", "").trim();
            if (cleanQuantity.isEmpty()) {
                System.out.println("Warning: No numeric value found in quantity: " + quantityStr);
                return BigDecimal.ZERO;
            }

            // Handle multiple numbers (take the first one)
            String[] numbers = cleanQuantity.split("\\s+");
            String firstNumber = numbers[0];

            return new BigDecimal(firstNumber);
        } catch (NumberFormatException e) {
            System.out.println("Warning: Could not parse quantity '" + quantityStr + "': " + e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    /**
     * Get a valid unit string, ensuring it's not null or blank
     */
    private String getValidUnit(String ingredientUnit, String inventoryUnit) {
        if (ingredientUnit != null && !ingredientUnit.trim().isEmpty()) {
            return ingredientUnit.trim();
        }
        if (inventoryUnit != null && !inventoryUnit.trim().isEmpty()) {
            return inventoryUnit.trim();
        }
        return "pieces"; // Default fallback
    }

    /**
     * Get inventory transactions for an order
     */
    public List<InventoryTransaction> getTransactionsForOrder(Long orderId) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            return new ArrayList<>();
        }
        return inventoryTransactionRepository.findTransactionsForOrder(orderId, businessId);
    }

    /**
     * Get low stock alerts
     */
    public List<InventoryTransaction> getLowStockAlerts() {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            return new ArrayList<>();
        }
        return inventoryTransactionRepository
                .findByBusinessIdAndLowStockAlertTrueOrderByTransactionDateDesc(businessId);
    }

    /**
     * Get recent inventory transactions
     */
    public List<InventoryTransaction> getRecentTransactions() {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            return new ArrayList<>();
        }
        return inventoryTransactionRepository.findRecentTransactions(businessId);
    }

    /**
     * Validate and scale stock value to match database constraints
     * Ensures stock has at most 6 integer digits and 3 decimal places
     */
    private BigDecimal validateAndScaleStock(BigDecimal stock) {
        if (stock == null) {
            return BigDecimal.ZERO;
        }

        // Round to 3 decimal places for better precision
        stock = stock.setScale(3, RoundingMode.HALF_UP);

        // Check if result exceeds 999999.999 (max allowed value with 3 decimals)
        BigDecimal maxStock = new BigDecimal("999999.999");
        if (stock.compareTo(maxStock) > 0) {
            System.out.println("WARNING: Stock value exceeds maximum allowed (999999.999). Setting to maximum.");
            return maxStock;
        }

        // Check if result has more than 6 integer digits (before decimal point)
        String stockString = stock.toPlainString();
        String[] parts = stockString.split("\\.");
        if (parts.length > 0 && parts[0].length() > 6) {
            System.out.println("WARNING: Stock value has more than 6 integer digits. Truncating...");
            // Truncate to 6 digits and add ".000"
            String truncatedInt = parts[0].substring(0, 6);
            return new BigDecimal(truncatedInt + ".000");
        }

        return stock;
    }

    /**
     * Convert units to match inventory item unit
     * Handles common conversions like: G↔KG, ML↔L, etc.
     */
    private BigDecimal convertUnit(BigDecimal quantity, String fromUnit, String toUnit, String itemName) {
        // If units already match, return as is
        if (fromUnit.equals(toUnit)) {
            return quantity;
        }

        // Remove spaces and convert to uppercase for comparison
        fromUnit = fromUnit.replace(" ", "").toUpperCase();
        toUnit = toUnit.replace(" ", "").toUpperCase();

        System.out.println("=== UNIT CONVERSION DEBUG ===");
        System.out.println("Converting: " + quantity + " from '" + fromUnit + "' to '" + toUnit + "' for " + itemName);
        System.out.println("Units comparison - fromUnit equals toUnit: " + fromUnit.equals(toUnit));

        // Weight conversions (G ↔ KG)
        if (fromUnit.equalsIgnoreCase("G") && toUnit.equalsIgnoreCase("KG")) {
            return quantity.divide(BigDecimal.valueOf(1000), 4, RoundingMode.HALF_UP);
        }
        if (fromUnit.equalsIgnoreCase("KG") && toUnit.equalsIgnoreCase("G")) {
            return quantity.multiply(BigDecimal.valueOf(1000));
        }

        // Volume conversions (ML ↔ L)
        if (fromUnit.equalsIgnoreCase("ML") && toUnit.equalsIgnoreCase("L")) {
            return quantity.divide(BigDecimal.valueOf(1000), 4, RoundingMode.HALF_UP);
        }
        if (fromUnit.equalsIgnoreCase("L") && toUnit.equalsIgnoreCase("ML")) {
            return quantity.multiply(BigDecimal.valueOf(1000));
        }

        // Handle similar units (G ↔ GRAMS, KG ↔ KILOGRAMS, etc.)
        if ((fromUnit.equalsIgnoreCase("G") || fromUnit.equalsIgnoreCase("GRAMS") || fromUnit.equalsIgnoreCase("GRAM"))
                &&
                (toUnit.equalsIgnoreCase("KG") || toUnit.equalsIgnoreCase("KILOGRAMS")
                        || toUnit.equalsIgnoreCase("KILOGRAM") || toUnit.equalsIgnoreCase("KILO"))) {
            return quantity.divide(BigDecimal.valueOf(1000), 4, RoundingMode.HALF_UP);
        }
        if ((fromUnit.equalsIgnoreCase("KG") || fromUnit.equalsIgnoreCase("KILOGRAMS")
                || fromUnit.equalsIgnoreCase("KILOGRAM") || fromUnit.equalsIgnoreCase("KILO")) &&
                (toUnit.equalsIgnoreCase("G") || toUnit.equalsIgnoreCase("GRAMS") || toUnit.equalsIgnoreCase("GRAM"))) {
            return quantity.multiply(BigDecimal.valueOf(1000));
        }

        if ((fromUnit.equalsIgnoreCase("ML") || fromUnit.equalsIgnoreCase("MILLILITERS")
                || fromUnit.equalsIgnoreCase("MILLILITER")) &&
                (toUnit.equalsIgnoreCase("L") || toUnit.equalsIgnoreCase("LITERS") || toUnit.equalsIgnoreCase("LITER")
                        || toUnit.equalsIgnoreCase("LITRE"))) {
            return quantity.divide(BigDecimal.valueOf(1000), 4, RoundingMode.HALF_UP);
        }
        if ((fromUnit.equalsIgnoreCase("L") || fromUnit.equalsIgnoreCase("LITERS") || fromUnit.equalsIgnoreCase("LITER")
                || fromUnit.equalsIgnoreCase("LITRE")) &&
                (toUnit.equalsIgnoreCase("ML") || toUnit.equalsIgnoreCase("MILLILITERS")
                        || toUnit.equalsIgnoreCase("MILLILITER"))) {
            return quantity.multiply(BigDecimal.valueOf(1000));
        }

        // Handle common oil/fluid units (Tablespoon, Teaspoon, Cup, etc.)
        // These are typically converted to smaller units when inventory has ML/L
        if (fromUnit.startsWith("TSP") && toUnit.equalsIgnoreCase("ML")) {
            return quantity.multiply(BigDecimal.valueOf(5)); // 1 tsp = 5ml
        }
        if (fromUnit.startsWith("TBSP") && toUnit.equalsIgnoreCase("ML")) {
            return quantity.multiply(BigDecimal.valueOf(15)); // 1 tbsp = 15ml
        }
        if (fromUnit.startsWith("CU") && toUnit.equalsIgnoreCase("ML")) {
            return quantity.multiply(BigDecimal.valueOf(250)); // 1 cup = 250ml (approx)
        }

        // If no conversion found and units don't match, log warning
        System.out.println("WARNING: Unit conversion not found from '" + fromUnit + "' to '" + toUnit +
                "' for " + itemName + ". Using original quantity.");
        System.out.println("You may need to manually adjust units. Recipe requires: " + quantity + " " + fromUnit +
                ", but inventory has: " + toUnit);

        return quantity; // Return original if no conversion found
    }
}
