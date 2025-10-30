package com.mealprep.repository;

import com.mealprep.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    
    // Find transactions by business ID
    List<InventoryTransaction> findByBusinessIdOrderByTransactionDateDesc(Long businessId);
    
    // Find transactions by order ID
    List<InventoryTransaction> findByOrderIdOrderByTransactionDateDesc(Long orderId);
    
    // Find transactions by recipe name
    List<InventoryTransaction> findByRecipeNameAndBusinessIdOrderByTransactionDateDesc(String recipeName, Long businessId);
    
    // Find transactions by ingredient name
    List<InventoryTransaction> findByIngredientNameAndBusinessIdOrderByTransactionDateDesc(String ingredientName, Long businessId);
    
    // Find transactions by date range
    List<InventoryTransaction> findByBusinessIdAndTransactionDateBetweenOrderByTransactionDateDesc(
            Long businessId, LocalDateTime startDate, LocalDateTime endDate);
    
    // Find low stock alert transactions
    List<InventoryTransaction> findByBusinessIdAndLowStockAlertTrueOrderByTransactionDateDesc(Long businessId);
    
    // Find transactions by transaction type
    List<InventoryTransaction> findByBusinessIdAndTransactionTypeOrderByTransactionDateDesc(
            Long businessId, String transactionType);
    
    // Get transaction summary for a specific order
    @Query("SELECT it FROM InventoryTransaction it WHERE it.orderId = :orderId AND it.business.id = :businessId")
    List<InventoryTransaction> findTransactionsForOrder(@Param("orderId") Long orderId, @Param("businessId") Long businessId);
    
    // Get recent transactions for dashboard
    @Query("SELECT it FROM InventoryTransaction it WHERE it.business.id = :businessId ORDER BY it.transactionDate DESC")
    List<InventoryTransaction> findRecentTransactions(@Param("businessId") Long businessId);
    
    // Count transactions by type for a business
    @Query("SELECT COUNT(it) FROM InventoryTransaction it WHERE it.business.id = :businessId AND it.transactionType = :transactionType")
    Long countByBusinessIdAndTransactionType(@Param("businessId") Long businessId, @Param("transactionType") String transactionType);
}
