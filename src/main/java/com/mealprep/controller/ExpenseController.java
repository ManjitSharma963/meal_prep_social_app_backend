package com.mealprep.controller;

import com.mealprep.dto.ExpenseRequest;
import com.mealprep.dto.ExpenseSummaryResponse;
import com.mealprep.entity.Expense;
import com.mealprep.entity.ExpenseCategory;
import com.mealprep.entity.PaymentMethod;
import com.mealprep.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {
    
    @Autowired
    private ExpenseService expenseService;
    
    // GET /expenses - Get all expenses
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<Expense>> getAllExpenses() {
        List<Expense> expenses = expenseService.getAllExpenses();
        return ResponseEntity.ok(expenses);
    }
    
    // GET /expenses/{id} - Get expense by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Expense> getExpenseById(@PathVariable Long id) {
        Optional<Expense> expense = expenseService.getExpenseById(id);
        return expense.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    // POST /expenses - Create expense
    @PostMapping
    public ResponseEntity<Expense> createExpense(@Valid @RequestBody ExpenseRequest expenseRequest) {
        try {
            Expense createdExpense = expenseService.createExpense(expenseRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdExpense);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // PUT /expenses/{id} - Update expense
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Expense> updateExpense(@PathVariable Long id, 
                                               @Valid @RequestBody ExpenseRequest expenseRequest) {
        Optional<Expense> updatedExpense = expenseService.updateExpense(id, expenseRequest);
        return updatedExpense.map(ResponseEntity::ok)
                            .orElse(ResponseEntity.notFound().build());
    }
    
    // DELETE /expenses/{id} - Delete expense
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        boolean deleted = expenseService.deleteExpense(id);
        return deleted ? ResponseEntity.noContent().build() 
                      : ResponseEntity.notFound().build();
    }
    
    // GET /expenses/date-range - Get expenses by date range
    @GetMapping("/date-range")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<Expense>> getExpensesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<Expense> expenses = expenseService.getExpensesByDateRange(startDate, endDate);
        return ResponseEntity.ok(expenses);
    }
    
    // GET /expenses/category/{category} - Get expenses by category
    @GetMapping("/category/{category}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<Expense>> getExpensesByCategory(@PathVariable ExpenseCategory category) {
        List<Expense> expenses = expenseService.getExpensesByCategory(category);
        return ResponseEntity.ok(expenses);
    }
    
    // GET /expenses/month/{month}/year/{year} - Get expenses by month and year
    @GetMapping("/month/{month}/year/{year}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<Expense>> getExpensesByMonthAndYear(
            @PathVariable int month, @PathVariable int year) {
        List<Expense> expenses = expenseService.getExpensesByMonthAndYear(month, year);
        return ResponseEntity.ok(expenses);
    }
    
    // GET /expenses/summary - Get expense summary for date range
    @GetMapping("/summary")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ExpenseSummaryResponse> getExpenseSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            ExpenseSummaryResponse summary = expenseService.getExpenseSummary(startDate, endDate);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // GET /expenses/summary/month/{month}/year/{year} - Get expense summary for specific month
    @GetMapping("/summary/month/{month}/year/{year}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ExpenseSummaryResponse> getExpenseSummaryByMonth(
            @PathVariable int month, @PathVariable int year) {
        try {
            LocalDate startDate = LocalDate.of(year, month, 1);
            LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
            ExpenseSummaryResponse summary = expenseService.getExpenseSummary(startDate, endDate);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Expense service is running!");
    }
}
