package com.mealprep.repository;

import com.mealprep.entity.Expense;
import com.mealprep.entity.ExpenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    
    // Find expenses by category
    List<Expense> findByCategory(ExpenseCategory category);
    
    // Find expenses by category and business
    List<Expense> findByCategoryAndBusinessId(ExpenseCategory category, Long businessId);
    
    // Find expenses by date range
    List<Expense> findByExpenseDateBetween(LocalDate startDate, LocalDate endDate);
    
    // Find expenses by date range and business
    List<Expense> findByExpenseDateBetweenAndBusinessId(LocalDate startDate, LocalDate endDate, Long businessId);
    
    // Find all expenses by business
    List<Expense> findByBusinessId(Long businessId);
    
    // Get expenses by month and year
    @Query("SELECT e FROM Expense e WHERE FUNCTION('MONTH', e.expenseDate) = :month AND FUNCTION('YEAR', e.expenseDate) = :year")
    List<Expense> findByMonthAndYear(@Param("month") int month, @Param("year") int year);
    
    // Get total expenses in date range
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.expenseDate BETWEEN :startDate AND :endDate")
    BigDecimal sumAmountByDateRange(@Param("startDate") LocalDate startDate, 
                                   @Param("endDate") LocalDate endDate);
    
    // Get total expenses in date range by business
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.expenseDate BETWEEN :startDate AND :endDate AND e.business.id = :businessId")
    BigDecimal sumAmountByDateRangeAndBusinessId(@Param("startDate") LocalDate startDate, 
                                               @Param("endDate") LocalDate endDate,
                                               @Param("businessId") Long businessId);
    
    // Get total expenses by month and year
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE FUNCTION('MONTH', e.expenseDate) = :month AND FUNCTION('YEAR', e.expenseDate) = :year")
    BigDecimal sumAmountByMonthAndYear(@Param("month") int month, @Param("year") int year);
    
    // Get total expenses by month and year by business
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE FUNCTION('MONTH', e.expenseDate) = :month AND FUNCTION('YEAR', e.expenseDate) = :year AND e.business.id = :businessId")
    BigDecimal sumAmountByMonthAndYearAndBusinessId(@Param("month") int month, @Param("year") int year, @Param("businessId") Long businessId);
    
    // Get category breakdown for date range
    @Query("SELECT e.category, SUM(e.amount) FROM Expense e WHERE e.expenseDate BETWEEN :startDate AND :endDate GROUP BY e.category")
    List<Object[]> sumByCategoryAndDateRange(@Param("startDate") LocalDate startDate, 
                                           @Param("endDate") LocalDate endDate);
    
    // Get category breakdown for date range by business
    @Query("SELECT e.category, SUM(e.amount) FROM Expense e WHERE e.expenseDate BETWEEN :startDate AND :endDate AND e.business.id = :businessId GROUP BY e.category")
    List<Object[]> sumByCategoryAndDateRangeAndBusinessId(@Param("startDate") LocalDate startDate, 
                                                        @Param("endDate") LocalDate endDate,
                                                        @Param("businessId") Long businessId);
    
    // Get category breakdown for month and year
    @Query("SELECT e.category, SUM(e.amount) FROM Expense e WHERE FUNCTION('MONTH', e.expenseDate) = :month AND FUNCTION('YEAR', e.expenseDate) = :year GROUP BY e.category")
    List<Object[]> sumByCategoryAndMonthAndYear(@Param("month") int month, @Param("year") int year);
    
    // Get category breakdown for month and year by business
    @Query("SELECT e.category, SUM(e.amount) FROM Expense e WHERE FUNCTION('MONTH', e.expenseDate) = :month AND FUNCTION('YEAR', e.expenseDate) = :year AND e.business.id = :businessId GROUP BY e.category")
    List<Object[]> sumByCategoryAndMonthAndYearAndBusinessId(@Param("month") int month, @Param("year") int year, @Param("businessId") Long businessId);
}
