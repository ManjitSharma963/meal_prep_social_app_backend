package com.mealprep.controller;

import com.mealprep.util.DatabaseCleanupUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class DatabaseCleanupController {

    @Autowired
    private DatabaseCleanupUtil databaseCleanupUtil;

    @PostMapping("/cleanup-database")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> cleanupDatabase() {
        String result = databaseCleanupUtil.cleanupOrphanedBusinessReferences();
        return ResponseEntity.ok(result);
    }
}
