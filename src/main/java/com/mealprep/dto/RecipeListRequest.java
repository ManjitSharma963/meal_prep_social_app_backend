package com.mealprep.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class RecipeListRequest {
    
    @NotEmpty(message = "Recipes list cannot be empty")
    @Valid
    private List<RecipeRequest> recipes;
    
    // Constructors
    public RecipeListRequest() {}
    
    public RecipeListRequest(List<RecipeRequest> recipes) {
        this.recipes = recipes;
    }
    
    // Getters and Setters
    public List<RecipeRequest> getRecipes() {
        return recipes;
    }
    
    public void setRecipes(List<RecipeRequest> recipes) {
        this.recipes = recipes;
    }
}
