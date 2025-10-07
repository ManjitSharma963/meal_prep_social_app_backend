package com.mealprep.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class InventorySummaryResponse {
    
    private Long totalItems;
    private Long inStockItems;
    private Long outOfStockItems;
    private Long lowStockItems;
    private BigDecimal totalInventoryValue;
    private List<Map<String, Object>> itemsByType;
    
    // Constructors
    public InventorySummaryResponse() {}
    
    public InventorySummaryResponse(Long totalItems, Long inStockItems, Long outOfStockItems, 
                                  Long lowStockItems, BigDecimal totalInventoryValue, 
                                  List<Map<String, Object>> itemsByType) {
        this.totalItems = totalItems;
        this.inStockItems = inStockItems;
        this.outOfStockItems = outOfStockItems;
        this.lowStockItems = lowStockItems;
        this.totalInventoryValue = totalInventoryValue;
        this.itemsByType = itemsByType;
    }
    
    // Getters and Setters
    public Long getTotalItems() { return totalItems; }
    public void setTotalItems(Long totalItems) { this.totalItems = totalItems; }
    
    public Long getInStockItems() { return inStockItems; }
    public void setInStockItems(Long inStockItems) { this.inStockItems = inStockItems; }
    
    public Long getOutOfStockItems() { return outOfStockItems; }
    public void setOutOfStockItems(Long outOfStockItems) { this.outOfStockItems = outOfStockItems; }
    
    public Long getLowStockItems() { return lowStockItems; }
    public void setLowStockItems(Long lowStockItems) { this.lowStockItems = lowStockItems; }
    
    public BigDecimal getTotalInventoryValue() { return totalInventoryValue; }
    public void setTotalInventoryValue(BigDecimal totalInventoryValue) { this.totalInventoryValue = totalInventoryValue; }
    
    public List<Map<String, Object>> getItemsByType() { return itemsByType; }
    public void setItemsByType(List<Map<String, Object>> itemsByType) { this.itemsByType = itemsByType; }
}
