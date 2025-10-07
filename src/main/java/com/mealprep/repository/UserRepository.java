package com.mealprep.repository;

import com.mealprep.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    Boolean existsByUsername(String username);
    
    Boolean existsByEmail(String email);
    
    Optional<User> findByUsernameOrEmail(String username, String email);
    
    // Business-based queries
    java.util.List<User> findByBusinessId(Long businessId);
    
    Optional<User> findByUsernameAndBusinessId(String username, Long businessId);
    
    Optional<User> findByEmailAndBusinessId(String email, Long businessId);
    
    Boolean existsByUsernameAndBusinessId(String username, Long businessId);
    
    Boolean existsByEmailAndBusinessId(String email, Long businessId);
    
    Optional<User> findByUsernameOrEmailAndBusinessId(String username, String email, Long businessId);
}
