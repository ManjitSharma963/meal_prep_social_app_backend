package com.mealprep.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public class SalesSummaryResponse {
    
    @JsonProperty("totalSales")
    private BigDecimal totalSales;
    
    @JsonProperty("totalOrders")
    private Long totalOrders;
    
    @JsonProperty("averageOrderValue")
    private BigDecimal averageOrderValue;
    
    @JsonProperty("todaySales")
    private BigDecimal todaySales;
    
    @JsonProperty("todayOrders")
    private Long todayOrders;
    
    @JsonProperty("thisMonthSales")
    private BigDecimal thisMonthSales;
    
    @JsonProperty("thisMonthOrders")
    private Long thisMonthOrders;
    
    @JsonProperty("thisYearSales")
    private BigDecimal thisYearSales;
    
    @JsonProperty("thisYearOrders")
    private Long thisYearOrders;
    
    @JsonProperty("businessId")
    private Long businessId;
    
    // Constructors
    public SalesSummaryResponse() {}
    
    public SalesSummaryResponse(BigDecimal totalSales, Long totalOrders, BigDecimal averageOrderValue,
                              BigDecimal todaySales, Long todayOrders,
                              BigDecimal thisMonthSales, Long thisMonthOrders,
                              BigDecimal thisYearSales, Long thisYearOrders,
                              Long businessId) {
        this.totalSales = totalSales;
        this.totalOrders = totalOrders;
        this.averageOrderValue = averageOrderValue;
        this.todaySales = todaySales;
        this.todayOrders = todayOrders;
        this.thisMonthSales = thisMonthSales;
        this.thisMonthOrders = thisMonthOrders;
        this.thisYearSales = thisYearSales;
        this.thisYearOrders = thisYearOrders;
        this.businessId = businessId;
    }
    
    // Getters and Setters
    public BigDecimal getTotalSales() { return totalSales; }
    public void setTotalSales(BigDecimal totalSales) { this.totalSales = totalSales; }
    
    public Long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }
    
    public BigDecimal getAverageOrderValue() { return averageOrderValue; }
    public void setAverageOrderValue(BigDecimal averageOrderValue) { this.averageOrderValue = averageOrderValue; }
    
    public BigDecimal getTodaySales() { return todaySales; }
    public void setTodaySales(BigDecimal todaySales) { this.todaySales = todaySales; }
    
    public Long getTodayOrders() { return todayOrders; }
    public void setTodayOrders(Long todayOrders) { this.todayOrders = todayOrders; }
    
    public BigDecimal getThisMonthSales() { return thisMonthSales; }
    public void setThisMonthSales(BigDecimal thisMonthSales) { this.thisMonthSales = thisMonthSales; }
    
    public Long getThisMonthOrders() { return thisMonthOrders; }
    public void setThisMonthOrders(Long thisMonthOrders) { this.thisMonthOrders = thisMonthOrders; }
    
    public BigDecimal getThisYearSales() { return thisYearSales; }
    public void setThisYearSales(BigDecimal thisYearSales) { this.thisYearSales = thisYearSales; }
    
    public Long getThisYearOrders() { return thisYearOrders; }
    public void setThisYearOrders(Long thisYearOrders) { this.thisYearOrders = thisYearOrders; }
    
    public Long getBusinessId() { return businessId; }
    public void setBusinessId(Long businessId) { this.businessId = businessId; }
}
