package com.mealprep.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DataClearUtil implements CommandLineRunner {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (args.length > 0 && "clear-data".equals(args[0])) {
            System.out.println("🗑️ Starting data clearing process...");
            
            try {
                // Disable foreign key checks
                entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 0").executeUpdate();
                
                // Clear all data except users, roles, user_roles
                int orderItemsDeleted = entityManager.createNativeQuery("DELETE FROM order_items").executeUpdate();
                System.out.println("✅ Deleted " + orderItemsDeleted + " order items");
                
                int ordersDeleted = entityManager.createNativeQuery("DELETE FROM orders").executeUpdate();
                System.out.println("✅ Deleted " + ordersDeleted + " orders");
                
                int expensesDeleted = entityManager.createNativeQuery("DELETE FROM expenses").executeUpdate();
                System.out.println("✅ Deleted " + expensesDeleted + " expenses");
                
                int staffDeleted = entityManager.createNativeQuery("DELETE FROM staff").executeUpdate();
                System.out.println("✅ Deleted " + staffDeleted + " staff records");
                
                int inventoryDeleted = entityManager.createNativeQuery("DELETE FROM inventory_items").executeUpdate();
                System.out.println("✅ Deleted " + inventoryDeleted + " inventory items");
                
                int recipeTagsDeleted = entityManager.createNativeQuery("DELETE FROM recipe_tags").executeUpdate();
                System.out.println("✅ Deleted " + recipeTagsDeleted + " recipe tags");
                
                int recipeStepsDeleted = entityManager.createNativeQuery("DELETE FROM recipe_steps").executeUpdate();
                System.out.println("✅ Deleted " + recipeStepsDeleted + " recipe steps");
                
                int recipeIngredientsDeleted = entityManager.createNativeQuery("DELETE FROM recipe_ingredients").executeUpdate();
                System.out.println("✅ Deleted " + recipeIngredientsDeleted + " recipe ingredients");
                
                int nutritionDeleted = entityManager.createNativeQuery("DELETE FROM nutrition").executeUpdate();
                System.out.println("✅ Deleted " + nutritionDeleted + " nutrition records");
                
                int stepsDeleted = entityManager.createNativeQuery("DELETE FROM steps").executeUpdate();
                System.out.println("✅ Deleted " + stepsDeleted + " steps");
                
                int ingredientsDeleted = entityManager.createNativeQuery("DELETE FROM ingredients").executeUpdate();
                System.out.println("✅ Deleted " + ingredientsDeleted + " ingredients");
                
                int recipesDeleted = entityManager.createNativeQuery("DELETE FROM recipes").executeUpdate();
                System.out.println("✅ Deleted " + recipesDeleted + " recipes");
                
                // Reset auto-increment counters
                entityManager.createNativeQuery("ALTER TABLE order_items AUTO_INCREMENT = 1").executeUpdate();
                entityManager.createNativeQuery("ALTER TABLE orders AUTO_INCREMENT = 1").executeUpdate();
                entityManager.createNativeQuery("ALTER TABLE expenses AUTO_INCREMENT = 1").executeUpdate();
                entityManager.createNativeQuery("ALTER TABLE staff AUTO_INCREMENT = 1").executeUpdate();
                entityManager.createNativeQuery("ALTER TABLE inventory_items AUTO_INCREMENT = 1").executeUpdate();
                entityManager.createNativeQuery("ALTER TABLE recipes AUTO_INCREMENT = 1").executeUpdate();
                entityManager.createNativeQuery("ALTER TABLE ingredients AUTO_INCREMENT = 1").executeUpdate();
                entityManager.createNativeQuery("ALTER TABLE steps AUTO_INCREMENT = 1").executeUpdate();
                entityManager.createNativeQuery("ALTER TABLE nutrition AUTO_INCREMENT = 1").executeUpdate();
                
                // Re-enable foreign key checks
                entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 1").executeUpdate();
                
                System.out.println("🎉 Data clearing completed successfully!");
                System.out.println("🔒 Users, roles, and user_roles have been preserved");
                
            } catch (Exception e) {
                System.err.println("❌ Error during data clearing: " + e.getMessage());
                e.printStackTrace();
            }
            
            // Exit after clearing
            System.exit(0);
        }
    }
}
