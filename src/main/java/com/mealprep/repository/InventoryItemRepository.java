package com.mealprep.repository;

import com.mealprep.entity.InventoryItem;
import com.mealprep.entity.InventoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    
    Optional<InventoryItem> findByProductId(String productId);
    
    // Business-based queries
    List<InventoryItem> findByBusinessId(Long businessId);
    
    Optional<InventoryItem> findByProductIdAndBusinessId(String productId, Long businessId);
    
    // Find by name (case insensitive) and business ID
    Optional<InventoryItem> findByNameIgnoreCaseAndBusinessId(String name, Long businessId);
    
    List<InventoryItem> findByStatus(InventoryStatus status);
    
    List<InventoryItem> findByStatusAndBusinessId(InventoryStatus status, Long businessId);
    
    List<InventoryItem> findByType(String type);
    
    List<InventoryItem> findByTypeAndBusinessId(String type, Long businessId);
    
    @Query("SELECT i FROM InventoryItem i WHERE i.stock <= :threshold")
    List<InventoryItem> findLowStockItems(@Param("threshold") java.math.BigDecimal threshold);
    
    @Query("SELECT i FROM InventoryItem i WHERE i.stock <= :threshold AND i.business.id = :businessId")
    List<InventoryItem> findLowStockItemsByBusiness(@Param("threshold") java.math.BigDecimal threshold, @Param("businessId") Long businessId);
    
    @Query("SELECT COUNT(i) FROM InventoryItem i WHERE i.status = :status")
    Long countByStatus(@Param("status") InventoryStatus status);
    @Query("SELECT COUNT(i) FROM InventoryItem i WHERE i.status = :status AND i.business.id = :businessId")
    Long countByStatusAndBusinessId(@Param("status") InventoryStatus status, @Param("businessId") Long businessId);
    
    @Query("SELECT SUM(i.stock * i.price) FROM InventoryItem i WHERE i.status = 'IN_STOCK'")
    java.math.BigDecimal getTotalInventoryValue();
    
    @Query("SELECT SUM(i.stock * i.price) FROM InventoryItem i WHERE i.status = 'IN_STOCK' AND i.business.id = :businessId")
    java.math.BigDecimal getTotalInventoryValueByBusinessId(@Param("businessId") Long businessId);
    
    @Query("SELECT i.type, COUNT(i) FROM InventoryItem i GROUP BY i.type")
    List<Object[]> getItemCountByType();
    
    @Query("SELECT i.type, COUNT(i) FROM InventoryItem i WHERE i.business.id = :businessId GROUP BY i.type")
    List<Object[]> getItemCountByTypeAndBusinessId(@Param("businessId") Long businessId);
}
