package com.mealprep.repository;

import com.mealprep.entity.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {
    
    // Find staff by name
    Optional<Staff> findByName(String name);
    
    // Find staff by name and business
    Optional<Staff> findByNameAndBusinessId(String name, Long businessId);
    
    // Find staff by responsibility
    List<Staff> findByResponsibility(String responsibility);
    
    // Find staff by responsibility and business
    List<Staff> findByResponsibilityAndBusinessId(String responsibility, Long businessId);
    
    // Find staff by off day
    List<Staff> findByOffDay(String offDay);
    
    // Find staff by off day and business
    List<Staff> findByOffDayAndBusinessId(String offDay, Long businessId);
    
    // Find staff by salary range
    List<Staff> findBySalaryBetween(BigDecimal minSalary, BigDecimal maxSalary);
    
    // Find staff by salary range and business
    List<Staff> findBySalaryBetweenAndBusinessId(BigDecimal minSalary, BigDecimal maxSalary, Long businessId);
    
    // Find all staff by business
    List<Staff> findByBusinessId(Long businessId);
    
    // Calculate total salary for all staff
    @Query("SELECT SUM(s.salary) FROM Staff s")
    BigDecimal getTotalStaffSalary();
    
    // Calculate total salary for staff by business
    @Query("SELECT SUM(s.salary) FROM Staff s WHERE s.business.id = :businessId")
    BigDecimal getTotalStaffSalaryByBusinessId(@Param("businessId") Long businessId);
    
    // Get staff count
    @Query("SELECT COUNT(s) FROM Staff s")
    Long getStaffCount();
    
    // Get staff count by business
    @Query("SELECT COUNT(s) FROM Staff s WHERE s.business.id = :businessId")
    Long getStaffCountByBusinessId(@Param("businessId") Long businessId);
}
