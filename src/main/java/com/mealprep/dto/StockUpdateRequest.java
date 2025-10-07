package com.mealprep.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public class StockUpdateRequest {
    
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal price;
    
    @NotNull(message = "Stock is required")
    @PositiveOrZero(message = "Stock must be zero or positive")
    private BigDecimal stock;
    
    @NotNull(message = "Unit is required")
    private String unit;
    
    // Constructors
    public StockUpdateRequest() {}
    
    public StockUpdateRequest(BigDecimal price, BigDecimal stock, String unit) {
        this.price = price;
        this.stock = stock;
        this.unit = unit;
    }
    
    // Getters and Setters
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public BigDecimal getStock() { return stock; }
    public void setStock(BigDecimal stock) { this.stock = stock; }
    
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}
