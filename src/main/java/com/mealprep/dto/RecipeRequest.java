package com.mealprep.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mealprep.entity.DifficultyLevel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RecipeRequest {
    
    private Long id;
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;
    
    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String image;
    
    @Min(value = 0, message = "Prep time must be non-negative")
    private Integer prepTime;
    
    @Min(value = 0, message = "Cook time must be non-negative")
    private Integer cookTime;
    
    @Min(value = 1, message = "Servings must be at least 1")
    private Integer servings;
    
    @DecimalMin(value = "0.0", message = "Rating must be at least 0.0")
    @DecimalMax(value = "5.0", message = "Rating must be at most 5.0")
    private Double rating;
    
    private DifficultyLevel difficulty;
    
    @Size(max = 100, message = "Category must not exceed 100 characters")
    private String category;
    
    private List<String> tags;
    
    @Min(value = 0, message = "Price must be non-negative")
    private Double price;
    
    @Valid
    private NutritionRequest nutrition;
    
    @Valid
    private List<IngredientRequest> ingredients;
    
    @Valid
    private List<StepRequest> steps;
    
    // Constructors
    public RecipeRequest() {}
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getImage() {
        return image;
    }
    
    public void setImage(String image) {
        this.image = image;
    }
    
    public Integer getPrepTime() {
        return prepTime;
    }
    
    public void setPrepTime(Integer prepTime) {
        this.prepTime = prepTime;
    }
    
    public Integer getCookTime() {
        return cookTime;
    }
    
    public void setCookTime(Integer cookTime) {
        this.cookTime = cookTime;
    }
    
    public Integer getServings() {
        return servings;
    }
    
    public void setServings(Integer servings) {
        this.servings = servings;
    }
    
    public Double getRating() {
        return rating;
    }
    
    public void setRating(Double rating) {
        this.rating = rating;
    }
    
    public DifficultyLevel getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(DifficultyLevel difficulty) {
        this.difficulty = difficulty;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public List<String> getTags() {
        return tags;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
    
    public Double getPrice() {
        return price;
    }
    
    public void setPrice(Double price) {
        this.price = price;
    }
    
    public NutritionRequest getNutrition() {
        return nutrition;
    }
    
    public void setNutrition(NutritionRequest nutrition) {
        this.nutrition = nutrition;
    }
    
    public List<IngredientRequest> getIngredients() {
        return ingredients;
    }
    
    public void setIngredients(List<IngredientRequest> ingredients) {
        this.ingredients = ingredients;
    }
    
    public List<StepRequest> getSteps() {
        return steps;
    }
    
    public void setSteps(List<StepRequest> steps) {
        this.steps = steps;
    }
}
