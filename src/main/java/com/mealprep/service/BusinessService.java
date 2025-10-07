package com.mealprep.service;

import com.mealprep.entity.Business;
import com.mealprep.entity.BusinessStatus;
import com.mealprep.repository.BusinessRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BusinessService {
    
    @Autowired
    private BusinessRepository businessRepository;
    
    // Create a new business
    public Business createBusiness(String businessName, String businessDescription, String businessType,
                                 String businessAddress, String businessPhone, String businessEmail, String businessWebsite) {
        
        // Check if business already exists
        if (businessRepository.existsByBusinessName(businessName)) {
            throw new RuntimeException("Business with name '" + businessName + "' already exists");
        }
        
        Business business = new Business(businessName, businessDescription, businessType, 
                                       businessAddress, businessPhone, businessEmail, businessWebsite);
        return businessRepository.save(business);
    }
    
    // Get business by ID
    public Optional<Business> getBusinessById(Long id) {
        return businessRepository.findById(id);
    }
    
    // Get business by name
    public Optional<Business> getBusinessByName(String businessName) {
        return businessRepository.findByBusinessName(businessName);
    }
    
    // Get all active businesses
    public List<Business> getAllActiveBusinesses() {
        return businessRepository.findActiveBusinesses();
    }
    
    // Update business
    public Business updateBusiness(Long id, String businessName, String businessDescription, 
                                 String businessType, String businessAddress, String businessPhone, 
                                 String businessEmail, String businessWebsite) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Business not found with id: " + id));
        
        business.setBusinessName(businessName);
        business.setBusinessDescription(businessDescription);
        business.setBusinessType(businessType);
        business.setBusinessAddress(businessAddress);
        business.setBusinessPhone(businessPhone);
        business.setBusinessEmail(businessEmail);
        business.setBusinessWebsite(businessWebsite);
        
        return businessRepository.save(business);
    }
    
    // Deactivate business
    public Business deactivateBusiness(Long id) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Business not found with id: " + id));
        
        business.setStatus(BusinessStatus.INACTIVE);
        return businessRepository.save(business);
    }
    
    // Search businesses by name
    public List<Business> searchBusinessesByName(String name) {
        return businessRepository.findByBusinessNameContainingIgnoreCase(name);
    }
    
    // Get businesses by type
    public List<Business> getBusinessesByType(String businessType) {
        return businessRepository.findByBusinessType(businessType);
    }
}
