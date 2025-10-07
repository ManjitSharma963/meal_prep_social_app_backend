package com.mealprep.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "businesses", uniqueConstraints = @UniqueConstraint(columnNames = "businessName"))
public class Business {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Business name is required")
    @Size(min = 2, max = 100, message = "Business name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z0-9\\s\\-_&().,']+$", message = "Business name must contain only letters, numbers, spaces, and common punctuation")
    @Column(unique = true, nullable = false)
    private String businessName;
    
    @Size(max = 1000, message = "Business description must not exceed 1000 characters")
    private String businessDescription;
    
    @Size(max = 50, message = "Business type must not exceed 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]*$", message = "Business type must contain only letters and spaces")
    private String businessType; // Restaurant, Cafe, Food Truck, etc.
    
    @Size(max = 200, message = "Business address must not exceed 200 characters")
    private String businessAddress;
    
    @Size(max = 15, message = "Business phone must not exceed 15 characters")
    @Pattern(regexp = "^[0-9\\s\\-+().]*$|^$", message = "Business phone must contain only numbers, spaces, and phone symbols or be empty")
    private String businessPhone;
    
    @Size(max = 100, message = "Business email must not exceed 100 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$|^$", message = "Business email must be a valid email format or empty")
    private String businessEmail;
    
    @Size(max = 200, message = "Business website must not exceed 200 characters")
    private String businessWebsite;
    
    @Enumerated(EnumType.STRING)
    private BusinessStatus status = BusinessStatus.ACTIVE;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    
    // Constructors
    public Business() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public Business(String businessName, String businessDescription, String businessType, 
                   String businessAddress, String businessPhone, String businessEmail, String businessWebsite) {
        this();
        this.businessName = businessName;
        this.businessDescription = businessDescription;
        this.businessType = businessType;
        this.businessAddress = businessAddress;
        this.businessPhone = businessPhone;
        this.businessEmail = businessEmail;
        this.businessWebsite = businessWebsite;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getBusinessName() {
        return businessName;
    }
    
    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }
    
    public String getBusinessDescription() {
        return businessDescription;
    }
    
    public void setBusinessDescription(String businessDescription) {
        this.businessDescription = businessDescription;
    }
    
    public String getBusinessType() {
        return businessType;
    }
    
    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }
    
    public String getBusinessAddress() {
        return businessAddress;
    }
    
    public void setBusinessAddress(String businessAddress) {
        this.businessAddress = businessAddress;
    }
    
    public String getBusinessPhone() {
        return businessPhone;
    }
    
    public void setBusinessPhone(String businessPhone) {
        this.businessPhone = businessPhone;
    }
    
    public String getBusinessEmail() {
        return businessEmail;
    }
    
    public void setBusinessEmail(String businessEmail) {
        this.businessEmail = businessEmail;
    }
    
    public String getBusinessWebsite() {
        return businessWebsite;
    }
    
    public void setBusinessWebsite(String businessWebsite) {
        this.businessWebsite = businessWebsite;
    }
    
    public BusinessStatus getStatus() {
        return status;
    }
    
    public void setStatus(BusinessStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    
}
