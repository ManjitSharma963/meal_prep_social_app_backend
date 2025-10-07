package com.mealprep.service;

import com.mealprep.dto.ExpenseRequest;
import com.mealprep.dto.ExpenseSummaryResponse;
import com.mealprep.entity.Expense;
import com.mealprep.entity.ExpenseCategory;
import com.mealprep.entity.PaymentMethod;
import com.mealprep.entity.Business;
import com.mealprep.repository.ExpenseRepository;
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
public class ExpenseService {
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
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
    
    // Get all expenses for current business
    public List<Expense> getAllExpenses() {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return expenseRepository.findByBusinessId(businessId);
        }
        return new ArrayList<>();
    }
    
    // Get expense by ID (only if it belongs to current business)
    public Optional<Expense> getExpenseById(Long id) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return expenseRepository.findById(id)
                    .filter(expense -> expense.getBusiness() != null && expense.getBusiness().getId().equals(businessId));
        }
        return Optional.empty();
    }
    
    // Create expense
    public Expense createExpense(ExpenseRequest expenseRequest) {
        Expense expense = convertToEntity(expenseRequest);
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            Business business = new Business();
            business.setId(businessId);
            expense.setBusiness(business);
        }
        return expenseRepository.save(expense);
    }
    
    // Update expense (only if it belongs to current business)
    public Optional<Expense> updateExpense(Long id, ExpenseRequest expenseRequest) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return expenseRepository.findById(id)
                    .filter(expense -> expense.getBusiness() != null && expense.getBusiness().getId().equals(businessId))
                    .map(existingExpense -> {
                        updateEntityFromDto(existingExpense, expenseRequest);
                        return expenseRepository.save(existingExpense);
                    });
        }
        return Optional.empty();
    }
    
    // Delete expense (only if it belongs to current business)
    public boolean deleteExpense(Long id) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return expenseRepository.findById(id)
                    .filter(expense -> expense.getBusiness() != null && expense.getBusiness().getId().equals(businessId))
                    .map(expense -> {
                        expenseRepository.deleteById(id);
                        return true;
                    })
                    .orElse(false);
        }
        return false;
    }
    
    // Get expenses by date range (for current business)
    public List<Expense> getExpensesByDateRange(LocalDate startDate, LocalDate endDate) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return expenseRepository.findByExpenseDateBetweenAndBusinessId(startDate, endDate, businessId);
        }
        return new ArrayList<>();
    }
    
    // Get expenses by category (for current business)
    public List<Expense> getExpensesByCategory(ExpenseCategory category) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return expenseRepository.findByCategoryAndBusinessId(category, businessId);
        }
        return new ArrayList<>();
    }
    
    // Get expenses by month and year
    public List<Expense> getExpensesByMonthAndYear(int month, int year) {
        return expenseRepository.findByMonthAndYear(month, year);
    }
    
    // Get expense summary for date range (for current business)
    public ExpenseSummaryResponse getExpenseSummary(LocalDate startDate, LocalDate endDate) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            return new ExpenseSummaryResponse(BigDecimal.ZERO, 0, startDate, endDate, new ArrayList<>(), new ArrayList<>());
        }
        
        List<Expense> expenses = expenseRepository.findByExpenseDateBetweenAndBusinessId(startDate, endDate, businessId);
        BigDecimal totalAmount = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        List<ExpenseSummaryResponse.CategorySummary> categoryBreakdown = getCategoryBreakdown(startDate, endDate, businessId);
        List<ExpenseSummaryResponse.MonthlySummary> monthlyBreakdown = getMonthlyBreakdown(startDate.getYear(), businessId);
        
        return new ExpenseSummaryResponse(
                totalAmount,
                expenses.size(),
                startDate,
                endDate,
                categoryBreakdown,
                monthlyBreakdown
        );
    }
    
    // Get category breakdown (for current business)
    private List<ExpenseSummaryResponse.CategorySummary> getCategoryBreakdown(LocalDate startDate, LocalDate endDate, Long businessId) {
        List<Object[]> results = expenseRepository.sumByCategoryAndDateRangeAndBusinessId(startDate, endDate, businessId);
        List<ExpenseSummaryResponse.CategorySummary> breakdown = new ArrayList<>();
        
        BigDecimal totalAmount = expenseRepository.sumAmountByDateRangeAndBusinessId(startDate, endDate, businessId);
        if (totalAmount == null) totalAmount = BigDecimal.ZERO;
        
        for (Object[] result : results) {
            ExpenseCategory category = (ExpenseCategory) result[0];
            BigDecimal amount = (BigDecimal) result[1];
            double percentage = totalAmount.compareTo(BigDecimal.ZERO) > 0 ? 
                amount.divide(totalAmount, 4, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue() : 0.0;
            
            breakdown.add(new ExpenseSummaryResponse.CategorySummary(category, amount, 1, percentage));
        }
        
        return breakdown;
    }
    
    // Get monthly breakdown (for current business)
    private List<ExpenseSummaryResponse.MonthlySummary> getMonthlyBreakdown(int year, Long businessId) {
        List<Object[]> results = expenseRepository.sumByCategoryAndMonthAndYearAndBusinessId(1, year, businessId);
        List<ExpenseSummaryResponse.MonthlySummary> breakdown = new ArrayList<>();
        
        String[] monthNames = {"January", "February", "March", "April", "May", "June",
                              "July", "August", "September", "October", "November", "December"};
        
        for (Object[] result : results) {
            ExpenseCategory category = (ExpenseCategory) result[0];
            BigDecimal amount = (BigDecimal) result[1];
            
            breakdown.add(new ExpenseSummaryResponse.MonthlySummary(
                category.toString(), year, amount, 1));
        }
        
        return breakdown;
    }
    
    // Convert DTO to Entity
    private Expense convertToEntity(ExpenseRequest request) {
        Expense expense = new Expense();
        expense.setCategory(request.getCategory());
        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(LocalDate.now()); // Auto-generate current date
        return expense;
    }
    
    // Update entity from DTO
    private void updateEntityFromDto(Expense existingExpense, ExpenseRequest request) {
        if (request.getCategory() != null) {
            existingExpense.setCategory(request.getCategory());
        }
        if (request.getAmount() != null) {
            existingExpense.setAmount(request.getAmount());
        }
        if (request.getDescription() != null) {
            existingExpense.setDescription(request.getDescription());
        }
    }
}
