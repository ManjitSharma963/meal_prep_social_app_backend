package com.mealprep.controller;

import com.mealprep.dto.SalesDataResponse;
import com.mealprep.dto.SalesSummaryResponse;
import com.mealprep.dto.DailySalesResponse;
import com.mealprep.dto.MonthlySalesResponse;
import com.mealprep.dto.PaymentMethodSalesResponse;
import com.mealprep.entity.PaymentMethod;
import com.mealprep.service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/sales")
public class SalesController {

    @Autowired
    private SalesService salesService;

    // GET /sales/summary - Get overall sales summary
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<SalesSummaryResponse> getSalesSummary() {
        SalesSummaryResponse summary = salesService.getSalesSummary();
        return ResponseEntity.ok(summary);
    }

    // GET /sales/summary/business/{businessId} - Get sales summary for specific business
    @GetMapping("/summary/business/{businessId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<SalesSummaryResponse> getSalesSummaryByBusiness(@PathVariable Long businessId) {
        SalesSummaryResponse summary = salesService.getSalesSummaryByBusiness(businessId);
        return ResponseEntity.ok(summary);
    }

    // GET /sales/date-range - Get sales data for date range
    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<SalesDataResponse> getSalesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        SalesDataResponse salesData = salesService.getSalesByDateRange(startDate, endDate);
        return ResponseEntity.ok(salesData);
    }

    // GET /sales/date-range/business/{businessId} - Get sales data for date range by business
    @GetMapping("/date-range/business/{businessId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<SalesDataResponse> getSalesByDateRangeAndBusiness(
            @PathVariable Long businessId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        SalesDataResponse salesData = salesService.getSalesByDateRangeAndBusiness(businessId, startDate, endDate);
        return ResponseEntity.ok(salesData);
    }

    // GET /sales/daily - Get daily sales for date range
    @GetMapping("/daily")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<DailySalesResponse>> getDailySales(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailySalesResponse> dailySales = salesService.getDailySales(startDate, endDate);
        return ResponseEntity.ok(dailySales);
    }

    // GET /sales/daily/business/{businessId} - Get daily sales for business
    @GetMapping("/daily/business/{businessId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<DailySalesResponse>> getDailySalesByBusiness(
            @PathVariable Long businessId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailySalesResponse> dailySales = salesService.getDailySalesByBusiness(businessId, startDate, endDate);
        return ResponseEntity.ok(dailySales);
    }

    // GET /sales/monthly - Get monthly sales for year
    @GetMapping("/monthly")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<MonthlySalesResponse>> getMonthlySales(@RequestParam int year) {
        List<MonthlySalesResponse> monthlySales = salesService.getMonthlySales(year);
        return ResponseEntity.ok(monthlySales);
    }

    // GET /sales/monthly/business/{businessId} - Get monthly sales for business
    @GetMapping("/monthly/business/{businessId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<MonthlySalesResponse>> getMonthlySalesByBusiness(
            @PathVariable Long businessId, 
            @RequestParam int year) {
        List<MonthlySalesResponse> monthlySales = salesService.getMonthlySalesByBusiness(businessId, year);
        return ResponseEntity.ok(monthlySales);
    }

    // GET /sales/payment-methods - Get sales by payment method
    @GetMapping("/payment-methods")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<PaymentMethodSalesResponse>> getSalesByPaymentMethod() {
        List<PaymentMethodSalesResponse> paymentMethodSales = salesService.getSalesByPaymentMethod();
        return ResponseEntity.ok(paymentMethodSales);
    }

    // GET /sales/payment-methods/business/{businessId} - Get sales by payment method for business
    @GetMapping("/payment-methods/business/{businessId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<PaymentMethodSalesResponse>> getSalesByPaymentMethodAndBusiness(@PathVariable Long businessId) {
        List<PaymentMethodSalesResponse> paymentMethodSales = salesService.getSalesByPaymentMethodAndBusiness(businessId);
        return ResponseEntity.ok(paymentMethodSales);
    }

    // GET /sales/payment-methods/date-range - Get sales by payment method for date range
    @GetMapping("/payment-methods/date-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<PaymentMethodSalesResponse>> getSalesByPaymentMethodAndDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<PaymentMethodSalesResponse> paymentMethodSales = salesService.getSalesByPaymentMethodAndDateRange(startDate, endDate);
        return ResponseEntity.ok(paymentMethodSales);
    }

    // GET /sales/today - Get today's sales
    @GetMapping("/today")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<SalesDataResponse> getTodaySales() {
        SalesDataResponse todaySales = salesService.getTodaySales();
        return ResponseEntity.ok(todaySales);
    }

    // GET /sales/today/business/{businessId} - Get today's sales for business
    @GetMapping("/today/business/{businessId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<SalesDataResponse> getTodaySalesByBusiness(@PathVariable Long businessId) {
        SalesDataResponse todaySales = salesService.getTodaySalesByBusiness(businessId);
        return ResponseEntity.ok(todaySales);
    }

    // GET /sales/this-month - Get this month's sales
    @GetMapping("/this-month")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<SalesDataResponse> getThisMonthSales() {
        SalesDataResponse monthSales = salesService.getThisMonthSales();
        return ResponseEntity.ok(monthSales);
    }

    // GET /sales/this-month/business/{businessId} - Get this month's sales for business
    @GetMapping("/this-month/business/{businessId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<SalesDataResponse> getThisMonthSalesByBusiness(@PathVariable Long businessId) {
        SalesDataResponse monthSales = salesService.getThisMonthSalesByBusiness(businessId);
        return ResponseEntity.ok(monthSales);
    }

    // GET /sales/this-year - Get this year's sales
    @GetMapping("/this-year")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<SalesDataResponse> getThisYearSales() {
        SalesDataResponse yearSales = salesService.getThisYearSales();
        return ResponseEntity.ok(yearSales);
    }

    // GET /sales/this-year/business/{businessId} - Get this year's sales for business
    @GetMapping("/this-year/business/{businessId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<SalesDataResponse> getThisYearSalesByBusiness(@PathVariable Long businessId) {
        SalesDataResponse yearSales = salesService.getThisYearSalesByBusiness(businessId);
        return ResponseEntity.ok(yearSales);
    }
}
