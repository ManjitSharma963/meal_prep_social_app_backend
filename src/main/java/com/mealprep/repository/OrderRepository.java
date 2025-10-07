package com.mealprep.repository;

import com.mealprep.entity.Order;
import com.mealprep.entity.PaymentMethod;
import com.mealprep.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Find orders by customer mobile
    List<Order> findByCustomerMobileContainingIgnoreCase(String customerMobile);
    
    // Find orders by customer mobile and business
    List<Order> findByCustomerMobileContainingIgnoreCaseAndBusinessId(String customerMobile, Long businessId);
    
    // Find orders by payment status
    List<Order> findByPaymentStatus(PaymentStatus paymentStatus);
    
    // Find orders by payment status and business
    List<Order> findByPaymentStatusAndBusinessId(PaymentStatus paymentStatus, Long businessId);
    
    // Find orders by payment method
    List<Order> findByPaymentMethod(PaymentMethod paymentMethod);
    
    // Find orders by payment method and business
    List<Order> findByPaymentMethodAndBusinessId(PaymentMethod paymentMethod, Long businessId);
    
    // Find orders by date range
    List<Order> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    // Find orders by date range and business
    List<Order> findByOrderDateBetweenAndBusinessId(LocalDateTime startDate, LocalDateTime endDate, Long businessId);
    
    // Find all orders by business
    List<Order> findByBusinessId(Long businessId);
    
    // Find orders by total amount range
    List<Order> findByTotalAmountBetween(BigDecimal minAmount, BigDecimal maxAmount);
    
    // Get total sales for date range
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate AND o.paymentStatus = 'PAID'")
    BigDecimal getTotalSalesByDateRange(@Param("startDate") LocalDateTime startDate, 
                                      @Param("endDate") LocalDateTime endDate);
    
    // Get total sales for date range by business
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate AND o.paymentStatus = 'PAID' AND o.business.id = :businessId")
    BigDecimal getTotalSalesByDateRangeAndBusinessId(@Param("startDate") LocalDateTime startDate, 
                                                    @Param("endDate") LocalDateTime endDate,
                                                    @Param("businessId") Long businessId);
    
    // Get total sales by payment method
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.paymentMethod = :paymentMethod AND o.paymentStatus = 'PAID'")
    BigDecimal getTotalSalesByPaymentMethod(@Param("paymentMethod") PaymentMethod paymentMethod);
    
    // Get total sales by payment method and business
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.paymentMethod = :paymentMethod AND o.paymentStatus = 'PAID' AND o.business.id = :businessId")
    BigDecimal getTotalSalesByPaymentMethodAndBusinessId(@Param("paymentMethod") PaymentMethod paymentMethod, @Param("businessId") Long businessId);
    
    // Get sales summary by date range
    @Query("SELECT o.paymentMethod, COUNT(o), SUM(o.totalAmount) FROM Order o " +
           "WHERE o.orderDate BETWEEN :startDate AND :endDate AND o.paymentStatus = 'PAID' " +
           "GROUP BY o.paymentMethod")
    List<Object[]> getSalesSummaryByPaymentMethod(@Param("startDate") LocalDateTime startDate, 
                                                 @Param("endDate") LocalDateTime endDate);
    
    // Get sales summary by date range and business
    @Query("SELECT o.paymentMethod, COUNT(o), SUM(o.totalAmount) FROM Order o " +
           "WHERE o.orderDate BETWEEN :startDate AND :endDate AND o.paymentStatus = 'PAID' AND o.business.id = :businessId " +
           "GROUP BY o.paymentMethod")
    List<Object[]> getSalesSummaryByPaymentMethodAndBusinessId(@Param("startDate") LocalDateTime startDate, 
                                                              @Param("endDate") LocalDateTime endDate,
                                                              @Param("businessId") Long businessId);
    
    // Get orders with items (for receipt generation)
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.orderItems oi LEFT JOIN FETCH oi.recipe WHERE o.id = :orderId")
    Order findByIdWithItems(@Param("orderId") Long orderId);
    
    // Get orders with minimal recipe data using native query (optimized)
    @Query(value = "SELECT o.id, o.customer_mobile, o.order_date, o.subtotal, o.tax_amount, o.discount_amount, " +
                   "o.total_amount, o.payment_status, o.payment_method, o.promo_code, " +
                   "oi.id, oi.quantity, oi.item_total, " +
                   "r.id, r.title, r.price " +
                   "FROM orders o " +
                   "LEFT JOIN order_items oi ON o.id = oi.order_id " +
                   "LEFT JOIN recipes r ON oi.recipe_id = r.id " +
                   "WHERE o.id = :orderId", nativeQuery = true)
    List<Object[]> findOrderWithMinimalRecipeDataById(@Param("orderId") Long orderId);
    
    // Get all orders with minimal recipe data using native query (optimized)
    @Query(value = "SELECT o.id, o.customer_mobile, o.order_date, o.subtotal, o.tax_amount, o.discount_amount, " +
                   "o.total_amount, o.payment_status, o.payment_method, o.promo_code, " +
                   "oi.id, oi.quantity, oi.item_total, " +
                   "r.id, r.title, r.price " +
                   "FROM orders o " +
                   "LEFT JOIN order_items oi ON o.id = oi.order_id " +
                   "LEFT JOIN recipes r ON oi.recipe_id = r.id", nativeQuery = true)
    List<Object[]> findAllOrdersWithMinimalRecipeData();
    
    // Get all orders with minimal recipe data by business using native query (optimized)
    @Query(value = "SELECT o.id, o.customer_mobile, o.order_date, o.subtotal, o.tax_amount, o.discount_amount, " +
                   "o.total_amount, o.payment_status, o.payment_method, o.promo_code, " +
                   "oi.id, oi.quantity, oi.item_total, " +
                   "r.id, r.title, r.price " +
                   "FROM orders o " +
                   "LEFT JOIN order_items oi ON o.id = oi.order_id " +
                   "LEFT JOIN recipes r ON oi.recipe_id = r.id " +
                   "WHERE o.business_id = :businessId", nativeQuery = true)
    List<Object[]> findAllOrdersWithMinimalRecipeDataByBusinessId(@Param("businessId") Long businessId);
    
    // Get order with minimal recipe data by ID and business using native query (optimized)
    @Query(value = "SELECT o.id, o.customer_mobile, o.order_date, o.subtotal, o.tax_amount, o.discount_amount, " +
                   "o.total_amount, o.payment_status, o.payment_method, o.promo_code, " +
                   "oi.id, oi.quantity, oi.item_total, " +
                   "r.id, r.title, r.price " +
                   "FROM orders o " +
                   "LEFT JOIN order_items oi ON o.id = oi.order_id " +
                   "LEFT JOIN recipes r ON oi.recipe_id = r.id " +
                   "WHERE o.id = :orderId AND o.business_id = :businessId", nativeQuery = true)
    List<Object[]> findOrderWithMinimalRecipeDataByIdAndBusinessId(@Param("orderId") Long orderId, @Param("businessId") Long businessId);
}
