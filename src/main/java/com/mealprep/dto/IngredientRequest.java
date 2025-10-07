package com.mealprep.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IngredientRequest {
    
    @NotBlank(message = "Ingredient name is required")
    @Size(max = 255, message = "Ingredient name must not exceed 255 characters")
    private String name;
    
    @NotBlank(message = "Quantity is required")
    @Size(max = 100, message = "Quantity must not exceed 100 characters")
    private String quantity;
    
    @Size(max = 50, message = "Unit must not exceed 50 characters")
    private String unit;
    
    // Constructors
    public IngredientRequest() {}
    
    public IngredientRequest(String name, String quantity, String unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getQuantity() {
        return quantity;
    }
    
    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }
    
    public String getUnit() {
        return unit;
    }
    
    public void setUnit(String unit) {
        this.unit = unit;
    }
}
