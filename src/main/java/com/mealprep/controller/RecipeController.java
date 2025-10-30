package com.mealprep.controller;

import com.mealprep.dto.RecipeListRequest;
import com.mealprep.dto.RecipeRequest;
import com.mealprep.dto.ShoppingListResponse;
import com.mealprep.entity.DifficultyLevel;
import com.mealprep.entity.Recipe;
import com.mealprep.service.RecipeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/recipes")
public class RecipeController {
    
    @Autowired
    private RecipeService recipeService;
    
    // GET /recipes - Get all recipes
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<Recipe>> getAllRecipes() {
        List<Recipe> recipes = recipeService.getAllRecipes();
        return ResponseEntity.ok(recipes);
    }
    
    // GET /recipes/{id} - Get recipe by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Recipe> getRecipeById(@PathVariable Long id) {
        Optional<Recipe> recipe = recipeService.getRecipeById(id);
        return recipe.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }
    
    // POST /recipes - Create single recipe (upsert)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Recipe> createRecipe(@Valid @RequestBody RecipeRequest recipeRequest) {
        try {
            Recipe recipe = recipeService.createRecipe(recipeRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(recipe);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // POST /recipes/batch - Create multiple recipes
    @PostMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Recipe>> createRecipes(@Valid @RequestBody RecipeListRequest recipeListRequest) {
        try {
            List<Recipe> createdRecipes = recipeService.createRecipes(recipeListRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdRecipes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // PUT /recipes/{id} - Update recipe
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Recipe> updateRecipe(@PathVariable Long id, 
                                             @Valid @RequestBody RecipeRequest recipeRequest) {
        Optional<Recipe> updatedRecipe = recipeService.updateRecipe(id, recipeRequest);
        return updatedRecipe.map(ResponseEntity::ok)
                           .orElse(ResponseEntity.notFound().build());
    }
    
    // DELETE /recipes/{id} - Delete recipe
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteRecipe(@PathVariable Long id) {
        try {
            boolean deleted = recipeService.deleteRecipe(id);
            return deleted ? ResponseEntity.noContent().build() 
                          : ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    // GET /recipes/{id}/can-delete - Check if recipe can be deleted
    @GetMapping("/{id}/can-delete")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> canDeleteRecipe(@PathVariable Long id) {
        boolean canDelete = recipeService.canDeleteRecipe(id);
        return ResponseEntity.ok(Map.of("canDelete", canDelete));
    }
    
    // GET /recipes/{id}/order-items - Get order items that reference this recipe
    @GetMapping("/{id}/order-items")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getRecipeOrderItems(@PathVariable Long id) {
        try {
            var orderItems = recipeService.getOrderItemsByRecipeId(id);
            return ResponseEntity.ok(orderItems);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    // GET /recipes/search - Search recipes with optional parameters
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<Recipe>> searchRecipes(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Double maxPrice) {
        
        DifficultyLevel difficultyLevel = null;
        if (difficulty != null) {
            try {
                difficultyLevel = DifficultyLevel.valueOf(difficulty.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        
        List<Recipe> recipes = recipeService.searchRecipes(title, category, difficultyLevel, minRating, maxPrice);
        return ResponseEntity.ok(recipes);
    }
    
    // GET /recipes/category/{category} - Get recipes by category
    @GetMapping("/category/{category}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<Recipe>> getRecipesByCategory(@PathVariable String category) {
        List<Recipe> recipes = recipeService.getRecipesByCategory(category);
        return ResponseEntity.ok(recipes);
    }
    
    // GET /recipes/difficulty/{difficulty} - Get recipes by difficulty
    @GetMapping("/difficulty/{difficulty}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<Recipe>> getRecipesByDifficulty(@PathVariable String difficulty) {
        try {
            DifficultyLevel difficultyLevel = DifficultyLevel.valueOf(difficulty.toUpperCase());
            List<Recipe> recipes = recipeService.getRecipesByDifficulty(difficultyLevel);
            return ResponseEntity.ok(recipes);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Recipe service is running!");
    }
    
    // GET /recipes/shopping-list - Get shopping list from all recipes
    @GetMapping("/shopping-list")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ShoppingListResponse> getShoppingList() {
        try {
            ShoppingListResponse shoppingList = recipeService.getShoppingList();
            return ResponseEntity.ok(shoppingList);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
