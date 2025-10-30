package com.mealprep.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_items", uniqueConstraints = @UniqueConstraint(columnNames = "product_id"))
@JsonPropertyOrder({"id", "name", "productId", "price", "stock", "unit", "type", "status", "createdAt", "updatedAt", "business"})
public class InventoryItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Long id;
    
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z0-9\\s\\-_&().,']+$", message = "Name must contain only letters, numbers, spaces, and common punctuation")
    @Column(nullable = false)
    @JsonProperty("name")
    private String name;
    
    @NotBlank(message = "Product ID is required")
    @Size(min = 3, max = 50, message = "Product ID must be between 3 and 50 characters")
    @Pattern(regexp = "^[A-Z0-9_]+$", message = "Product ID must contain only uppercase letters, numbers, and underscores")
    @Column(name = "product_id", nullable = false, unique = true)
    @JsonProperty("productId")
    private String productId;
    
    @NotNull(message = "Price is required")
    @PositiveOrZero(message = "Price must be zero or positive")
    @DecimalMax(value = "999999.99", message = "Price must not exceed 999999.99")
    @Digits(integer = 6, fraction = 2, message = "Price must have at most 6 integer digits and 2 decimal places")
    @Column(nullable = false, precision = 10, scale = 2)
    @JsonProperty("price")
    private BigDecimal price;
    
    @NotNull(message = "Stock is required")
    @PositiveOrZero(message = "Stock must be zero or positive")
    @DecimalMax(value = "999999.999", message = "Stock must not exceed 999999.999")
    @Digits(integer = 6, fraction = 3, message = "Stock must have at most 6 integer digits and 3 decimal places")
    @Column(nullable = false, precision = 10, scale = 3)
    @JsonProperty("stock")
    private BigDecimal stock;
    
    @NotBlank(message = "Unit is required")
    @Size(max = 20, message = "Unit must not exceed 20 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]*$", message = "Unit must contain only letters and spaces")
    @Column(nullable = false)
    @JsonProperty("unit")
    private String unit;
    
    @NotBlank(message = "Type is required")
    @Size(max = 50, message = "Type must not exceed 50 characters")
    @Pattern(regexp = "^[A-Z_]+$", message = "Type must contain only uppercase letters and underscores")
    @Column(nullable = false)
    @JsonProperty("type")
    private String type;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @JsonProperty("status")
    private InventoryStatus status;
    
    @PositiveOrZero(message = "Low stock threshold must be zero or positive")
    @DecimalMax(value = "999999.999", message = "Low stock threshold must not exceed 999999.999")
    @Digits(integer = 6, fraction = 3, message = "Low stock threshold must have at most 6 integer digits and 3 decimal places")
    @Column(name = "low_stock_threshold", precision = 10, scale = 3)
    @JsonProperty("lowStockThreshold")
    private BigDecimal lowStockThreshold;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = true)
    private Business business;
    
    // Constructors
    public InventoryItem() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public InventoryItem(String name, String productId, BigDecimal price, BigDecimal stock, String unit, String type) {
        this();
        this.name = name;
        this.productId = productId;
        this.price = price;
        this.stock = stock;
        this.unit = unit;
        this.type = type;
        this.status = stock.compareTo(BigDecimal.ZERO) > 0 ? InventoryStatus.IN_STOCK : InventoryStatus.OUT_OF_STOCK;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public BigDecimal getStock() { return stock; }
    public void setStock(BigDecimal stock) { 
        this.stock = stock; 
        this.status = stock.compareTo(BigDecimal.ZERO) > 0 ? InventoryStatus.IN_STOCK : InventoryStatus.OUT_OF_STOCK;
    }
    
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public InventoryStatus getStatus() { return status; }
    public void setStatus(InventoryStatus status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public Business getBusiness() { return business; }
    public void setBusiness(Business business) { this.business = business; }
    
    public BigDecimal getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(BigDecimal lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
