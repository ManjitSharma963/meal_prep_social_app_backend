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
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
    
    @Autowired
    AuthenticationService authenticationService;
    
    @PostMapping("/signin")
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
    
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        try {
            User user = authenticationService.registerUser(signUpRequest);
            Map<String, String> response = new HashMap<>();
            response.put("message", "User registered successfully!");
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/signout")
    public ResponseEntity<?> logoutUser() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "User logged out successfully!");
        return ResponseEntity.ok(response);
    }
    
    // New endpoint to match your curl command
    @PostMapping("/register")
    public ResponseEntity<?> registerAdmin(@Valid @RequestBody SignupRequest signUpRequest) {
        try {
            // Handle the admin registration format from your curl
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
            
            // Set admin role
            signUpRequest.setRoles(Set.of("admin"));
            
            User user = authenticationService.registerUser(signUpRequest);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Admin registered successfully!");
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            response.put("mobileNumber", user.getPhoneNumber());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
