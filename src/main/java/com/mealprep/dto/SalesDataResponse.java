package com.mealprep.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SalesDataResponse {
    
    @JsonProperty("totalSales")
    private BigDecimal totalSales;
    
    @JsonProperty("totalOrders")
    private Long totalOrders;
    
    @JsonProperty("averageOrderValue")
    private BigDecimal averageOrderValue;
    
    @JsonProperty("startDate")
    private LocalDateTime startDate;
    
    @JsonProperty("endDate")
    private LocalDateTime endDate;
    
    @JsonProperty("businessId")
    private Long businessId;
    
    // Constructors
    public SalesDataResponse() {}
    
    public SalesDataResponse(BigDecimal totalSales, Long totalOrders, BigDecimal averageOrderValue, 
                           LocalDateTime startDate, LocalDateTime endDate, Long businessId) {
        this.totalSales = totalSales;
        this.totalOrders = totalOrders;
        this.averageOrderValue = averageOrderValue;
        this.startDate = startDate;
        this.endDate = endDate;
        this.businessId = businessId;
    }
    
    // Getters and Setters
    public BigDecimal getTotalSales() { return totalSales; }
    public void setTotalSales(BigDecimal totalSales) { this.totalSales = totalSales; }
    
    public Long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }
    
    public BigDecimal getAverageOrderValue() { return averageOrderValue; }
    public void setAverageOrderValue(BigDecimal averageOrderValue) { this.averageOrderValue = averageOrderValue; }
    
    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
    
    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
    
    public Long getBusinessId() { return businessId; }
    public void setBusinessId(Long businessId) { this.businessId = businessId; }
}
