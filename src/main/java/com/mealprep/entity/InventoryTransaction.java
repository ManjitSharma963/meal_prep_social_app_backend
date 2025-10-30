package com.mealprep.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_transactions")
public class InventoryTransaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Long id;
    
    @NotBlank(message = "Transaction type is required")
    @Column(name = "transaction_type", nullable = false)
    @JsonProperty("transactionType")
    private String transactionType; // ORDER_DEDUCTION, MANUAL_ADJUSTMENT, STOCK_IN, etc.
    
    @NotBlank(message = "Recipe name is required")
    @Column(name = "recipe_name", nullable = false)
    @JsonProperty("recipeName")
    private String recipeName;
    
    @NotBlank(message = "Ingredient name is required")
    @Column(name = "ingredient_name", nullable = false)
    @JsonProperty("ingredientName")
    private String ingredientName;
    
    @NotNull(message = "Quantity deducted is required")
    @PositiveOrZero(message = "Quantity deducted must be zero or positive")
    @Column(name = "quantity_deducted", nullable = false, precision = 10, scale = 2)
    @JsonProperty("quantityDeducted")
    private BigDecimal quantityDeducted;
    
    @Column(name = "unit", nullable = false)
    @JsonProperty("unit")
    private String unit;
    
    @NotNull(message = "Order ID is required")
    @Column(name = "order_id", nullable = false)
    @JsonProperty("orderId")
    private Long orderId;
    
    @Column(name = "servings_ordered")
    @JsonProperty("servingsOrdered")
    private Integer servingsOrdered;
    
    @Column(name = "recipe_servings")
    @JsonProperty("recipeServings")
    private Integer recipeServings;
    
    @Column(name = "per_serving_quantity", precision = 10, scale = 2)
    @JsonProperty("perServingQuantity")
    private BigDecimal perServingQuantity;
    
    @Column(name = "stock_before", precision = 10, scale = 2)
    @JsonProperty("stockBefore")
    private BigDecimal stockBefore;
    
    @Column(name = "stock_after", precision = 10, scale = 2)
    @JsonProperty("stockAfter")
    private BigDecimal stockAfter;
    
    @Column(name = "low_stock_alert", nullable = false)
    @JsonProperty("lowStockAlert")
    private Boolean lowStockAlert = false;
    
    @Column(name = "transaction_date", nullable = false)
    @JsonProperty("transactionDate")
    private LocalDateTime transactionDate;
    
    @Column(name = "notes", length = 500)
    @JsonProperty("notes")
    private String notes;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_item_id")
    @JsonProperty("inventoryItem")
    private InventoryItem inventoryItem;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = true)
    @JsonProperty("business")
    private Business business;
    
    // Constructors
    public InventoryTransaction() {
        this.transactionDate = LocalDateTime.now();
    }
    
    public InventoryTransaction(String transactionType, String recipeName, String ingredientName,
                              BigDecimal quantityDeducted, String unit, Long orderId,
                              Integer servingsOrdered, Integer recipeServings,
                              BigDecimal perServingQuantity, BigDecimal stockBefore,
                              BigDecimal stockAfter, Boolean lowStockAlert, String notes) {
        this();
        this.transactionType = transactionType;
        this.recipeName = recipeName;
        this.ingredientName = ingredientName;
        this.quantityDeducted = quantityDeducted;
        this.unit = unit;
        this.orderId = orderId;
        this.servingsOrdered = servingsOrdered;
        this.recipeServings = recipeServings;
        this.perServingQuantity = perServingQuantity;
        this.stockBefore = stockBefore;
        this.stockAfter = stockAfter;
        this.lowStockAlert = lowStockAlert;
        this.notes = notes;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
    
    public String getRecipeName() { return recipeName; }
    public void setRecipeName(String recipeName) { this.recipeName = recipeName; }
    
    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }
    
    public BigDecimal getQuantityDeducted() { return quantityDeducted; }
    public void setQuantityDeducted(BigDecimal quantityDeducted) { this.quantityDeducted = quantityDeducted; }
    
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    
    public Integer getServingsOrdered() { return servingsOrdered; }
    public void setServingsOrdered(Integer servingsOrdered) { this.servingsOrdered = servingsOrdered; }
    
    public Integer getRecipeServings() { return recipeServings; }
    public void setRecipeServings(Integer recipeServings) { this.recipeServings = recipeServings; }
    
    public BigDecimal getPerServingQuantity() { return perServingQuantity; }
    public void setPerServingQuantity(BigDecimal perServingQuantity) { this.perServingQuantity = perServingQuantity; }
    
    public BigDecimal getStockBefore() { return stockBefore; }
    public void setStockBefore(BigDecimal stockBefore) { this.stockBefore = stockBefore; }
    
    public BigDecimal getStockAfter() { return stockAfter; }
    public void setStockAfter(BigDecimal stockAfter) { this.stockAfter = stockAfter; }
    
    public Boolean getLowStockAlert() { return lowStockAlert; }
    public void setLowStockAlert(Boolean lowStockAlert) { this.lowStockAlert = lowStockAlert; }
    
    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public InventoryItem getInventoryItem() { return inventoryItem; }
    public void setInventoryItem(InventoryItem inventoryItem) { this.inventoryItem = inventoryItem; }
    
    public Business getBusiness() { return business; }
    public void setBusiness(Business business) { this.business = business; }
}
