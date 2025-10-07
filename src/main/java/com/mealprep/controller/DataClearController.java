package com.mealprep.controller;

import com.mealprep.service.DataClearService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/data")
@CrossOrigin(origins = "*")
public class DataClearController {
    
    @Autowired
    private DataClearService dataClearService;
    
    /**
     * Clear all data except users, roles, and user_roles
     * Only ADMIN users can access this endpoint
     */
    @PostMapping("/clear-all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> clearAllDataExceptUsers() {
        try {
            dataClearService.clearAllDataExceptUsers();
            return ResponseEntity.ok(Map.of(
                "message", "All data cleared successfully except users, roles, and user_roles",
                "status", "success"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "message", "Failed to clear data: " + e.getMessage(),
                "status", "error"
            ));
        }
    }
    
    /**
     * Get data summary - count records in each table
     */
    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> getDataSummary() {
        try {
            String summary = dataClearService.getDataSummary();
            return ResponseEntity.ok(Map.of(
                "summary", summary,
                "status", "success"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "message", "Failed to get data summary: " + e.getMessage(),
                "status", "error"
            ));
        }
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "message", "Data Clear Service is running",
            "status", "healthy"
        ));
    }
}
