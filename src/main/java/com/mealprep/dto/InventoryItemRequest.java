package com.mealprep.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InventoryItemRequest {
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotBlank(message = "Product ID is required")
    private String productId;
    
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal price;
    
    @NotNull(message = "Stock is required")
    @PositiveOrZero(message = "Stock must be zero or positive")
    private BigDecimal stock;
    
    @NotBlank(message = "Unit is required")
    private String unit;
    
    @NotBlank(message = "Type is required")
    private String type;
    
    private String status;
    
    @PositiveOrZero(message = "Low stock threshold must be zero or positive")
    private BigDecimal lowStockThreshold;
    
    // Constructors
    public InventoryItemRequest() {}
    
    public InventoryItemRequest(String name, String productId, BigDecimal price, BigDecimal stock, String unit, String type) {
        this.name = name;
        this.productId = productId;
        this.price = price;
        this.stock = stock;
        this.unit = unit;
        this.type = type;
    }
    
    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public BigDecimal getStock() { return stock; }
    public void setStock(BigDecimal stock) { this.stock = stock; }
    
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public BigDecimal getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(BigDecimal lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
}
