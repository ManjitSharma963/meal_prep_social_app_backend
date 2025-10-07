package com.mealprep.dto;

import java.math.BigDecimal;

public class OrderItemSummary {
    
    private Long id;
    private RecipeSummary recipe;
    private Integer quantity;
    private BigDecimal itemTotal;
    
    // Constructors
    public OrderItemSummary() {}
    
    public OrderItemSummary(Long id, RecipeSummary recipe, Integer quantity, BigDecimal itemTotal) {
        this.id = id;
        this.recipe = recipe;
        this.quantity = quantity;
        this.itemTotal = itemTotal;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public RecipeSummary getRecipe() {
        return recipe;
    }
    
    public void setRecipe(RecipeSummary recipe) {
        this.recipe = recipe;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getItemTotal() {
        return itemTotal;
    }
    
    public void setItemTotal(BigDecimal itemTotal) {
        this.itemTotal = itemTotal;
    }
}
