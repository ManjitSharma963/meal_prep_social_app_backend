package com.mealprep.service;

import com.mealprep.entity.Ingredient;
import com.mealprep.entity.Business;
import com.mealprep.repository.IngredientRepository;
import com.mealprep.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class IngredientService {
    
    @Autowired
    private IngredientRepository ingredientRepository;
    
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
    
    // Get all ingredients (for current business)
    public List<Ingredient> getAllIngredients() {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return ingredientRepository.findByBusinessId(businessId);
        }
        return new ArrayList<>();
    }
    
    // Get all unique ingredient names (for current business)
    public List<String> getAllIngredientNames() {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return ingredientRepository.findDistinctNamesByBusinessId(businessId);
        }
        return new ArrayList<>();
    }
    
    // Get all unique ingredient names (for all businesses - admin only)
    public List<String> getAllIngredientNamesGlobal() {
        return ingredientRepository.findDistinctNames();
    }
    
    // Get ingredient by ID (only if it belongs to current business)
    public Optional<Ingredient> getIngredientById(Long id) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return ingredientRepository.findById(id)
                    .filter(ingredient -> ingredient.getBusiness() != null && ingredient.getBusiness().getId().equals(businessId));
        }
        return Optional.empty();
    }
    
    // Search ingredients by name (for current business)
    public List<Ingredient> searchIngredientsByName(String name) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return ingredientRepository.findByNameContainingIgnoreCaseAndBusinessId(name, businessId);
        }
        return new ArrayList<>();
    }
    
    // Get ingredients by recipe ID (for current business)
    public List<Ingredient> getIngredientsByRecipeId(Long recipeId) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return ingredientRepository.findByRecipeIdAndBusinessId(recipeId, businessId);
        }
        return new ArrayList<>();
    }
    
    // Create ingredient
    public Ingredient createIngredient(Ingredient ingredient) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            throw new RuntimeException("Business ID not found in token");
        }
        
        // Assign business to the ingredient
        Business business = new Business();
        business.setId(businessId);
        ingredient.setBusiness(business);
        
        return ingredientRepository.save(ingredient);
    }
    
    // Update ingredient (only if it belongs to current business)
    public Optional<Ingredient> updateIngredient(Long id, Ingredient ingredientDetails) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return ingredientRepository.findById(id)
                    .filter(ingredient -> ingredient.getBusiness() != null && ingredient.getBusiness().getId().equals(businessId))
                    .map(existingIngredient -> {
                        existingIngredient.setName(ingredientDetails.getName());
                        existingIngredient.setQuantity(ingredientDetails.getQuantity());
                        existingIngredient.setUnit(ingredientDetails.getUnit());
                        return ingredientRepository.save(existingIngredient);
                    });
        }
        return Optional.empty();
    }
    
    // Delete ingredient (only if it belongs to current business)
    public boolean deleteIngredient(Long id) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return ingredientRepository.findById(id)
                    .filter(ingredient -> ingredient.getBusiness() != null && ingredient.getBusiness().getId().equals(businessId))
                    .map(ingredient -> {
                        ingredientRepository.deleteById(id);
                        return true;
                    })
                    .orElse(false);
        }
        return false;
    }
    
    // Fix existing ingredients by assigning them to current business (Admin only)
    public String fixIngredientsBusinessId() {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            return "Business ID not found in token";
        }
        
        try {
            // Get all ingredients without business_id
            List<Ingredient> ingredientsWithoutBusiness = ingredientRepository.findAll().stream()
                    .filter(ingredient -> ingredient.getBusiness() == null)
                    .collect(java.util.stream.Collectors.toList());
            
            if (ingredientsWithoutBusiness.isEmpty()) {
                return "No ingredients found without business_id";
            }
            
            // Assign business to ingredients
            Business business = new Business();
            business.setId(businessId);
            
            int updatedCount = 0;
            for (Ingredient ingredient : ingredientsWithoutBusiness) {
                ingredient.setBusiness(business);
                ingredientRepository.save(ingredient);
                updatedCount++;
            }
            
            return "Successfully updated " + updatedCount + " ingredients with business_id: " + businessId;
            
        } catch (Exception e) {
            return "Error fixing ingredients: " + e.getMessage();
        }
    }
}
