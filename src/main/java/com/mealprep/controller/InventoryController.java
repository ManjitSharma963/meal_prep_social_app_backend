package com.mealprep.controller;

import com.mealprep.dto.InventoryItemRequest;
import com.mealprep.dto.InventorySummaryResponse;
import com.mealprep.dto.StockUpdateRequest;
import com.mealprep.entity.InventoryItem;
import com.mealprep.entity.InventoryStatus;
import com.mealprep.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/inventory")
public class InventoryController {
    
    @Autowired
    private InventoryService inventoryService;
    
    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Inventory Management");
        return ResponseEntity.ok(response);
    }
    
    // Get all inventory items
    @GetMapping("/items")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InventoryItem>> getAllItems() {
        List<InventoryItem> items = inventoryService.getAllItems();
        return ResponseEntity.ok(items);
    }
    
    // Get inventory item by ID
    @GetMapping("/items/id/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventoryItem> getItemById(@PathVariable Long id) {
        Optional<InventoryItem> item = inventoryService.getItemById(id);
        return item.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    // Get inventory item by product ID
    @GetMapping("/items/product/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventoryItem> getItemByProductId(@PathVariable String productId) {
        Optional<InventoryItem> item = inventoryService.getItemByProductId(productId);
        return item.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    // Create new inventory item
    @PostMapping("/items")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createItem(@Valid @RequestBody InventoryItemRequest request) {
        try {
            InventoryItem item = inventoryService.createItem(request);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Inventory item created successfully");
            response.put("productId", item.getProductId());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Update inventory item
    @PutMapping("/items/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateItem(@PathVariable Long id, @Valid @RequestBody InventoryItemRequest request) {
        try {
            InventoryItem item = inventoryService.updateItem(id, request);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Inventory item updated successfully");
            response.put("productId", item.getProductId());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Update stock for specific item
    @PutMapping("/items/{productId}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateStock(@PathVariable String productId, @Valid @RequestBody StockUpdateRequest request) {
        try {
            InventoryItem item = inventoryService.updateStock(productId, request);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Stock updated successfully");
            response.put("productId", item.getProductId());
            response.put("newStock", item.getStock().toString());
            response.put("newPrice", item.getPrice().toString());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Delete inventory item by ID
    @DeleteMapping("/items/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteItem(@PathVariable Long id) {
        try {
            inventoryService.deleteItem(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Inventory item deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Delete inventory item by product ID
    @DeleteMapping("/items/product/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteItemByProductId(@PathVariable String productId) {
        try {
            inventoryService.deleteItemByProductId(productId);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Inventory item deleted successfully");
            response.put("productId", productId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Get inventory summary/reports
    @GetMapping("/reports/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventorySummaryResponse> getInventorySummary() {
        InventorySummaryResponse summary = inventoryService.getInventorySummary();
        return ResponseEntity.ok(summary);
    }
    
    // Get items by status
    @GetMapping("/items/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InventoryItem>> getItemsByStatus(@PathVariable String status) {
        try {
            InventoryStatus inventoryStatus = InventoryStatus.valueOf(status.toUpperCase());
            List<InventoryItem> items = inventoryService.getItemsByStatus(inventoryStatus);
            return ResponseEntity.ok(items);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Get items by type
    @GetMapping("/items/type/{type}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InventoryItem>> getItemsByType(@PathVariable String type) {
        List<InventoryItem> items = inventoryService.getItemsByType(type);
        return ResponseEntity.ok(items);
    }
    
    // Get low stock items
    @GetMapping("/items/low-stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InventoryItem>> getLowStockItems(@RequestParam(defaultValue = "5") BigDecimal threshold) {
        List<InventoryItem> items = inventoryService.getLowStockItems(threshold);
        return ResponseEntity.ok(items);
    }
}
