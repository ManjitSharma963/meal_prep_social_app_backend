package com.mealprep.controller;

import com.mealprep.dto.OrderRequest;
import com.mealprep.dto.OrderSummary;
import com.mealprep.dto.ReceiptResponse;
import com.mealprep.entity.Order;
import com.mealprep.entity.PaymentStatus;
import com.mealprep.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/pos/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // GET /pos/orders - Get all orders
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<Order>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }
    
    // GET /pos/orders/summary - Get all orders as summary (optimized)
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<OrderSummary>> getAllOrdersSummary() {
        List<OrderSummary> orders = orderService.getAllOrdersSummary();
        return ResponseEntity.ok(orders);
    }

    // GET /pos/orders/{id} - Get order by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Optional<Order> order = orderService.getOrderById(id);
        return order.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    // GET /pos/orders/{id}/summary - Get order by ID as summary (optimized)
    @GetMapping("/{id}/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<OrderSummary> getOrderSummaryById(@PathVariable Long id) {
        Optional<OrderSummary> order = orderService.getOrderSummaryById(id);
        return order.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    // GET /pos/orders/customer/{customerMobile} - Get orders by customer mobile
    @GetMapping("/customer/{customerMobile}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<Order>> getOrdersByCustomerMobile(@PathVariable String customerMobile) {
        List<Order> orders = orderService.getOrdersByCustomerMobile(customerMobile);
        return ResponseEntity.ok(orders);
    }

    // GET /pos/orders/date-range - Get orders by date range
    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<Order>> getOrdersByDateRange(
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {
        List<Order> orders = orderService.getOrdersByDateRange(startDate, endDate);
        return ResponseEntity.ok(orders);
    }

    // GET /pos/orders/payment-status/{status} - Get orders by payment status
    @GetMapping("/payment-status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<Order>> getOrdersByPaymentStatus(@PathVariable PaymentStatus status) {
        List<Order> orders = orderService.getOrdersByPaymentStatus(status);
        return ResponseEntity.ok(orders);
    }

    // POST /pos/orders - Create new order
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Order> createOrder(@Valid @RequestBody OrderRequest request) {
        try {
            System.out.println("Creating order: " + request.toString());
            System.out.println("getOrderItems order: " + request.getOrderItems());
            Order order = orderService.createOrder(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // PATCH /pos/orders/{id}/payment-status - Update payment status
    @PatchMapping("/{id}/payment-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Order> updatePaymentStatus(@PathVariable Long id, 
                                                   @RequestParam PaymentStatus status) {
        Optional<Order> order = orderService.updatePaymentStatus(id, status);
        return order.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    // GET /pos/orders/{id}/receipt - Generate receipt
    @GetMapping("/{id}/receipt")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ReceiptResponse> generateReceipt(@PathVariable Long id) {
        Optional<ReceiptResponse> receipt = orderService.generateReceipt(id);
        return receipt.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Order service is running!");
    }
}
