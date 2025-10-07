package com.mealprep.service;

import com.mealprep.dto.FoodItemRequest;
import com.mealprep.entity.FoodItem;
import com.mealprep.repository.FoodItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FoodItemService {

    @Autowired
    private FoodItemRepository foodItemRepository;

    // Get all food items
    public List<FoodItem> getAllFoodItems() {
        return foodItemRepository.findAll();
    }

    // Get food item by ID
    public Optional<FoodItem> getFoodItemById(Long id) {
        return foodItemRepository.findById(id);
    }

    // Get available food items
    public List<FoodItem> getAvailableFoodItems() {
        return foodItemRepository.findByIsAvailableTrue();
    }

    // Get food items by category
    public List<FoodItem> getFoodItemsByCategory(String category) {
        return foodItemRepository.findByCategory(category);
    }

    // Get available food items by category
    public List<FoodItem> getAvailableFoodItemsByCategory(String category) {
        return foodItemRepository.findByCategoryAndIsAvailableTrue(category);
    }

    // Search food items
    public List<FoodItem> searchFoodItems(String name, String category, BigDecimal minPrice, BigDecimal maxPrice, Boolean isAvailable) {
        return foodItemRepository.searchFoodItems(name, category, minPrice, maxPrice, isAvailable);
    }

    // Get all categories
    public List<String> getAllCategories() {
        return foodItemRepository.findAllCategories();
    }

    // Create food item
    public FoodItem createFoodItem(FoodItemRequest request) {
        FoodItem foodItem = convertToEntity(request);
        return foodItemRepository.save(foodItem);
    }

    // Update food item
    public Optional<FoodItem> updateFoodItem(Long id, FoodItemRequest request) {
        return foodItemRepository.findById(id).map(existingItem -> {
            updateEntityFromDto(existingItem, request);
            return foodItemRepository.save(existingItem);
        });
    }

    // Delete food item
    public boolean deleteFoodItem(Long id) {
        if (foodItemRepository.existsById(id)) {
            foodItemRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Toggle availability
    public Optional<FoodItem> toggleAvailability(Long id) {
        return foodItemRepository.findById(id).map(foodItem -> {
            foodItem.setIsAvailable(!foodItem.getIsAvailable());
            return foodItemRepository.save(foodItem);
        });
    }

    // Convert DTO to Entity
    private FoodItem convertToEntity(FoodItemRequest request) {
        FoodItem foodItem = new FoodItem();
        foodItem.setName(request.getName());
        foodItem.setPrice(request.getPrice());
        foodItem.setCategory(request.getCategory());
        foodItem.setDescription(request.getDescription());
        foodItem.setImageUrl(request.getImageUrl());
        foodItem.setIsAvailable(request.getIsAvailable());
        return foodItem;
    }

    // Update entity from DTO
    private void updateEntityFromDto(FoodItem existingItem, FoodItemRequest request) {
        if (request.getName() != null) {
            existingItem.setName(request.getName());
        }
        if (request.getPrice() != null) {
            existingItem.setPrice(request.getPrice());
        }
        if (request.getCategory() != null) {
            existingItem.setCategory(request.getCategory());
        }
        if (request.getDescription() != null) {
            existingItem.setDescription(request.getDescription());
        }
        if (request.getImageUrl() != null) {
            existingItem.setImageUrl(request.getImageUrl());
        }
        if (request.getIsAvailable() != null) {
            existingItem.setIsAvailable(request.getIsAvailable());
        }
    }
}
