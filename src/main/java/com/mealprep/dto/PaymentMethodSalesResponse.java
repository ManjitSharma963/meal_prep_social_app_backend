package com.mealprep.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mealprep.entity.PaymentMethod;
import java.math.BigDecimal;

public class PaymentMethodSalesResponse {
    
    @JsonProperty("paymentMethod")
    private PaymentMethod paymentMethod;
    
    @JsonProperty("totalSales")
    private BigDecimal totalSales;
    
    @JsonProperty("totalOrders")
    private Long totalOrders;
    
    @JsonProperty("averageOrderValue")
    private BigDecimal averageOrderValue;
    
    @JsonProperty("percentage")
    private BigDecimal percentage;
    
    @JsonProperty("businessId")
    private Long businessId;
    
    // Constructors
    public PaymentMethodSalesResponse() {}
    
    public PaymentMethodSalesResponse(PaymentMethod paymentMethod, BigDecimal totalSales, 
                                    Long totalOrders, BigDecimal averageOrderValue, 
                                    BigDecimal percentage, Long businessId) {
        this.paymentMethod = paymentMethod;
        this.totalSales = totalSales;
        this.totalOrders = totalOrders;
        this.averageOrderValue = averageOrderValue;
        this.percentage = percentage;
        this.businessId = businessId;
    }
    
    // Getters and Setters
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public BigDecimal getTotalSales() { return totalSales; }
    public void setTotalSales(BigDecimal totalSales) { this.totalSales = totalSales; }
    
    public Long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }
    
    public BigDecimal getAverageOrderValue() { return averageOrderValue; }
    public void setAverageOrderValue(BigDecimal averageOrderValue) { this.averageOrderValue = averageOrderValue; }
    
    public BigDecimal getPercentage() { return percentage; }
    public void setPercentage(BigDecimal percentage) { this.percentage = percentage; }
    
    public Long getBusinessId() { return businessId; }
    public void setBusinessId(Long businessId) { this.businessId = businessId; }
}
