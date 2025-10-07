package com.mealprep.repository;

import com.mealprep.entity.Business;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BusinessRepository extends JpaRepository<Business, Long> {
    
    // Find business by name
    Optional<Business> findByBusinessName(String businessName);
    
    // Check if business exists by name
    boolean existsByBusinessName(String businessName);
    
    // Find business by email
    Optional<Business> findByBusinessEmail(String businessEmail);
    
    // Find business by phone number
    Optional<Business> findByBusinessPhone(String businessPhone);
    
    // Find active businesses
    @Query("SELECT b FROM Business b WHERE b.status = 'ACTIVE'")
    java.util.List<Business> findActiveBusinesses();
    
    // Find businesses by type
    @Query("SELECT b FROM Business b WHERE b.businessType = :businessType")
    java.util.List<Business> findByBusinessType(@Param("businessType") String businessType);
    
    // Search businesses by name (case insensitive)
    @Query("SELECT b FROM Business b WHERE LOWER(b.businessName) LIKE LOWER(CONCAT('%', :name, '%'))")
    java.util.List<Business> findByBusinessNameContainingIgnoreCase(@Param("name") String name);
}
