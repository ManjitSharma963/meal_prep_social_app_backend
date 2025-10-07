package com.mealprep.repository;

import com.mealprep.entity.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    
    // Find all ingredients by business
    List<Ingredient> findByBusinessId(Long businessId);
    
    // Find ingredients by name and business
    List<Ingredient> findByNameContainingIgnoreCaseAndBusinessId(String name, Long businessId);
    
    // Find ingredients by recipe and business
    List<Ingredient> findByRecipeIdAndBusinessId(Long recipeId, Long businessId);
    
    // Get all unique ingredient names by business
    @Query("SELECT DISTINCT i.name FROM Ingredient i WHERE i.business.id = :businessId ORDER BY i.name")
    List<String> findDistinctNamesByBusinessId(@Param("businessId") Long businessId);
    
    // Get all unique ingredient names (for all businesses)
    @Query("SELECT DISTINCT i.name FROM Ingredient i ORDER BY i.name")
    List<String> findDistinctNames();
}
