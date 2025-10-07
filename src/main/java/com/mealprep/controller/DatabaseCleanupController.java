package com.mealprep.controller;

import com.mealprep.util.DatabaseCleanupUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DatabaseCleanupController {

    @Autowired
    private DatabaseCleanupUtil databaseCleanupUtil;

    @PostMapping("/cleanup-database")
    public ResponseEntity<String> cleanupDatabase() {
        String result = databaseCleanupUtil.cleanupOrphanedBusinessReferences();
        return ResponseEntity.ok(result);
    }
}
