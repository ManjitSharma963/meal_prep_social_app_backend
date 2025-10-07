package com.mealprep.service;

import com.mealprep.entity.Role;
import com.mealprep.entity.RoleName;
import com.mealprep.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

@Service
public class DataInitializationService implements CommandLineRunner {
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Override
    public void run(String... args) throws Exception {
        initializeRoles();
    }
    
    private void initializeRoles() {
        // Create ADMIN role
        if (roleRepository.findByName(RoleName.ROLE_ADMIN).isEmpty()) {
            Role adminRole = new Role(RoleName.ROLE_ADMIN, "Administrator role with full access");
            roleRepository.save(adminRole);
            System.out.println("Created ADMIN role");
        }
        
        // Create USER role
        if (roleRepository.findByName(RoleName.ROLE_USER).isEmpty()) {
            Role userRole = new Role(RoleName.ROLE_USER, "Regular user role");
            roleRepository.save(userRole);
            System.out.println("Created USER role");
        }
    }
}
