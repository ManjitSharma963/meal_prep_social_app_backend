package com.mealprep.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;

@Entity
@Table(name = "nutrition")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Nutrition {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @DecimalMin(value = "0.0", message = "Calories must be non-negative")
    private Double calories;
    
    @DecimalMin(value = "0.0", message = "Protein must be non-negative")
    private Double protein;
    
    @DecimalMin(value = "0.0", message = "Carbs must be non-negative")
    private Double carbs;
    
    @DecimalMin(value = "0.0", message = "Fat must be non-negative")
    private Double fat;
    
    @DecimalMin(value = "0.0", message = "Fiber must be non-negative")
    private Double fiber;
    
    // Constructors
    public Nutrition() {}
    
    public Nutrition(Double calories, Double protein, Double carbs, Double fat, Double fiber) {
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.fiber = fiber;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Double getCalories() {
        return calories;
    }
    
    public void setCalories(Double calories) {
        this.calories = calories;
    }
    
    public Double getProtein() {
        return protein;
    }
    
    public void setProtein(Double protein) {
        this.protein = protein;
    }
    
    public Double getCarbs() {
        return carbs;
    }
    
    public void setCarbs(Double carbs) {
        this.carbs = carbs;
    }
    
    public Double getFat() {
        return fat;
    }
    
    public void setFat(Double fat) {
        this.fat = fat;
    }
    
    public Double getFiber() {
        return fiber;
    }
    
    public void setFiber(Double fiber) {
        this.fiber = fiber;
    }
}
