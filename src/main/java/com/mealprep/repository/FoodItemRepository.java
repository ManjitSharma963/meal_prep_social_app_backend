package com.mealprep.repository;

import com.mealprep.entity.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    
    // Find food items by category
    List<FoodItem> findByCategory(String category);
    
    // Find available food items
    List<FoodItem> findByIsAvailableTrue();
    
    // Find food items by category and availability
    List<FoodItem> findByCategoryAndIsAvailableTrue(String category);
    
    // Search food items by name (case-insensitive)
    List<FoodItem> findByNameContainingIgnoreCase(String name);
    
    // Find food items by price range
    List<FoodItem> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    // Find food items by category and price range
    List<FoodItem> findByCategoryAndPriceBetween(String category, BigDecimal minPrice, BigDecimal maxPrice);
    
    // Get all categories
    @Query("SELECT DISTINCT f.category FROM FoodItem f ORDER BY f.category")
    List<String> findAllCategories();
    
    // Search food items with multiple criteria
    @Query("SELECT f FROM FoodItem f WHERE " +
           "(:name IS NULL OR LOWER(f.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
           "AND (:category IS NULL OR f.category = :category) " +
           "AND (:minPrice IS NULL OR f.price >= :minPrice) " +
           "AND (:maxPrice IS NULL OR f.price <= :maxPrice) " +
           "AND (:isAvailable IS NULL OR f.isAvailable = :isAvailable)")
    List<FoodItem> searchFoodItems(@Param("name") String name,
                                  @Param("category") String category,
                                  @Param("minPrice") BigDecimal minPrice,
                                  @Param("maxPrice") BigDecimal maxPrice,
                                  @Param("isAvailable") Boolean isAvailable);
}
