package com.mealprep.dto;

import com.mealprep.entity.ExpenseCategory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ExpenseSummaryResponse {
    
    private BigDecimal totalAmount;
    private int totalExpenses;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<CategorySummary> categoryBreakdown;
    private List<MonthlySummary> monthlyBreakdown;
    
    // Constructors
    public ExpenseSummaryResponse() {}
    
    public ExpenseSummaryResponse(BigDecimal totalAmount, int totalExpenses, 
                                LocalDate startDate, LocalDate endDate,
                                List<CategorySummary> categoryBreakdown,
                                List<MonthlySummary> monthlyBreakdown) {
        this.totalAmount = totalAmount;
        this.totalExpenses = totalExpenses;
        this.startDate = startDate;
        this.endDate = endDate;
        this.categoryBreakdown = categoryBreakdown;
        this.monthlyBreakdown = monthlyBreakdown;
    }
    
    // Getters and Setters
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public int getTotalExpenses() {
        return totalExpenses;
    }
    
    public void setTotalExpenses(int totalExpenses) {
        this.totalExpenses = totalExpenses;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public List<CategorySummary> getCategoryBreakdown() {
        return categoryBreakdown;
    }
    
    public void setCategoryBreakdown(List<CategorySummary> categoryBreakdown) {
        this.categoryBreakdown = categoryBreakdown;
    }
    
    public List<MonthlySummary> getMonthlyBreakdown() {
        return monthlyBreakdown;
    }
    
    public void setMonthlyBreakdown(List<MonthlySummary> monthlyBreakdown) {
        this.monthlyBreakdown = monthlyBreakdown;
    }
    
    // Inner classes
    public static class CategorySummary {
        private ExpenseCategory category;
        private BigDecimal amount;
        private int count;
        private double percentage;
        
        public CategorySummary() {}
        
        public CategorySummary(ExpenseCategory category, BigDecimal amount, int count, double percentage) {
            this.category = category;
            this.amount = amount;
            this.count = count;
            this.percentage = percentage;
        }
        
        // Getters and Setters
        public ExpenseCategory getCategory() {
            return category;
        }
        
        public void setCategory(ExpenseCategory category) {
            this.category = category;
        }
        
        public BigDecimal getAmount() {
            return amount;
        }
        
        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
        
        public int getCount() {
            return count;
        }
        
        public void setCount(int count) {
            this.count = count;
        }
        
        public double getPercentage() {
            return percentage;
        }
        
        public void setPercentage(double percentage) {
            this.percentage = percentage;
        }
    }
    
    public static class MonthlySummary {
        private String month;
        private int year;
        private BigDecimal amount;
        private int count;
        
        public MonthlySummary() {}
        
        public MonthlySummary(String month, int year, BigDecimal amount, int count) {
            this.month = month;
            this.year = year;
            this.amount = amount;
            this.count = count;
        }
        
        // Getters and Setters
        public String getMonth() {
            return month;
        }
        
        public void setMonth(String month) {
            this.month = month;
        }
        
        public int getYear() {
            return year;
        }
        
        public void setYear(int year) {
            this.year = year;
        }
        
        public BigDecimal getAmount() {
            return amount;
        }
        
        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
        
        public int getCount() {
            return count;
        }
        
        public void setCount(int count) {
            this.count = count;
        }
    }
}
