package com.mealprep.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;

public class DailySalesResponse {
    
    @JsonProperty("date")
    private LocalDate date;
    
    @JsonProperty("totalSales")
    private BigDecimal totalSales;
    
    @JsonProperty("totalOrders")
    private Long totalOrders;
    
    @JsonProperty("averageOrderValue")
    private BigDecimal averageOrderValue;
    
    @JsonProperty("businessId")
    private Long businessId;
    
    // Constructors
    public DailySalesResponse() {}
    
    public DailySalesResponse(LocalDate date, BigDecimal totalSales, Long totalOrders, 
                           BigDecimal averageOrderValue, Long businessId) {
        this.date = date;
        this.totalSales = totalSales;
        this.totalOrders = totalOrders;
        this.averageOrderValue = averageOrderValue;
        this.businessId = businessId;
    }
    
    // Getters and Setters
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public BigDecimal getTotalSales() { return totalSales; }
    public void setTotalSales(BigDecimal totalSales) { this.totalSales = totalSales; }
    
    public Long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }
    
    public BigDecimal getAverageOrderValue() { return averageOrderValue; }
    public void setAverageOrderValue(BigDecimal averageOrderValue) { this.averageOrderValue = averageOrderValue; }
    
    public Long getBusinessId() { return businessId; }
    public void setBusinessId(Long businessId) { this.businessId = businessId; }
}
