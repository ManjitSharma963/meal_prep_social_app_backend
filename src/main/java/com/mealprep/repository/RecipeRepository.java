package com.mealprep.repository;

import com.mealprep.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    
    // Find all recipes
    List<Recipe> findAll();
    
    // Find all recipes with nutrition data only
    @Query("SELECT DISTINCT r FROM Recipe r LEFT JOIN FETCH r.nutrition")
    List<Recipe> findAllWithNutrition();
    
    // Find all recipes by business
    List<Recipe> findByBusinessId(Long businessId);
    
    // Find all recipes with nutrition data by business
    @Query("SELECT DISTINCT r FROM Recipe r LEFT JOIN FETCH r.nutrition WHERE r.business.id = :businessId")
    List<Recipe> findByBusinessIdWithNutrition(@Param("businessId") Long businessId);
    
    // Find recipe by ID with nutrition data only
    @Query("SELECT r FROM Recipe r LEFT JOIN FETCH r.nutrition WHERE r.id = :id")
    Optional<Recipe> findByIdWithNutrition(@Param("id") Long id);
    
    // Find recipe by ID
    Optional<Recipe> findById(Long id);
    
    // Find recipes by category
    List<Recipe> findByCategory(String category);
    
    // Find recipes by category and business
    List<Recipe> findByCategoryAndBusinessId(String category, Long businessId);
    
    // Find recipes by difficulty level
    List<Recipe> findByDifficulty(com.mealprep.entity.DifficultyLevel difficulty);
    
    // Find recipes by difficulty level and business
    List<Recipe> findByDifficultyAndBusinessId(com.mealprep.entity.DifficultyLevel difficulty, Long businessId);
    
    // Find recipes by title containing (case-insensitive)
    List<Recipe> findByTitleContainingIgnoreCase(String title);
    
    // Find recipes by title containing and business
    List<Recipe> findByTitleContainingIgnoreCaseAndBusinessId(String title, Long businessId);
    
    // Find recipe by exact title (for duplicate checking)
    Optional<Recipe> findByTitle(String title);
    
    // Find recipe by exact title and business
    Optional<Recipe> findByTitleAndBusinessId(String title, Long businessId);
    
    // Find recipes by tags containing
    @Query("SELECT r FROM Recipe r JOIN r.tags t WHERE t = :tag")
    List<Recipe> findByTag(@Param("tag") String tag);
    
    // Find recipes by rating greater than or equal to
    List<Recipe> findByRatingGreaterThanEqual(Double rating);
    
    // Find recipes by price range
    List<Recipe> findByPriceBetween(Double minPrice, Double maxPrice);
    
    // Find recipes by prep time less than or equal to
    List<Recipe> findByPrepTimeLessThanEqual(Integer prepTime);
    
    // Find recipes by cook time less than or equal to
    List<Recipe> findByCookTimeLessThanEqual(Integer cookTime);
    
    // Find recipes by servings
    List<Recipe> findByServings(Integer servings);
    
    // Search recipes by multiple criteria
    @Query("SELECT DISTINCT r FROM Recipe r " +
           "WHERE (:title IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
           "AND (:category IS NULL OR r.category = :category) " +
           "AND (:difficulty IS NULL OR r.difficulty = :difficulty) " +
           "AND (:minRating IS NULL OR r.rating >= :minRating) " +
           "AND (:maxPrice IS NULL OR r.price <= :maxPrice)")
    List<Recipe> searchRecipes(@Param("title") String title,
                              @Param("category") String category,
                              @Param("difficulty") com.mealprep.entity.DifficultyLevel difficulty,
                              @Param("minRating") Double minRating,
                              @Param("maxPrice") Double maxPrice);
    
    // Search recipes by multiple criteria and business
    @Query("SELECT DISTINCT r FROM Recipe r " +
           "WHERE r.business.id = :businessId " +
           "AND (:title IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
           "AND (:category IS NULL OR r.category = :category) " +
           "AND (:difficulty IS NULL OR r.difficulty = :difficulty) " +
           "AND (:minRating IS NULL OR r.rating >= :minRating) " +
           "AND (:maxPrice IS NULL OR r.price <= :maxPrice)")
    List<Recipe> searchRecipesByBusiness(@Param("title") String title,
                                        @Param("category") String category,
                                        @Param("difficulty") com.mealprep.entity.DifficultyLevel difficulty,
                                        @Param("minRating") Double minRating,
                                        @Param("maxPrice") Double maxPrice,
                                        @Param("businessId") Long businessId);
    
    // Get all recipes with ingredients for shopping list
    @Query("SELECT DISTINCT r FROM Recipe r LEFT JOIN FETCH r.ingredients")
    List<Recipe> findAllWithIngredients();
    
    // Get all recipes with ingredients for shopping list by business
    @Query("SELECT DISTINCT r FROM Recipe r LEFT JOIN FETCH r.ingredients WHERE r.business.id = :businessId")
    List<Recipe> findByBusinessIdWithIngredients(@Param("businessId") Long businessId);
}
