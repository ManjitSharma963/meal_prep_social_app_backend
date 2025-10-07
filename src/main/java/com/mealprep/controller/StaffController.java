package com.mealprep.controller;

import com.mealprep.dto.StaffRequest;
import com.mealprep.entity.Staff;
import com.mealprep.entity.StaffStatus;
import com.mealprep.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/staff")
@CrossOrigin(origins = "*")
public class StaffController {
    
    @Autowired
    private StaffService staffService;
    
    // GET /staff - Get all staff
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Staff>> getAllStaff() {
        List<Staff> staff = staffService.getAllStaff();
        return ResponseEntity.ok(staff);
    }
    
    // GET /staff/{id} - Get staff by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Staff> getStaffById(@PathVariable Long id) {
        Optional<Staff> staff = staffService.getStaffById(id);
        return staff.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    // POST /staff - Create staff
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Staff> createStaff(@Valid @RequestBody StaffRequest staffRequest) {
        try {
            Staff createdStaff = staffService.createStaff(staffRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdStaff);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // PUT /staff/{id} - Update staff
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Staff> updateStaff(@PathVariable Long id, 
                                           @Valid @RequestBody StaffRequest staffRequest) {
        Optional<Staff> updatedStaff = staffService.updateStaff(id, staffRequest);
        return updatedStaff.map(ResponseEntity::ok)
                          .orElse(ResponseEntity.notFound().build());
    }
    
    // DELETE /staff/{id} - Delete staff
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteStaff(@PathVariable Long id) {
        boolean deleted = staffService.deleteStaff(id);
        return deleted ? ResponseEntity.noContent().build() 
                      : ResponseEntity.notFound().build();
    }
    
    // GET /staff/responsibility/{responsibility} - Get staff by responsibility
    @GetMapping("/responsibility/{responsibility}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Staff>> getStaffByResponsibility(@PathVariable String responsibility) {
        List<Staff> staff = staffService.getStaffByResponsibility(responsibility);
        return ResponseEntity.ok(staff);
    }
    
    // GET /staff/off-day/{offDay} - Get staff by off day
    @GetMapping("/off-day/{offDay}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Staff>> getStaffByOffDay(@PathVariable String offDay) {
        List<Staff> staff = staffService.getStaffByOffDay(offDay);
        return ResponseEntity.ok(staff);
    }
    
    // GET /staff/salary/range - Get staff by salary range
    @GetMapping("/salary/range")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Staff>> getStaffBySalaryRange(
            @RequestParam BigDecimal minSalary, 
            @RequestParam BigDecimal maxSalary) {
        List<Staff> staff = staffService.getStaffBySalaryRange(minSalary, maxSalary);
        return ResponseEntity.ok(staff);
    }
    
    // GET /staff/name/{name} - Get staff by name
    @GetMapping("/name/{name}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Staff> getStaffByName(@PathVariable String name) {
        Optional<Staff> staff = staffService.getStaffByName(name);
        return staff.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    // DELETE /staff/name/{name} - Delete staff by name
    @DeleteMapping("/name/{name}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteStaffByName(@PathVariable String name) {
        boolean deleted = staffService.deleteStaffByName(name);
        return deleted ? ResponseEntity.noContent().build() 
                      : ResponseEntity.notFound().build();
    }
    
    // GET /staff/count - Get staff count
    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> getStaffCount() {
        Long count = staffService.getStaffCount();
        return ResponseEntity.ok(count);
    }
    
    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Staff service is running!");
    }
}
