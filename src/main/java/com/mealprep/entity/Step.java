package com.mealprep.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "steps")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Step {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Step text is required")
    @Size(min = 10, max = 2000, message = "Step text must be between 10 and 2000 characters")
    private String text;
    
    @Size(max = 50, message = "Heat must not exceed 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9\\s]*$", message = "Heat must contain only letters, numbers, and spaces")
    private String heat;
    
    @Size(max = 50, message = "Temperature must not exceed 50 characters")
    @Pattern(regexp = "^[0-9\\s°CF-]*$", message = "Temperature must contain only numbers, spaces, and temperature symbols")
    private String temperature;
    
    @Size(max = 50, message = "Time must not exceed 50 characters")
    @Pattern(regexp = "^[0-9\\s:.-]*$", message = "Time must contain only numbers, spaces, colons, dots, and dashes")
    private String time;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id")
    @JsonIgnore
    private Recipe recipe;
    
    // Constructors
    public Step() {}
    
    public Step(String text, String heat, String temperature, String time) {
        this.text = text;
        this.heat = heat;
        this.temperature = temperature;
        this.time = time;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public String getHeat() {
        return heat;
    }
    
    public void setHeat(String heat) {
        this.heat = heat;
    }
    
    public String getTemperature() {
        return temperature;
    }
    
    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }
    
    public String getTime() {
        return time;
    }
    
    public void setTime(String time) {
        this.time = time;
    }
    
    public Recipe getRecipe() {
        return recipe;
    }
    
    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;
    }
}
