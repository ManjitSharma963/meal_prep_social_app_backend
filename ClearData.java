import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class ClearData {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/meal_prep_db?useSSL=false&allowPublicKeyRetrieval=true";
        String username = "root";
        String password = "root"; // Change this to your MySQL password
        
        try (Connection connection = DriverManager.getConnection(url, username, password);
             Statement statement = connection.createStatement()) {
            
            System.out.println("🗑️ Starting data clearing process...");
            
            // Disable foreign key checks
            statement.execute("SET FOREIGN_KEY_CHECKS = 0");
            System.out.println("✅ Disabled foreign key checks");
            
            // Clear all data except users, roles, user_roles
            int orderItemsDeleted = statement.executeUpdate("DELETE FROM order_items");
            System.out.println("✅ Deleted " + orderItemsDeleted + " order items");
            
            int ordersDeleted = statement.executeUpdate("DELETE FROM orders");
            System.out.println("✅ Deleted " + ordersDeleted + " orders");
            
            int expensesDeleted = statement.executeUpdate("DELETE FROM expenses");
            System.out.println("✅ Deleted " + expensesDeleted + " expenses");
            
            int staffDeleted = statement.executeUpdate("DELETE FROM staff");
            System.out.println("✅ Deleted " + staffDeleted + " staff records");
            
            int inventoryDeleted = statement.executeUpdate("DELETE FROM inventory_items");
            System.out.println("✅ Deleted " + inventoryDeleted + " inventory items");
            
            int recipeTagsDeleted = statement.executeUpdate("DELETE FROM recipe_tags");
            System.out.println("✅ Deleted " + recipeTagsDeleted + " recipe tags");
            
            int recipeStepsDeleted = statement.executeUpdate("DELETE FROM recipe_steps");
            System.out.println("✅ Deleted " + recipeStepsDeleted + " recipe steps");
            
            int recipeIngredientsDeleted = statement.executeUpdate("DELETE FROM recipe_ingredients");
            System.out.println("✅ Deleted " + recipeIngredientsDeleted + " recipe ingredients");
            
            int nutritionDeleted = statement.executeUpdate("DELETE FROM nutrition");
            System.out.println("✅ Deleted " + nutritionDeleted + " nutrition records");
            
            int stepsDeleted = statement.executeUpdate("DELETE FROM steps");
            System.out.println("✅ Deleted " + stepsDeleted + " steps");
            
            int ingredientsDeleted = statement.executeUpdate("DELETE FROM ingredients");
            System.out.println("✅ Deleted " + ingredientsDeleted + " ingredients");
            
            int recipesDeleted = statement.executeUpdate("DELETE FROM recipes");
            System.out.println("✅ Deleted " + recipesDeleted + " recipes");
            
            // Reset auto-increment counters
            statement.execute("ALTER TABLE order_items AUTO_INCREMENT = 1");
            statement.execute("ALTER TABLE orders AUTO_INCREMENT = 1");
            statement.execute("ALTER TABLE expenses AUTO_INCREMENT = 1");
            statement.execute("ALTER TABLE staff AUTO_INCREMENT = 1");
            statement.execute("ALTER TABLE inventory_items AUTO_INCREMENT = 1");
            statement.execute("ALTER TABLE recipes AUTO_INCREMENT = 1");
            statement.execute("ALTER TABLE ingredients AUTO_INCREMENT = 1");
            statement.execute("ALTER TABLE steps AUTO_INCREMENT = 1");
            statement.execute("ALTER TABLE nutrition AUTO_INCREMENT = 1");
            System.out.println("✅ Reset auto-increment counters");
            
            // Re-enable foreign key checks
            statement.execute("SET FOREIGN_KEY_CHECKS = 1");
            System.out.println("✅ Re-enabled foreign key checks");
            
            System.out.println("🎉 Data clearing completed successfully!");
            System.out.println("🔒 Users, roles, and user_roles have been preserved");
            
        } catch (Exception e) {
            System.err.println("❌ Error during data clearing: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
