package com.mealprep.repository;

import com.mealprep.entity.Role;
import com.mealprep.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    Optional<Role> findByName(RoleName roleName);
    
    Boolean existsByName(RoleName roleName);
}
