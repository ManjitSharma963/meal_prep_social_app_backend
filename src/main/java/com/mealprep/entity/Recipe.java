package com.mealprep.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.List;

@Entity
@Table(name = "recipes", uniqueConstraints = @UniqueConstraint(columnNames = "title"))
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Recipe {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    
    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String image;
    
    @Min(value = 0, message = "Prep time must be non-negative")
    @Max(value = 999, message = "Prep time must not exceed 999 minutes")
    private Integer prepTime;
    
    @Min(value = 0, message = "Cook time must be non-negative")
    @Max(value = 999, message = "Cook time must not exceed 999 minutes")
    private Integer cookTime;
    
    @Min(value = 1, message = "Servings must be at least 1")
    @Max(value = 50, message = "Servings must not exceed 50")
    private Integer servings;
    
    @DecimalMin(value = "0.0", message = "Rating must be at least 0.0")
    @DecimalMax(value = "5.0", message = "Rating must be at most 5.0")
    private Double rating;
    
    @Enumerated(EnumType.STRING)
    private DifficultyLevel difficulty;
    
    @Size(max = 100, message = "Category must not exceed 100 characters")
    private String category;
    
    @ElementCollection
    @CollectionTable(name = "recipe_tags", joinColumns = @JoinColumn(name = "recipe_id"))
    @Column(name = "tag")
    private List<String> tags;
    
    @DecimalMin(value = "0.0", message = "Price must be non-negative")
    @DecimalMax(value = "9999.99", message = "Price must not exceed 9999.99")
    @Digits(integer = 4, fraction = 2, message = "Price must have at most 4 integer digits and 2 decimal places")
    private Double price;
    
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "nutrition_id")
    private Nutrition nutrition;
    
    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Ingredient> ingredients;
    
    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Step> steps;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = true)
    private Business business;
    
    // Constructors
    public Recipe() {}
    
    public Recipe(String title, String description, String image, Integer prepTime, 
                  Integer cookTime, Integer servings, Double rating, DifficultyLevel difficulty, 
                  String category, List<String> tags, Double price, Nutrition nutrition, 
                  List<Ingredient> ingredients, List<Step> steps) {
        this.title = title;
        this.description = description;
        this.image = image;
        this.prepTime = prepTime;
        this.cookTime = cookTime;
        this.servings = servings;
        this.rating = rating;
        this.difficulty = difficulty;
        this.category = category;
        this.tags = tags;
        this.price = price;
        this.nutrition = nutrition;
        this.ingredients = ingredients;
        this.steps = steps;
    }
    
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
    
    public Nutrition getNutrition() {
        return nutrition;
    }
    
    public void setNutrition(Nutrition nutrition) {
        this.nutrition = nutrition;
    }
    
    public List<Ingredient> getIngredients() {
        return ingredients;
    }
    
    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = ingredients;
    }
    
    public List<Step> getSteps() {
        return steps;
    }
    
    public void setSteps(List<Step> steps) {
        this.steps = steps;
    }
    
    public Business getBusiness() {
        return business;
    }

    public void setBusiness(Business business) {
        this.business = business;
    }
}