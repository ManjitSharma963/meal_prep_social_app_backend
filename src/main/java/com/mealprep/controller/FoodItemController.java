package com.mealprep.controller;

import com.mealprep.dto.FoodItemRequest;
import com.mealprep.entity.FoodItem;
import com.mealprep.service.FoodItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/pos/food-items")
public class FoodItemController {

    @Autowired
    private FoodItemService foodItemService;

    // GET /pos/food-items - Get all food items
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<FoodItem>> getAllFoodItems() {
        List<FoodItem> foodItems = foodItemService.getAllFoodItems();
        return ResponseEntity.ok(foodItems);
    }

    // GET /pos/food-items/available - Get available food items
    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<FoodItem>> getAvailableFoodItems() {
        List<FoodItem> foodItems = foodItemService.getAvailableFoodItems();
        return ResponseEntity.ok(foodItems);
    }

    // GET /pos/food-items/{id} - Get food item by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<FoodItem> getFoodItemById(@PathVariable Long id) {
        Optional<FoodItem> foodItem = foodItemService.getFoodItemById(id);
        return foodItem.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    // GET /pos/food-items/category/{category} - Get food items by category
    @GetMapping("/category/{category}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<FoodItem>> getFoodItemsByCategory(@PathVariable String category) {
        List<FoodItem> foodItems = foodItemService.getFoodItemsByCategory(category);
        return ResponseEntity.ok(foodItems);
    }

    // GET /pos/food-items/category/{category}/available - Get available food items by category
    @GetMapping("/category/{category}/available")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<FoodItem>> getAvailableFoodItemsByCategory(@PathVariable String category) {
        List<FoodItem> foodItems = foodItemService.getAvailableFoodItemsByCategory(category);
        return ResponseEntity.ok(foodItems);
    }

    // GET /pos/food-items/search - Search food items
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<FoodItem>> searchFoodItems(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean isAvailable) {
        
        List<FoodItem> foodItems = foodItemService.searchFoodItems(name, category, minPrice, maxPrice, isAvailable);
        return ResponseEntity.ok(foodItems);
    }

    // GET /pos/food-items/categories - Get all categories
    @GetMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = foodItemService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    // POST /pos/food-items - Create food item
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FoodItem> createFoodItem(@Valid @RequestBody FoodItemRequest request) {
        try {
            FoodItem foodItem = foodItemService.createFoodItem(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(foodItem);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // PUT /pos/food-items/{id} - Update food item
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FoodItem> updateFoodItem(@PathVariable Long id, 
                                                @Valid @RequestBody FoodItemRequest request) {
        Optional<FoodItem> updatedItem = foodItemService.updateFoodItem(id, request);
        return updatedItem.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /pos/food-items/{id} - Delete food item
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteFoodItem(@PathVariable Long id) {
        boolean deleted = foodItemService.deleteFoodItem(id);
        return deleted ? ResponseEntity.noContent().build()
                      : ResponseEntity.notFound().build();
    }

    // PATCH /pos/food-items/{id}/toggle-availability - Toggle availability
    @PatchMapping("/{id}/toggle-availability")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FoodItem> toggleAvailability(@PathVariable Long id) {
        Optional<FoodItem> foodItem = foodItemService.toggleAvailability(id);
        return foodItem.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Food Item service is running!");
    }
}
