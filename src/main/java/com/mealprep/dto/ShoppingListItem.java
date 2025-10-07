package com.mealprep.dto;

import java.util.List;

public class ShoppingListItem {
    
    private String name;
    private String totalQuantity;
    private String unit;
    private List<String> recipes; // Which recipes use this ingredient
    private int usageCount; // How many recipes use this ingredient
    
    // Constructors
    public ShoppingListItem() {}
    
    public ShoppingListItem(String name, String totalQuantity, String unit, List<String> recipes, int usageCount) {
        this.name = name;
        this.totalQuantity = totalQuantity;
        this.unit = unit;
        this.recipes = recipes;
        this.usageCount = usageCount;
    }
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getTotalQuantity() {
        return totalQuantity;
    }
    
    public void setTotalQuantity(String totalQuantity) {
        this.totalQuantity = totalQuantity;
    }
    
    public String getUnit() {
        return unit;
    }
    
    public void setUnit(String unit) {
        this.unit = unit;
    }
    
    public List<String> getRecipes() {
        return recipes;
    }
    
    public void setRecipes(List<String> recipes) {
        this.recipes = recipes;
    }
    
    public int getUsageCount() {
        return usageCount;
    }
    
    public void setUsageCount(int usageCount) {
        this.usageCount = usageCount;
    }
}
