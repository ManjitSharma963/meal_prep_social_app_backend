package com.mealprep.repository;

import com.mealprep.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    // Find order items by recipe ID
    List<OrderItem> findByRecipeId(Long recipeId);
    
    // Check if recipe is referenced by any order items
    boolean existsByRecipeId(Long recipeId);
    
    // Count order items by recipe ID
    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.recipe.id = :recipeId")
    long countByRecipeId(@Param("recipeId") Long recipeId);
    
    // Get order items by recipe ID with order details
    @Query("SELECT oi FROM OrderItem oi JOIN FETCH oi.order WHERE oi.recipe.id = :recipeId")
    List<OrderItem> findByRecipeIdWithOrder(@Param("recipeId") Long recipeId);
}
