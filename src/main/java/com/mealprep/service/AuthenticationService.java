package com.mealprep.service;

import com.mealprep.dto.JwtResponse;
import com.mealprep.dto.LoginRequest;
import com.mealprep.dto.SignupRequest;
import com.mealprep.entity.Business;
import com.mealprep.entity.Role;
import com.mealprep.entity.RoleName;
import com.mealprep.entity.User;
import com.mealprep.repository.RoleRepository;
import com.mealprep.repository.UserRepository;
import com.mealprep.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthenticationService {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    BusinessService businessService;

    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsernameOrEmail(),
                        loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsServiceImpl.UserPrincipal userPrincipal = (UserDetailsServiceImpl.UserPrincipal) authentication
                .getPrincipal();
        List<String> roles = userPrincipal.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        // Update last login time
        User user = userRepository.findByUsernameOrEmail(loginRequest.getUsernameOrEmail(),
                loginRequest.getUsernameOrEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // Generate JWT with business information
        String jwtToken;
        Long businessId = null;
        String businessName = null;

        if (user.getBusiness() != null) {
            jwtToken = jwtUtils.generateTokenFromUsernameAndBusiness(
                    userPrincipal.getUsername(),
                    user.getBusiness().getId(),
                    user.getBusiness().getBusinessName());
            businessId = user.getBusiness().getId();
            businessName = user.getBusiness().getBusinessName();
        } else {
            jwtToken = jwtUtils.generateTokenFromUsername(userPrincipal.getUsername());
        }

        return new JwtResponse(jwtToken,
                userPrincipal.getId(),
                userPrincipal.getUsername(),
                userPrincipal.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                roles,
                businessId,
                businessName);
    }

    public User registerUser(SignupRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            throw new RuntimeException("Error: Username is already taken!");
        }

        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        // Create new user's account
        User user = new User(signUpRequest.getUsername(),
                signUpRequest.getEmail(),
                encoder.encode(signUpRequest.getPassword()),
                signUpRequest.getFirstName(),
                signUpRequest.getLastName());

        user.setPhoneNumber(signUpRequest.getPhoneNumber());

        Set<String> strRoles = signUpRequest.getRoles();
        Set<Role> roles = new HashSet<>();

        if (strRoles == null) {
            Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
            roles.add(userRole);
        } else {
            strRoles.forEach(role -> {
                switch (role.toLowerCase()) {
                    case "admin":
                        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(adminRole);
                        break;
                    default:
                        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(userRole);
                }
            });
        }

        user.setRoles(roles);

        // Create or get business for the user
        Business business = createOrGetBusiness(signUpRequest);
        user.setBusiness(business);

        return userRepository.save(user);
    }

    private Business createOrGetBusiness(SignupRequest signUpRequest) {
        String businessName = signUpRequest.getBusinessName();
        if (businessName == null || businessName.trim().isEmpty()) {
            // Use restaurant name as fallback
            businessName = signUpRequest.getRestaurantName();
        }

        if (businessName == null || businessName.trim().isEmpty()) {
            // Create a default business name using username
            businessName = signUpRequest.getUsername() + "'s Business";
        }

        // Make businessName final for lambda
        final String finalBusinessName = businessName;

        // Check if business already exists
        return businessService.getBusinessByName(finalBusinessName)
                .orElseGet(() -> {
                    // Create new business with default values if not provided
                    return businessService.createBusiness(
                            finalBusinessName,
                            signUpRequest.getBusinessDescription() != null ? signUpRequest.getBusinessDescription()
                                    : "Default business for " + signUpRequest.getUsername(),
                            signUpRequest.getBusinessType() != null ? signUpRequest.getBusinessType() : "Restaurant",
                            signUpRequest.getBusinessAddress() != null ? signUpRequest.getBusinessAddress()
                                    : "Default Address",
                            signUpRequest.getBusinessPhone() != null ? signUpRequest.getBusinessPhone()
                                    : signUpRequest.getPhoneNumber(),
                            signUpRequest.getBusinessEmail() != null ? signUpRequest.getBusinessEmail()
                                    : signUpRequest.getEmail(),
                            signUpRequest.getBusinessWebsite() != null
                                    && !signUpRequest.getBusinessWebsite().trim().isEmpty()
                                            ? signUpRequest.getBusinessWebsite()
                                            : null);
                });
    }
}
