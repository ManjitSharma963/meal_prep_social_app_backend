package com.mealprep.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public class MonthlySalesResponse {
    
    @JsonProperty("month")
    private String month;
    
    @JsonProperty("monthNumber")
    private int monthNumber;
    
    @JsonProperty("year")
    private int year;
    
    @JsonProperty("totalSales")
    private BigDecimal totalSales;
    
    @JsonProperty("totalOrders")
    private Long totalOrders;
    
    @JsonProperty("averageOrderValue")
    private BigDecimal averageOrderValue;
    
    @JsonProperty("businessId")
    private Long businessId;
    
    // Constructors
    public MonthlySalesResponse() {}
    
    public MonthlySalesResponse(String month, int monthNumber, int year, BigDecimal totalSales, 
                              Long totalOrders, BigDecimal averageOrderValue, Long businessId) {
        this.month = month;
        this.monthNumber = monthNumber;
        this.year = year;
        this.totalSales = totalSales;
        this.totalOrders = totalOrders;
        this.averageOrderValue = averageOrderValue;
        this.businessId = businessId;
    }
    
    // Getters and Setters
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    
    public int getMonthNumber() { return monthNumber; }
    public void setMonthNumber(int monthNumber) { this.monthNumber = monthNumber; }
    
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    
    public BigDecimal getTotalSales() { return totalSales; }
    public void setTotalSales(BigDecimal totalSales) { this.totalSales = totalSales; }
    
    public Long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }
    
    public BigDecimal getAverageOrderValue() { return averageOrderValue; }
    public void setAverageOrderValue(BigDecimal averageOrderValue) { this.averageOrderValue = averageOrderValue; }
    
    public Long getBusinessId() { return businessId; }
    public void setBusinessId(Long businessId) { this.businessId = businessId; }
}
