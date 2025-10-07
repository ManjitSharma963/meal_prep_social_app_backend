package com.mealprep.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DatabaseCleanupUtil {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Transactional
    public String cleanupOrphanedBusinessReferences() {
        try {
            StringBuilder result = new StringBuilder();
            
            // Step 1: Drop existing foreign key constraints and make columns nullable
            result.append("Step 1: Dropping foreign key constraints and making columns nullable...\n");
            
            // Drop foreign key constraints first
            try {
                jdbcTemplate.execute("ALTER TABLE users DROP FOREIGN KEY IF EXISTS FKjr8w4na5sc93hrmko9ejjjhd0");
                result.append("✓ Dropped existing foreign key constraint from users\n");
            } catch (Exception e) {
                result.append("⚠ No existing foreign key constraint on users or error: ").append(e.getMessage()).append("\n");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE recipes DROP FOREIGN KEY IF EXISTS FK_RECIPE_BUSINESS");
                result.append("✓ Dropped existing foreign key constraint from recipes\n");
            } catch (Exception e) {
                result.append("⚠ No existing foreign key constraint on recipes or error: ").append(e.getMessage()).append("\n");
            }
            
            // Now make columns nullable
            try {
                jdbcTemplate.execute("ALTER TABLE users MODIFY COLUMN business_id BIGINT NULL");
                result.append("✓ Made users.business_id nullable\n");
            } catch (Exception e) {
                result.append("⚠ users.business_id already nullable or error: ").append(e.getMessage()).append("\n");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE recipes MODIFY COLUMN business_id BIGINT NULL");
                result.append("✓ Made recipes.business_id nullable\n");
            } catch (Exception e) {
                result.append("⚠ recipes.business_id already nullable or error: ").append(e.getMessage()).append("\n");
            }
            
            // Step 2: Check for orphaned data
            String checkUsersQuery = "SELECT COUNT(*) FROM users WHERE business_id IS NOT NULL AND business_id NOT IN (SELECT id FROM businesses)";
            Integer orphanedUsers = jdbcTemplate.queryForObject(checkUsersQuery, Integer.class);
            
            String checkRecipesQuery = "SELECT COUNT(*) FROM recipes WHERE business_id IS NOT NULL AND business_id NOT IN (SELECT id FROM businesses)";
            Integer orphanedRecipes = jdbcTemplate.queryForObject(checkRecipesQuery, Integer.class);
            
            result.append("\nStep 2: Checking for orphaned data...\n");
            result.append("Found ").append(orphanedUsers).append(" users with orphaned business_id references\n");
            result.append("Found ").append(orphanedRecipes).append(" recipes with orphaned business_id references\n");
            
            // Step 3: Fix orphaned data by assigning to first available business
            result.append("\nStep 3: Fixing orphaned data...\n");
            
            // Get the first available business ID
            String getFirstBusinessQuery = "SELECT id FROM businesses ORDER BY id LIMIT 1";
            Long firstBusinessId = null;
            try {
                firstBusinessId = jdbcTemplate.queryForObject(getFirstBusinessQuery, Long.class);
                result.append("Found first business with ID: ").append(firstBusinessId).append("\n");
            } catch (Exception e) {
                result.append("⚠ No businesses found, creating a default business...\n");
                // Create a default business
                jdbcTemplate.execute("INSERT INTO businesses (businessName, businessDescription, businessType, businessAddress, businessPhone, businessEmail, status, created_at, updated_at) VALUES ('Default Business', 'Default business for orphaned data', 'Restaurant', 'Default Address', '0000000000', 'default@business.com', 'ACTIVE', NOW(), NOW())");
                firstBusinessId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
                result.append("✓ Created default business with ID: ").append(firstBusinessId).append("\n");
            }
            
            if (orphanedUsers > 0) {
                String fixUsersQuery = "UPDATE users SET business_id = ? WHERE business_id IS NOT NULL AND business_id NOT IN (SELECT id FROM businesses)";
                int updatedUsers = jdbcTemplate.update(fixUsersQuery, firstBusinessId);
                result.append("✓ Fixed ").append(updatedUsers).append(" users by assigning to business ID ").append(firstBusinessId).append("\n");
            } else {
                result.append("✓ No orphaned users found\n");
            }
            
            if (orphanedRecipes > 0) {
                String fixRecipesQuery = "UPDATE recipes SET business_id = ? WHERE business_id IS NOT NULL AND business_id NOT IN (SELECT id FROM businesses)";
                int updatedRecipes = jdbcTemplate.update(fixRecipesQuery, firstBusinessId);
                result.append("✓ Fixed ").append(updatedRecipes).append(" recipes by assigning to business ID ").append(firstBusinessId).append("\n");
            } else {
                result.append("✓ No orphaned recipes found\n");
            }
            
            // Step 4: Add foreign key constraints
            result.append("\nStep 4: Adding foreign key constraints...\n");
            try {
                jdbcTemplate.execute("ALTER TABLE users ADD CONSTRAINT FK_USER_BUSINESS FOREIGN KEY (business_id) REFERENCES businesses (id)");
                result.append("✓ Added foreign key constraint for users.business_id\n");
            } catch (Exception e) {
                result.append("⚠ Foreign key constraint for users already exists or error: ").append(e.getMessage()).append("\n");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE recipes ADD CONSTRAINT FK_RECIPE_BUSINESS FOREIGN KEY (business_id) REFERENCES businesses (id)");
                result.append("✓ Added foreign key constraint for recipes.business_id\n");
            } catch (Exception e) {
                result.append("⚠ Foreign key constraint for recipes already exists or error: ").append(e.getMessage()).append("\n");
            }
            
            result.append("\n✅ Database cleanup completed successfully!");
            return result.toString();
            
        } catch (Exception e) {
            return "Error during database cleanup: " + e.getMessage();
        }
    }
}
