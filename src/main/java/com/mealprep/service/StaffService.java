package com.mealprep.service;

import com.mealprep.dto.StaffRequest;
import com.mealprep.entity.Staff;
import com.mealprep.entity.StaffStatus;
import com.mealprep.entity.Business;
import com.mealprep.repository.StaffRepository;
import com.mealprep.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StaffService {
    
    @Autowired
    private StaffRepository staffRepository;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    // Get current business ID from JWT token
    private Long getCurrentBusinessId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getCredentials() instanceof String) {
            String token = (String) authentication.getCredentials();
            return jwtUtils.getBusinessIdFromJwtToken(token);
        }
        return null;
    }
    
    // Get all staff (for current business)
    public List<Staff> getAllStaff() {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return staffRepository.findByBusinessId(businessId);
        }
        return new ArrayList<>();
    }
    
    // Get staff by ID (only if it belongs to current business)
    public Optional<Staff> getStaffById(Long id) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return staffRepository.findById(id)
                    .filter(staff -> staff.getBusiness() != null && staff.getBusiness().getId().equals(businessId));
        }
        return Optional.empty();
    }
    
    // Create staff
    public Staff createStaff(StaffRequest staffRequest) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            throw new RuntimeException("Business ID not found in token");
        }
        
        Staff staff = convertToEntity(staffRequest);
        // Assign business to the staff
        Business business = new Business();
        business.setId(businessId);
        staff.setBusiness(business);
        
        return staffRepository.save(staff);
    }
    
    // Update staff (only if it belongs to current business)
    public Optional<Staff> updateStaff(Long id, StaffRequest staffRequest) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return staffRepository.findById(id)
                    .filter(staff -> staff.getBusiness() != null && staff.getBusiness().getId().equals(businessId))
                    .map(existingStaff -> {
                        updateEntityFromDto(existingStaff, staffRequest);
                        return staffRepository.save(existingStaff);
                    });
        }
        return Optional.empty();
    }
    
    // Delete staff (only if it belongs to current business)
    public boolean deleteStaff(Long id) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return staffRepository.findById(id)
                    .filter(staff -> staff.getBusiness() != null && staff.getBusiness().getId().equals(businessId))
                    .map(staff -> {
                        staffRepository.deleteById(id);
                        return true;
                    })
                    .orElse(false);
        }
        return false;
    }
    
    // Get staff by responsibility (for current business)
    public List<Staff> getStaffByResponsibility(String responsibility) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return staffRepository.findByResponsibilityAndBusinessId(responsibility, businessId);
        }
        return new ArrayList<>();
    }
    
    // Get staff by off day (for current business)
    public List<Staff> getStaffByOffDay(String offDay) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return staffRepository.findByOffDayAndBusinessId(offDay, businessId);
        }
        return new ArrayList<>();
    }
    
    // Get staff by salary range (for current business)
    public List<Staff> getStaffBySalaryRange(BigDecimal minSalary, BigDecimal maxSalary) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return staffRepository.findBySalaryBetweenAndBusinessId(minSalary, maxSalary, businessId);
        }
        return new ArrayList<>();
    }
    
    // Get staff by name (for current business)
    public Optional<Staff> getStaffByName(String name) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return staffRepository.findByNameAndBusinessId(name, businessId);
        }
        return Optional.empty();
    }
    
    // Delete staff by name (for current business)
    public boolean deleteStaffByName(String name) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            Optional<Staff> staff = staffRepository.findByNameAndBusinessId(name, businessId);
            if (staff.isPresent()) {
                staffRepository.delete(staff.get());
                return true;
            }
        }
        return false;
    }
    
    // Get total staff salary (for current business)
    public BigDecimal getTotalStaffSalary() {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            BigDecimal total = staffRepository.getTotalStaffSalaryByBusinessId(businessId);
            return total != null ? total : BigDecimal.ZERO;
        }
        return BigDecimal.ZERO;
    }
    
    // Get staff count (for current business)
    public Long getStaffCount() {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return staffRepository.getStaffCountByBusinessId(businessId);
        }
        return 0L;
    }
    
    // Convert DTO to Entity
    private Staff convertToEntity(StaffRequest request) {
        Staff staff = new Staff();
        staff.setName(request.getName());
        staff.setResponsibility(request.getResponsibility());
        staff.setOffDay(request.getOffDay());
        staff.setRestTime(request.getRestTime());
        staff.setSalary(request.getSalary());
        // Auto-generate joining date if not provided
        staff.setJoiningDate(request.getJoiningDate() != null ? request.getJoiningDate() : LocalDate.now());
        return staff;
    }
    
    // Update entity from DTO
    private void updateEntityFromDto(Staff existingStaff, StaffRequest request) {
        if (request.getName() != null) {
            existingStaff.setName(request.getName());
        }
        if (request.getResponsibility() != null) {
            existingStaff.setResponsibility(request.getResponsibility());
        }
        if (request.getOffDay() != null) {
            existingStaff.setOffDay(request.getOffDay());
        }
        if (request.getRestTime() != null) {
            existingStaff.setRestTime(request.getRestTime());
        }
        if (request.getSalary() != null) {
            existingStaff.setSalary(request.getSalary());
        }
        if (request.getJoiningDate() != null) {
            existingStaff.setJoiningDate(request.getJoiningDate());
        }
        // Note: If joiningDate is not provided in update, we keep the existing value
    }
}
