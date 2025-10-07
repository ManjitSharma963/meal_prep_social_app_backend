package com.mealprep.controller;

import com.mealprep.entity.Ingredient;
import com.mealprep.service.IngredientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/ingredients")
@CrossOrigin(origins = "*", maxAge = 3600)
public class IngredientController {
    
    @Autowired
    private IngredientService ingredientService;
    
    // GET /ingredients - Get all ingredients for current business
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<Ingredient>> getAllIngredients() {
        List<Ingredient> ingredients = ingredientService.getAllIngredients();
        return ResponseEntity.ok(ingredients);
    }
    
    // GET /ingredients/names - Get all unique ingredient names for current business
    @GetMapping("/names")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<String>> getAllIngredientNames() {
        List<String> ingredientNames = ingredientService.getAllIngredientNames();
        return ResponseEntity.ok(ingredientNames);
    }
    
    // GET /ingredients/names/global - Get all unique ingredient names (admin only)
    @GetMapping("/names/global")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getAllIngredientNamesGlobal() {
        List<String> ingredientNames = ingredientService.getAllIngredientNamesGlobal();
        return ResponseEntity.ok(ingredientNames);
    }
    
    // GET /ingredients/{id} - Get ingredient by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Ingredient> getIngredientById(@PathVariable Long id) {
        Optional<Ingredient> ingredient = ingredientService.getIngredientById(id);
        return ingredient.map(ResponseEntity::ok)
                        .orElse(ResponseEntity.notFound().build());
    }
    
    // GET /ingredients/search?name={name} - Search ingredients by name
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<Ingredient>> searchIngredientsByName(@RequestParam String name) {
        List<Ingredient> ingredients = ingredientService.searchIngredientsByName(name);
        return ResponseEntity.ok(ingredients);
    }
    
    // GET /ingredients/recipe/{recipeId} - Get ingredients by recipe ID
    @GetMapping("/recipe/{recipeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<Ingredient>> getIngredientsByRecipeId(@PathVariable Long recipeId) {
        List<Ingredient> ingredients = ingredientService.getIngredientsByRecipeId(recipeId);
        return ResponseEntity.ok(ingredients);
    }
    
    // POST /ingredients - Create new ingredient
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Ingredient> createIngredient(@RequestBody Ingredient ingredient) {
        try {
            Ingredient createdIngredient = ingredientService.createIngredient(ingredient);
            return ResponseEntity.ok(createdIngredient);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // PUT /ingredients/{id} - Update ingredient
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Ingredient> updateIngredient(@PathVariable Long id, @RequestBody Ingredient ingredientDetails) {
        Optional<Ingredient> updatedIngredient = ingredientService.updateIngredient(id, ingredientDetails);
        return updatedIngredient.map(ResponseEntity::ok)
                               .orElse(ResponseEntity.notFound().build());
    }
    
    // DELETE /ingredients/{id} - Delete ingredient
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteIngredient(@PathVariable Long id) {
        boolean deleted = ingredientService.deleteIngredient(id);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
    
    // Fix existing ingredients business_id (Admin only)
    @PostMapping("/fix-business-id")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> fixIngredientsBusinessId() {
        try {
            String result = ingredientService.fixIngredientsBusinessId();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Ingredient service is running!");
    }
}
