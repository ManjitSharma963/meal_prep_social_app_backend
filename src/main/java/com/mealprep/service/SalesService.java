package com.mealprep.service;

import com.mealprep.dto.*;
import com.mealprep.entity.PaymentMethod;
import com.mealprep.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class SalesService {

    @Autowired
    private OrderRepository orderRepository;

    public SalesSummaryResponse getSalesSummary() {
        // Get total sales
        BigDecimal totalSales = orderRepository.getTotalSales();
        Long totalOrders = orderRepository.count();
        
        // Get today's sales
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(23, 59, 59);
        BigDecimal todaySales = orderRepository.getTotalSalesByDateRange(todayStart, todayEnd);
        Long todayOrders = orderRepository.countByOrderDateBetween(todayStart, todayEnd);
        
        // Get this month's sales
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = LocalDate.now().atTime(23, 59, 59);
        BigDecimal thisMonthSales = orderRepository.getTotalSalesByDateRange(monthStart, monthEnd);
        Long thisMonthOrders = orderRepository.countByOrderDateBetween(monthStart, monthEnd);
        
        // Get this year's sales
        LocalDateTime yearStart = LocalDate.now().withDayOfYear(1).atStartOfDay();
        LocalDateTime yearEnd = LocalDate.now().atTime(23, 59, 59);
        BigDecimal thisYearSales = orderRepository.getTotalSalesByDateRange(yearStart, yearEnd);
        Long thisYearOrders = orderRepository.countByOrderDateBetween(yearStart, yearEnd);
        
        // Calculate averages
        BigDecimal averageOrderValue = totalOrders > 0 ? totalSales.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        
        return new SalesSummaryResponse(
            totalSales != null ? totalSales : BigDecimal.ZERO,
            totalOrders,
            averageOrderValue,
            todaySales != null ? todaySales : BigDecimal.ZERO,
            todayOrders,
            thisMonthSales != null ? thisMonthSales : BigDecimal.ZERO,
            thisMonthOrders,
            thisYearSales != null ? thisYearSales : BigDecimal.ZERO,
            thisYearOrders,
            null // Global summary
        );
    }

    public SalesSummaryResponse getSalesSummaryByBusiness(Long businessId) {
        // Get total sales for business
        BigDecimal totalSales = orderRepository.getTotalSalesByBusinessId(businessId);
        Long totalOrders = orderRepository.countByBusinessId(businessId);
        
        // Get today's sales for business
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(23, 59, 59);
        BigDecimal todaySales = orderRepository.getTotalSalesByDateRangeAndBusinessId(todayStart, todayEnd, businessId);
        Long todayOrders = orderRepository.countByOrderDateBetweenAndBusinessId(todayStart, todayEnd, businessId);
        
        // Get this month's sales for business
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = LocalDate.now().atTime(23, 59, 59);
        BigDecimal thisMonthSales = orderRepository.getTotalSalesByDateRangeAndBusinessId(monthStart, monthEnd, businessId);
        Long thisMonthOrders = orderRepository.countByOrderDateBetweenAndBusinessId(monthStart, monthEnd, businessId);
        
        // Get this year's sales for business
        LocalDateTime yearStart = LocalDate.now().withDayOfYear(1).atStartOfDay();
        LocalDateTime yearEnd = LocalDate.now().atTime(23, 59, 59);
        BigDecimal thisYearSales = orderRepository.getTotalSalesByDateRangeAndBusinessId(yearStart, yearEnd, businessId);
        Long thisYearOrders = orderRepository.countByOrderDateBetweenAndBusinessId(yearStart, yearEnd, businessId);
        
        // Calculate averages
        BigDecimal averageOrderValue = totalOrders > 0 ? totalSales.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        
        return new SalesSummaryResponse(
            totalSales != null ? totalSales : BigDecimal.ZERO,
            totalOrders,
            averageOrderValue,
            todaySales != null ? todaySales : BigDecimal.ZERO,
            todayOrders,
            thisMonthSales != null ? thisMonthSales : BigDecimal.ZERO,
            thisMonthOrders,
            thisYearSales != null ? thisYearSales : BigDecimal.ZERO,
            thisYearOrders,
            businessId
        );
    }

    public SalesDataResponse getSalesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal totalSales = orderRepository.getTotalSalesByDateRange(startDate, endDate);
        Long totalOrders = orderRepository.countByOrderDateBetween(startDate, endDate);
        BigDecimal averageOrderValue = totalOrders > 0 ? totalSales.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        
        return new SalesDataResponse(
            totalSales != null ? totalSales : BigDecimal.ZERO,
            totalOrders,
            averageOrderValue,
            startDate,
            endDate,
            null
        );
    }

    public SalesDataResponse getSalesByDateRangeAndBusiness(Long businessId, LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal totalSales = orderRepository.getTotalSalesByDateRangeAndBusinessId(startDate, endDate, businessId);
        Long totalOrders = orderRepository.countByOrderDateBetweenAndBusinessId(startDate, endDate, businessId);
        BigDecimal averageOrderValue = totalOrders > 0 ? totalSales.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        
        return new SalesDataResponse(
            totalSales != null ? totalSales : BigDecimal.ZERO,
            totalOrders,
            averageOrderValue,
            startDate,
            endDate,
            businessId
        );
    }

    public List<DailySalesResponse> getDailySales(LocalDate startDate, LocalDate endDate) {
        List<DailySalesResponse> dailySales = new ArrayList<>();
        
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            LocalDateTime dayStart = currentDate.atStartOfDay();
            LocalDateTime dayEnd = currentDate.atTime(23, 59, 59);
            
            BigDecimal daySales = orderRepository.getTotalSalesByDateRange(dayStart, dayEnd);
            Long dayOrders = orderRepository.countByOrderDateBetween(dayStart, dayEnd);
            BigDecimal averageOrderValue = dayOrders > 0 ? daySales.divide(BigDecimal.valueOf(dayOrders), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            
            dailySales.add(new DailySalesResponse(
                currentDate,
                daySales != null ? daySales : BigDecimal.ZERO,
                dayOrders,
                averageOrderValue,
                null
            ));
            
            currentDate = currentDate.plusDays(1);
        }
        
        return dailySales;
    }

    public List<DailySalesResponse> getDailySalesByBusiness(Long businessId, LocalDate startDate, LocalDate endDate) {
        List<DailySalesResponse> dailySales = new ArrayList<>();
        
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            LocalDateTime dayStart = currentDate.atStartOfDay();
            LocalDateTime dayEnd = currentDate.atTime(23, 59, 59);
            
            BigDecimal daySales = orderRepository.getTotalSalesByDateRangeAndBusinessId(dayStart, dayEnd, businessId);
            Long dayOrders = orderRepository.countByOrderDateBetweenAndBusinessId(dayStart, dayEnd, businessId);
            BigDecimal averageOrderValue = dayOrders > 0 ? daySales.divide(BigDecimal.valueOf(dayOrders), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            
            dailySales.add(new DailySalesResponse(
                currentDate,
                daySales != null ? daySales : BigDecimal.ZERO,
                dayOrders,
                averageOrderValue,
                businessId
            ));
            
            currentDate = currentDate.plusDays(1);
        }
        
        return dailySales;
    }

    public List<MonthlySalesResponse> getMonthlySales(int year) {
        List<MonthlySalesResponse> monthlySales = new ArrayList<>();
        
        for (int month = 1; month <= 12; month++) {
            LocalDateTime monthStart = LocalDate.of(year, month, 1).atStartOfDay();
            LocalDateTime monthEnd = LocalDate.of(year, month, 1).withDayOfMonth(LocalDate.of(year, month, 1).lengthOfMonth()).atTime(23, 59, 59);
            
            BigDecimal monthSales = orderRepository.getTotalSalesByDateRange(monthStart, monthEnd);
            Long monthOrders = orderRepository.countByOrderDateBetween(monthStart, monthEnd);
            BigDecimal averageOrderValue = monthOrders > 0 ? monthSales.divide(BigDecimal.valueOf(monthOrders), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            
            String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            
            monthlySales.add(new MonthlySalesResponse(
                monthName,
                month,
                year,
                monthSales != null ? monthSales : BigDecimal.ZERO,
                monthOrders,
                averageOrderValue,
                null
            ));
        }
        
        return monthlySales;
    }

    public List<MonthlySalesResponse> getMonthlySalesByBusiness(Long businessId, int year) {
        List<MonthlySalesResponse> monthlySales = new ArrayList<>();
        
        for (int month = 1; month <= 12; month++) {
            LocalDateTime monthStart = LocalDate.of(year, month, 1).atStartOfDay();
            LocalDateTime monthEnd = LocalDate.of(year, month, 1).withDayOfMonth(LocalDate.of(year, month, 1).lengthOfMonth()).atTime(23, 59, 59);
            
            BigDecimal monthSales = orderRepository.getTotalSalesByDateRangeAndBusinessId(monthStart, monthEnd, businessId);
            Long monthOrders = orderRepository.countByOrderDateBetweenAndBusinessId(monthStart, monthEnd, businessId);
            BigDecimal averageOrderValue = monthOrders > 0 ? monthSales.divide(BigDecimal.valueOf(monthOrders), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            
            String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            
            monthlySales.add(new MonthlySalesResponse(
                monthName,
                month,
                year,
                monthSales != null ? monthSales : BigDecimal.ZERO,
                monthOrders,
                averageOrderValue,
                businessId
            ));
        }
        
        return monthlySales;
    }

    public List<PaymentMethodSalesResponse> getSalesByPaymentMethod() {
        List<PaymentMethodSalesResponse> paymentMethodSales = new ArrayList<>();
        
        // Get total sales for percentage calculation
        BigDecimal totalSales = orderRepository.getTotalSales();
        if (totalSales == null) totalSales = BigDecimal.ZERO;
        
        for (PaymentMethod paymentMethod : PaymentMethod.values()) {
            BigDecimal methodSales = orderRepository.getTotalSalesByPaymentMethod(paymentMethod);
            Long methodOrders = orderRepository.countByPaymentMethod(paymentMethod);
            BigDecimal averageOrderValue = methodOrders > 0 ? methodSales.divide(BigDecimal.valueOf(methodOrders), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            BigDecimal percentage = totalSales.compareTo(BigDecimal.ZERO) > 0 ? 
                methodSales.multiply(BigDecimal.valueOf(100)).divide(totalSales, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            
            paymentMethodSales.add(new PaymentMethodSalesResponse(
                paymentMethod,
                methodSales != null ? methodSales : BigDecimal.ZERO,
                methodOrders,
                averageOrderValue,
                percentage,
                null
            ));
        }
        
        return paymentMethodSales;
    }

    public List<PaymentMethodSalesResponse> getSalesByPaymentMethodAndBusiness(Long businessId) {
        List<PaymentMethodSalesResponse> paymentMethodSales = new ArrayList<>();
        
        // Get total sales for percentage calculation
        BigDecimal totalSales = orderRepository.getTotalSalesByBusinessId(businessId);
        if (totalSales == null) totalSales = BigDecimal.ZERO;
        
        for (PaymentMethod paymentMethod : PaymentMethod.values()) {
            BigDecimal methodSales = orderRepository.getTotalSalesByPaymentMethodAndBusinessId(paymentMethod, businessId);
            Long methodOrders = orderRepository.countByPaymentMethodAndBusinessId(paymentMethod, businessId);
            BigDecimal averageOrderValue = methodOrders > 0 ? methodSales.divide(BigDecimal.valueOf(methodOrders), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            BigDecimal percentage = totalSales.compareTo(BigDecimal.ZERO) > 0 ? 
                methodSales.multiply(BigDecimal.valueOf(100)).divide(totalSales, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            
            paymentMethodSales.add(new PaymentMethodSalesResponse(
                paymentMethod,
                methodSales != null ? methodSales : BigDecimal.ZERO,
                methodOrders,
                averageOrderValue,
                percentage,
                businessId
            ));
        }
        
        return paymentMethodSales;
    }

    public List<PaymentMethodSalesResponse> getSalesByPaymentMethodAndDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<PaymentMethodSalesResponse> paymentMethodSales = new ArrayList<>();
        
        // Get total sales for percentage calculation
        BigDecimal totalSales = orderRepository.getTotalSalesByDateRange(startDate, endDate);
        if (totalSales == null) totalSales = BigDecimal.ZERO;
        
        for (PaymentMethod paymentMethod : PaymentMethod.values()) {
            BigDecimal methodSales = orderRepository.getTotalSalesByPaymentMethodAndDateRange(paymentMethod, startDate, endDate);
            Long methodOrders = orderRepository.countByPaymentMethodAndDateRange(paymentMethod, startDate, endDate);
            BigDecimal averageOrderValue = methodOrders > 0 ? methodSales.divide(BigDecimal.valueOf(methodOrders), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            BigDecimal percentage = totalSales.compareTo(BigDecimal.ZERO) > 0 ? 
                methodSales.multiply(BigDecimal.valueOf(100)).divide(totalSales, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            
            paymentMethodSales.add(new PaymentMethodSalesResponse(
                paymentMethod,
                methodSales != null ? methodSales : BigDecimal.ZERO,
                methodOrders,
                averageOrderValue,
                percentage,
                null
            ));
        }
        
        return paymentMethodSales;
    }

    public SalesDataResponse getTodaySales() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(23, 59, 59);
        return getSalesByDateRange(todayStart, todayEnd);
    }

    public SalesDataResponse getTodaySalesByBusiness(Long businessId) {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(23, 59, 59);
        return getSalesByDateRangeAndBusiness(businessId, todayStart, todayEnd);
    }

    public SalesDataResponse getThisMonthSales() {
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = LocalDate.now().atTime(23, 59, 59);
        return getSalesByDateRange(monthStart, monthEnd);
    }

    public SalesDataResponse getThisMonthSalesByBusiness(Long businessId) {
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = LocalDate.now().atTime(23, 59, 59);
        return getSalesByDateRangeAndBusiness(businessId, monthStart, monthEnd);
    }

    public SalesDataResponse getThisYearSales() {
        LocalDateTime yearStart = LocalDate.now().withDayOfYear(1).atStartOfDay();
        LocalDateTime yearEnd = LocalDate.now().atTime(23, 59, 59);
        return getSalesByDateRange(yearStart, yearEnd);
    }

    public SalesDataResponse getThisYearSalesByBusiness(Long businessId) {
        LocalDateTime yearStart = LocalDate.now().withDayOfYear(1).atStartOfDay();
        LocalDateTime yearEnd = LocalDate.now().atTime(23, 59, 59);
        return getSalesByDateRangeAndBusiness(businessId, yearStart, yearEnd);
    }
}
