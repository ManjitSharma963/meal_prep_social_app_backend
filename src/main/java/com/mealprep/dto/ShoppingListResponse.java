package com.mealprep.dto;

import java.util.List;

public class ShoppingListResponse {
    
    private List<ShoppingListItem> ingredients;
    private int totalRecipes;
    private int totalIngredients;
    
    // Constructors
    public ShoppingListResponse() {}
    
    public ShoppingListResponse(List<ShoppingListItem> ingredients, int totalRecipes, int totalIngredients) {
        this.ingredients = ingredients;
        this.totalRecipes = totalRecipes;
        this.totalIngredients = totalIngredients;
    }
    
    // Getters and Setters
    public List<ShoppingListItem> getIngredients() {
        return ingredients;
    }
    
    public void setIngredients(List<ShoppingListItem> ingredients) {
        this.ingredients = ingredients;
    }
    
    public int getTotalRecipes() {
        return totalRecipes;
    }
    
    public void setTotalRecipes(int totalRecipes) {
        this.totalRecipes = totalRecipes;
    }
    
    public int getTotalIngredients() {
        return totalIngredients;
    }
    
    public void setTotalIngredients(int totalIngredients) {
        this.totalIngredients = totalIngredients;
    }
}
