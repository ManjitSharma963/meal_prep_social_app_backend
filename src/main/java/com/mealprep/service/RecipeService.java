package com.mealprep.service;

import com.mealprep.dto.*;
import com.mealprep.entity.*;
import com.mealprep.repository.RecipeRepository;
import com.mealprep.repository.OrderItemRepository;
import com.mealprep.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class RecipeService {
    
    private static final Logger logger = LoggerFactory.getLogger(RecipeService.class);
    
    @Autowired
    private RecipeRepository recipeRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private InventoryService inventoryService;
    
    // Get current business ID from JWT token
    private Long getCurrentBusinessId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getCredentials() instanceof String) {
            String token = (String) authentication.getCredentials();
            return jwtUtils.getBusinessIdFromJwtToken(token);
        }
        return null;
    }
    
    // Get all recipes for current business
    public List<Recipe> getAllRecipes() {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return recipeRepository.findByBusinessId(businessId);
        }
        return new ArrayList<>();
    }
    
    // Get recipe by ID (only if it belongs to current business)
    public Optional<Recipe> getRecipeById(Long id) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return recipeRepository.findById(id)
                    .filter(recipe -> recipe.getBusiness() != null && recipe.getBusiness().getId().equals(businessId));
        }
        return Optional.empty();
    }
    
    // Create a single recipe (upsert - update if exists, create if not)
    @Transactional
    public Recipe createRecipe(RecipeRequest recipeRequest) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            throw new RuntimeException("Business ID not found in token");
        }
        
        // Check if recipe with same title already exists in current business
        Optional<Recipe> existingRecipe = recipeRepository.findByTitleAndBusinessId(recipeRequest.getTitle(), businessId);
        
        if (existingRecipe.isPresent()) {
            // Update existing recipe
            Recipe recipe = existingRecipe.get();
            updateEntityFromDto(recipe, recipeRequest);
            Recipe savedRecipe = recipeRepository.save(recipe);
            // Sync inventory with updated ingredients
            inventoryService.syncInventoryWithIngredients();
            return savedRecipe;
        } else {
            // Create new recipe
            Recipe recipe = convertToEntity(recipeRequest);
            Business business = new Business();
            business.setId(businessId);
            recipe.setBusiness(business);
            Recipe savedRecipe = recipeRepository.save(recipe);
            // Sync inventory with new ingredients
            inventoryService.syncInventoryWithIngredients();
            return savedRecipe;
        }
    }
    
    // Create multiple recipes (upsert - update if exists, create if not)
    @Transactional
    public List<Recipe> createRecipes(RecipeListRequest recipeListRequest) {
        List<Recipe> recipes = recipeListRequest.getRecipes().stream()
                .map(this::createOrUpdateRecipe)
                .collect(Collectors.toList());
        return recipes;
    }
    
    // Helper method for upsert logic
    private Recipe createOrUpdateRecipe(RecipeRequest recipeRequest) {
        // Check if recipe with same title already exists
        Optional<Recipe> existingRecipe = recipeRepository.findByTitle(recipeRequest.getTitle());
        
        if (existingRecipe.isPresent()) {
            // Update existing recipe
            Recipe recipe = existingRecipe.get();
            logger.info("Updating existing recipe: {} (ID: {})", recipeRequest.getTitle(), recipe.getId());
            updateEntityFromDto(recipe, recipeRequest);
            Recipe savedRecipe = recipeRepository.save(recipe);
            // Sync inventory with updated ingredients
            inventoryService.syncInventoryWithIngredients();
            return savedRecipe;
        } else {
            // Create new recipe
            logger.info("Creating new recipe: {}", recipeRequest.getTitle());
            Recipe recipe = convertToEntity(recipeRequest);
            Recipe savedRecipe = recipeRepository.save(recipe);
            // Sync inventory with new ingredients
            inventoryService.syncInventoryWithIngredients();
            return savedRecipe;
        }
    }
    
    // Update recipe
    public Optional<Recipe> updateRecipe(Long id, RecipeRequest recipeRequest) {
        Optional<Recipe> existingRecipe = recipeRepository.findById(id);
        if (existingRecipe.isPresent()) {
            Recipe recipe = existingRecipe.get();
            updateRecipeFromRequest(recipe, recipeRequest);
            Recipe savedRecipe = recipeRepository.save(recipe);
            // Sync inventory with updated ingredients
            inventoryService.syncInventoryWithIngredients();
            return Optional.of(savedRecipe);
        }
        return Optional.empty();
    }
    
    // Delete recipe
    public boolean deleteRecipe(Long id) {
        if (!recipeRepository.existsById(id)) {
            logger.warn("Recipe with ID {} not found", id);
            return false;
        }
        
        // Check if recipe is referenced by any order items
        if (orderItemRepository.existsByRecipeId(id)) {
            long orderItemCount = orderItemRepository.countByRecipeId(id);
            logger.warn("Cannot delete recipe with ID {} - it is referenced by {} order items", id, orderItemCount);
            throw new RuntimeException("Cannot delete recipe: Recipe is currently being used in " + orderItemCount + " order(s). Please remove it from all orders first.");
        }
        
        try {
            recipeRepository.deleteById(id);
            logger.info("Successfully deleted recipe with ID {}", id);
            return true;
        } catch (Exception e) {
            logger.error("Error deleting recipe with ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Failed to delete recipe: " + e.getMessage());
        }
    }
    
    // Get order items that reference a specific recipe
    public List<OrderItem> getOrderItemsByRecipeId(Long recipeId) {
        return orderItemRepository.findByRecipeIdWithOrder(recipeId);
    }
    
    // Check if recipe can be deleted (not referenced by any orders)
    public boolean canDeleteRecipe(Long recipeId) {
        return !orderItemRepository.existsByRecipeId(recipeId);
    }
    
    // Search recipes (for current business)
    public List<Recipe> searchRecipes(String title, String category, 
                                    DifficultyLevel difficulty, Double minRating, Double maxPrice) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return recipeRepository.searchRecipesByBusiness(title, category, difficulty, minRating, maxPrice, businessId);
        }
        return new ArrayList<>();
    }
    
    // Get recipes by category (for current business)
    public List<Recipe> getRecipesByCategory(String category) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return recipeRepository.findByCategoryAndBusinessId(category, businessId);
        }
        return new ArrayList<>();
    }
    
    // Get recipes by difficulty (for current business)
    public List<Recipe> getRecipesByDifficulty(DifficultyLevel difficulty) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return recipeRepository.findByDifficultyAndBusinessId(difficulty, businessId);
        }
        return new ArrayList<>();
    }
    
    // Get shopping list - all ingredients from all recipes (for current business)
    public ShoppingListResponse getShoppingList() {
        Long businessId = getCurrentBusinessId();
        List<Recipe> recipes;
        if (businessId != null) {
            recipes = recipeRepository.findByBusinessIdWithIngredients(businessId);
        } else {
            recipes = new ArrayList<>();
        }
        List<ShoppingListItem> shoppingList = generateShoppingList(recipes);
        
        return new ShoppingListResponse(
            shoppingList,
            recipes.size(),
            shoppingList.size()
        );
    }
    
    // Generate shopping list from recipes
    private List<ShoppingListItem> generateShoppingList(List<Recipe> recipes) {
        Map<String, ShoppingListItem> ingredientMap = new HashMap<>();
        
        for (Recipe recipe : recipes) {
            if (recipe.getIngredients() != null) {
                for (Ingredient ingredient : recipe.getIngredients()) {
                    String key = ingredient.getName().toLowerCase().trim();
                    
                    if (ingredientMap.containsKey(key)) {
                        // Update existing ingredient
                        ShoppingListItem existing = ingredientMap.get(key);
                        existing.setTotalQuantity(combineQuantities(existing.getTotalQuantity(), ingredient.getQuantity()));
                        existing.getRecipes().add(recipe.getTitle());
                        existing.setUsageCount(existing.getUsageCount() + 1);
                    } else {
                        // Create new ingredient entry
                        ShoppingListItem newItem = new ShoppingListItem(
                            ingredient.getName(),
                            ingredient.getQuantity(),
                            ingredient.getUnit(),
                            new ArrayList<>(Arrays.asList(recipe.getTitle())),
                            1
                        );
                        ingredientMap.put(key, newItem);
                    }
                }
            }
        }
        
        return new ArrayList<>(ingredientMap.values());
    }
    
    // Helper method to combine quantities (simple string concatenation for now)
    private String combineQuantities(String existing, String newQuantity) {
        if (existing == null || existing.isEmpty()) {
            return newQuantity;
        }
        if (newQuantity == null || newQuantity.isEmpty()) {
            return existing;
        }
        return existing + " + " + newQuantity;
    }
    
    // Update existing recipe entity with new data from DTO
    private void updateEntityFromDto(Recipe existingRecipe, RecipeRequest recipeRequest) {
        // Update basic fields
        if (recipeRequest.getTitle() != null) {
            existingRecipe.setTitle(recipeRequest.getTitle());
        }
        if (recipeRequest.getDescription() != null) {
            existingRecipe.setDescription(recipeRequest.getDescription());
        }
        if (recipeRequest.getImage() != null) {
            existingRecipe.setImage(recipeRequest.getImage());
        }
        if (recipeRequest.getPrepTime() != null) {
            existingRecipe.setPrepTime(recipeRequest.getPrepTime());
        }
        if (recipeRequest.getCookTime() != null) {
            existingRecipe.setCookTime(recipeRequest.getCookTime());
        }
        if (recipeRequest.getServings() != null) {
            existingRecipe.setServings(recipeRequest.getServings());
        }
        if (recipeRequest.getRating() != null) {
            existingRecipe.setRating(recipeRequest.getRating());
        }
        if (recipeRequest.getDifficulty() != null) {
            existingRecipe.setDifficulty(recipeRequest.getDifficulty());
        }
        if (recipeRequest.getCategory() != null) {
            existingRecipe.setCategory(recipeRequest.getCategory());
        }
        if (recipeRequest.getTags() != null) {
            existingRecipe.setTags(recipeRequest.getTags());
        }
        if (recipeRequest.getPrice() != null) {
            existingRecipe.setPrice(recipeRequest.getPrice());
        }
        
        // Update nutrition
        if (recipeRequest.getNutrition() != null) {
            if (existingRecipe.getNutrition() == null) {
                existingRecipe.setNutrition(new Nutrition());
            }
            updateNutritionFromDto(existingRecipe.getNutrition(), recipeRequest.getNutrition());
        }
        
        // Update ingredients
        if (recipeRequest.getIngredients() != null) {
            // Clear existing ingredients
            if (existingRecipe.getIngredients() != null) {
                existingRecipe.getIngredients().clear();
            } else {
                existingRecipe.setIngredients(new ArrayList<>());
            }
            
            // Add new ingredients
            for (IngredientRequest ingredientRequest : recipeRequest.getIngredients()) {
                Ingredient ingredient = convertIngredientToEntity(ingredientRequest);
                ingredient.setRecipe(existingRecipe);
                existingRecipe.getIngredients().add(ingredient);
            }
        }
        
        // Update steps
        if (recipeRequest.getSteps() != null) {
            // Clear existing steps
            if (existingRecipe.getSteps() != null) {
                existingRecipe.getSteps().clear();
            } else {
                existingRecipe.setSteps(new ArrayList<>());
            }
            
            // Add new steps
            for (StepRequest stepRequest : recipeRequest.getSteps()) {
                Step step = convertStepToEntity(stepRequest);
                step.setRecipe(existingRecipe);
                existingRecipe.getSteps().add(step);
            }
        }
    }
    
    // Update nutrition from DTO
    private void updateNutritionFromDto(Nutrition existingNutrition, NutritionRequest nutritionRequest) {
        if (nutritionRequest.getCalories() != null) {
            existingNutrition.setCalories(nutritionRequest.getCalories());
        }
        if (nutritionRequest.getProtein() != null) {
            existingNutrition.setProtein(nutritionRequest.getProtein());
        }
        if (nutritionRequest.getCarbs() != null) {
            existingNutrition.setCarbs(nutritionRequest.getCarbs());
        }
        if (nutritionRequest.getFat() != null) {
            existingNutrition.setFat(nutritionRequest.getFat());
        }
        if (nutritionRequest.getFiber() != null) {
            existingNutrition.setFiber(nutritionRequest.getFiber());
        }
    }
    
    // Convert IngredientRequest to Ingredient entity
    private Ingredient convertIngredientToEntity(IngredientRequest ingredientRequest) {
        Ingredient ingredient = new Ingredient();
        ingredient.setName(ingredientRequest.getName());
        ingredient.setQuantity(ingredientRequest.getQuantity());
        ingredient.setUnit(ingredientRequest.getUnit());
        
        // Assign business to the ingredient
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            Business business = new Business();
            business.setId(businessId);
            ingredient.setBusiness(business);
        }
        
        return ingredient;
    }
    
    // Convert StepRequest to Step entity
    private Step convertStepToEntity(StepRequest stepRequest) {
        Step step = new Step();
        step.setText(stepRequest.getText());
        step.setHeat(stepRequest.getHeat());
        step.setTemperature(stepRequest.getTemperature());
        step.setTime(stepRequest.getTime());
        return step;
    }
    
    // Convert RecipeRequest to Recipe entity
    private Recipe convertToEntity(RecipeRequest request) {
        Recipe recipe = new Recipe();
        recipe.setTitle(request.getTitle());
        recipe.setDescription(request.getDescription());
        recipe.setImage(request.getImage());
        recipe.setPrepTime(request.getPrepTime());
        recipe.setCookTime(request.getCookTime());
        recipe.setServings(request.getServings());
        recipe.setRating(request.getRating());
        recipe.setDifficulty(request.getDifficulty());
        recipe.setCategory(request.getCategory());
        recipe.setTags(request.getTags());
        recipe.setPrice(request.getPrice());
        
        // Set nutrition
        if (request.getNutrition() != null) {
            Nutrition nutrition = new Nutrition();
            nutrition.setCalories(request.getNutrition().getCalories());
            nutrition.setProtein(request.getNutrition().getProtein());
            nutrition.setCarbs(request.getNutrition().getCarbs());
            nutrition.setFat(request.getNutrition().getFat());
            nutrition.setFiber(request.getNutrition().getFiber());
            recipe.setNutrition(nutrition);
        }
        
        // Set ingredients
        if (request.getIngredients() != null) {
            Long businessId = getCurrentBusinessId();
            List<Ingredient> ingredients = request.getIngredients().stream()
                    .map(ingredientRequest -> {
                        Ingredient ingredient = new Ingredient();
                        ingredient.setName(ingredientRequest.getName());
                        ingredient.setQuantity(ingredientRequest.getQuantity());
                        ingredient.setUnit(ingredientRequest.getUnit());
                        ingredient.setRecipe(recipe);
                        
                        // Assign business to the ingredient
                        if (businessId != null) {
                            Business business = new Business();
                            business.setId(businessId);
                            ingredient.setBusiness(business);
                        }
                        
                        return ingredient;
                    })
                    .collect(Collectors.toList());
            recipe.setIngredients(ingredients);
        }
        
        // Set steps
        if (request.getSteps() != null) {
            List<Step> steps = request.getSteps().stream()
                    .map(stepRequest -> {
                        Step step = new Step();
                        step.setText(stepRequest.getText());
                        step.setHeat(stepRequest.getHeat());
                        step.setTemperature(stepRequest.getTemperature());
                        step.setTime(stepRequest.getTime());
                        step.setRecipe(recipe);
                        return step;
                    })
                    .collect(Collectors.toList());
            recipe.setSteps(steps);
        }
        
        return recipe;
    }
    
    // Update existing recipe from request
    private void updateRecipeFromRequest(Recipe recipe, RecipeRequest request) {
        recipe.setTitle(request.getTitle());
        recipe.setDescription(request.getDescription());
        recipe.setImage(request.getImage());
        recipe.setPrepTime(request.getPrepTime());
        recipe.setCookTime(request.getCookTime());
        recipe.setServings(request.getServings());
        recipe.setRating(request.getRating());
        recipe.setDifficulty(request.getDifficulty());
        recipe.setCategory(request.getCategory());
        recipe.setTags(request.getTags());
        recipe.setPrice(request.getPrice());
        
        // Update nutrition
        if (request.getNutrition() != null) {
            if (recipe.getNutrition() == null) {
                recipe.setNutrition(new Nutrition());
            }
            recipe.getNutrition().setCalories(request.getNutrition().getCalories());
            recipe.getNutrition().setProtein(request.getNutrition().getProtein());
            recipe.getNutrition().setCarbs(request.getNutrition().getCarbs());
            recipe.getNutrition().setFat(request.getNutrition().getFat());
            recipe.getNutrition().setFiber(request.getNutrition().getFiber());
        }
        
        // Update ingredients
        if (request.getIngredients() != null) {
            // Clear existing ingredients
            if (recipe.getIngredients() != null) {
                recipe.getIngredients().clear();
            }
            
            Long businessId = getCurrentBusinessId();
            List<Ingredient> ingredients = request.getIngredients().stream()
                    .map(ingredientRequest -> {
                        Ingredient ingredient = new Ingredient();
                        ingredient.setName(ingredientRequest.getName());
                        ingredient.setQuantity(ingredientRequest.getQuantity());
                        ingredient.setUnit(ingredientRequest.getUnit());
                        ingredient.setRecipe(recipe);
                        
                        // Assign business to the ingredient
                        if (businessId != null) {
                            Business business = new Business();
                            business.setId(businessId);
                            ingredient.setBusiness(business);
                        }
                        
                        return ingredient;
                    })
                    .collect(Collectors.toList());
            recipe.setIngredients(ingredients);
        }
        
        // Update steps
        if (request.getSteps() != null) {
            // Clear existing steps
            if (recipe.getSteps() != null) {
                recipe.getSteps().clear();
            }
            
            List<Step> steps = request.getSteps().stream()
                    .map(stepRequest -> {
                        Step step = new Step();
                        step.setText(stepRequest.getText());
                        step.setHeat(stepRequest.getHeat());
                        step.setTemperature(stepRequest.getTemperature());
                        step.setTime(stepRequest.getTime());
                        step.setRecipe(recipe);
                        return step;
                    })
                    .collect(Collectors.toList());
            recipe.setSteps(steps);
        }
    }
}
