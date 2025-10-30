package com.mealprep.controller;

import com.mealprep.entity.InventoryTransaction;
import com.mealprep.service.InventoryDeductionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory/transactions")
public class InventoryTransactionController {
    
    @Autowired
    private InventoryDeductionService inventoryDeductionService;
    
    // GET /inventory/transactions - Get all transactions for current business
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InventoryTransaction>> getAllTransactions() {
        try {
            List<InventoryTransaction> transactions = inventoryDeductionService.getRecentTransactions();
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // GET /inventory/transactions/order/{orderId} - Get transactions for specific order
    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InventoryTransaction>> getTransactionsForOrder(@PathVariable Long orderId) {
        try {
            List<InventoryTransaction> transactions = inventoryDeductionService.getTransactionsForOrder(orderId);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // GET /inventory/transactions/alerts - Get low stock alerts
    @GetMapping("/alerts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InventoryTransaction>> getLowStockAlerts() {
        try {
            List<InventoryTransaction> alerts = inventoryDeductionService.getLowStockAlerts();
            return ResponseEntity.ok(alerts);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
