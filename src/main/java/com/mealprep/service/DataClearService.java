package com.mealprep.service;

import com.mealprep.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Transactional
public class DataClearService {
    
    private static final Logger logger = LoggerFactory.getLogger(DataClearService.class);
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    @Autowired
    private StaffRepository staffRepository;
    
    @Autowired
    private InventoryItemRepository inventoryItemRepository;
    
    @Autowired
    private RecipeRepository recipeRepository;
    
    @Autowired
    private IngredientRepository ingredientRepository;
    
    @Autowired
    private StepRepository stepRepository;
    
    @Autowired
    private NutritionRepository nutritionRepository;
    
    /**
     * Clear all data except users, roles, and user_roles tables
     * This method will delete all records from business tables
     */
    public void clearAllDataExceptUsers() {
        try {
            logger.info("Starting data cleanup - clearing all data except users...");
            
            // Delete in correct order to respect foreign key constraints
            
            // 1. Delete order items first (references recipes and orders)
            long orderItemsCount = orderItemRepository.count();
            orderItemRepository.deleteAll();
            logger.info("Deleted {} order items", orderItemsCount);
            
            // 2. Delete orders
            long ordersCount = orderRepository.count();
            orderRepository.deleteAll();
            logger.info("Deleted {} orders", ordersCount);
            
            // 3. Delete expenses
            long expensesCount = expenseRepository.count();
            expenseRepository.deleteAll();
            logger.info("Deleted {} expenses", expensesCount);
            
            // 4. Delete staff
            long staffCount = staffRepository.count();
            staffRepository.deleteAll();
            logger.info("Deleted {} staff records", staffCount);
            
            // 5. Delete inventory items
            long inventoryCount = inventoryItemRepository.count();
            inventoryItemRepository.deleteAll();
            logger.info("Deleted {} inventory items", inventoryCount);
            
            // 6. Delete ingredients (references recipes)
            long ingredientsCount = ingredientRepository.count();
            ingredientRepository.deleteAll();
            logger.info("Deleted {} ingredients", ingredientsCount);
            
            // 7. Delete steps (references recipes)
            long stepsCount = stepRepository.count();
            stepRepository.deleteAll();
            logger.info("Deleted {} steps", stepsCount);
            
            // 8. Delete nutrition (references recipes)
            long nutritionCount = nutritionRepository.count();
            nutritionRepository.deleteAll();
            logger.info("Deleted {} nutrition records", nutritionCount);
            
            // 9. Delete recipes last (referenced by order items, ingredients, steps, nutrition)
            long recipesCount = recipeRepository.count();
            recipeRepository.deleteAll();
            logger.info("Deleted {} recipes", recipesCount);
            
            logger.info("Data cleanup completed successfully!");
            
        } catch (Exception e) {
            logger.error("Error during data cleanup: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to clear data: " + e.getMessage());
        }
    }
    
    /**
     * Get data summary - count records in each table
     */
    public String getDataSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("=== DATA SUMMARY ===\n");
        summary.append("Users: ").append("(preserved)\n");
        summary.append("Roles: ").append("(preserved)\n");
        summary.append("Order Items: ").append(orderItemRepository.count()).append("\n");
        summary.append("Orders: ").append(orderRepository.count()).append("\n");
        summary.append("Expenses: ").append(expenseRepository.count()).append("\n");
        summary.append("Staff: ").append(staffRepository.count()).append("\n");
        summary.append("Inventory Items: ").append(inventoryItemRepository.count()).append("\n");
        summary.append("Recipes: ").append(recipeRepository.count()).append("\n");
        summary.append("Ingredients: ").append(ingredientRepository.count()).append("\n");
        summary.append("Steps: ").append(stepRepository.count()).append("\n");
        summary.append("Nutrition: ").append(nutritionRepository.count()).append("\n");
        return summary.toString();
    }
}
