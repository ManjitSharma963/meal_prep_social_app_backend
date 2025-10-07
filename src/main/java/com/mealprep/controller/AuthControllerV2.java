package com.mealprep.controller;

import com.mealprep.dto.JwtResponse;
import com.mealprep.dto.LoginRequest;
import com.mealprep.dto.SignupRequest;
import com.mealprep.entity.User;
import com.mealprep.service.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthControllerV2 {
    
    @Autowired
    AuthenticationService authenticationService;
    
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            JwtResponse jwtResponse = authenticationService.authenticateUser(loginRequest);
            return ResponseEntity.ok(jwtResponse);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid username or password");
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        try {
            // Handle different registration formats
            if (signUpRequest.getMobileNumber() != null) {
                // Use mobile number as username
                signUpRequest.setUsername(signUpRequest.getMobileNumber());
                signUpRequest.setPhoneNumber(signUpRequest.getMobileNumber());
            }
            
            if (signUpRequest.getName() != null) {
                // Split name into first and last name
                String[] nameParts = signUpRequest.getName().split(" ", 2);
                signUpRequest.setFirstName(nameParts[0]);
                if (nameParts.length > 1) {
                    signUpRequest.setLastName(nameParts[1]);
                } else {
                    signUpRequest.setLastName("");
                }
            }
            
            // Determine role based on userType or default to USER
            String userType = signUpRequest.getUserType();
            if (userType == null || userType.isEmpty()) {
                userType = "user"; // Default to user
            }
            
            // Set role based on userType
            if ("admin".equalsIgnoreCase(userType)) {
                signUpRequest.setRoles(Set.of("admin"));
            } else {
                signUpRequest.setRoles(Set.of("user"));
            }
            
            User user = authenticationService.registerUser(signUpRequest);
            Map<String, String> response = new HashMap<>();
            response.put("message", "User registered successfully!");
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            response.put("mobileNumber", user.getPhoneNumber());
            response.put("userType", userType);
            response.put("role", user.getRoles().iterator().next().getName().name());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "User logged out successfully!");
        return ResponseEntity.ok(response);
    }
}
