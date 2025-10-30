package com.mealprep.service;

import com.mealprep.dto.*;
import com.mealprep.entity.*;
import com.mealprep.repository.OrderRepository;
import com.mealprep.repository.RecipeRepository;
import com.mealprep.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RecipeRepository recipeRepository;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private InventoryDeductionService inventoryDeductionService;
    
    // Get current business ID from JWT token
    private Long getCurrentBusinessId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getCredentials() instanceof String) {
            String token = (String) authentication.getCredentials();
            return jwtUtils.getBusinessIdFromJwtToken(token);
        }
        return null;
    }

    // Create order
    public Order createOrder(OrderRequest request) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            throw new RuntimeException("Business ID not found in token");
        }
        
        Order order = new Order();
        order.setCustomerMobile(request.getCustomerMobile());
        order.setOrderDate(LocalDateTime.now());
        order.setTaxAmount(request.getTaxAmount() != null ? request.getTaxAmount() : BigDecimal.ZERO);
        order.setDiscountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO);
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentStatus(request.getPaymentStatus());
        order.setPromoCode(request.getPromoCode());
        
        // Assign business to the order
        Business business = new Business();
        business.setId(businessId);
        order.setBusiness(business);

        // Calculate subtotal and total
        BigDecimal subtotal = calculateSubtotal(request.getOrderItems());
        order.setSubtotal(subtotal);
        
        BigDecimal totalAmount = subtotal
                .add(order.getTaxAmount())
                .subtract(order.getDiscountAmount());
        order.setTotalAmount(totalAmount);

        // Save the order first to get an ID
        Order savedOrder = orderRepository.save(order);

        // Create and save order items after order is saved
        List<OrderItem> orderItems = createOrderItems(savedOrder, request.getOrderItems());
        savedOrder.setOrderItems(orderItems);

        // Save the order again to persist the order items
        Order finalOrder = orderRepository.save(savedOrder);
        
        // Automatically deduct inventory for this order
        try {
            inventoryDeductionService.deductInventoryForOrder(finalOrder);
            System.out.println("Inventory automatically deducted for order #" + finalOrder.getId());
        } catch (Exception e) {
            System.err.println("Error deducting inventory for order #" + finalOrder.getId() + ": " + e.getMessage());
            // Don't fail the order creation if inventory deduction fails
        }
        
        return finalOrder;
    }

    // Get order by ID (only if it belongs to current business)
    public Optional<Order> getOrderById(Long id) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            List<Object[]> results = orderRepository.findOrderWithMinimalRecipeDataByIdAndBusinessId(id, businessId);
            if (results.isEmpty()) {
                return Optional.empty();
            }
            List<Order> orders = convertProjectionResultsToOrders(results);
            return orders.stream().findFirst();
        }
        return Optional.empty();
    }
    
    // Get order by ID as summary (optimized) (only if it belongs to current business)
    public Optional<OrderSummary> getOrderSummaryById(Long id) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            List<Object[]> results = orderRepository.findOrderWithMinimalRecipeDataByIdAndBusinessId(id, businessId);
            if (results.isEmpty()) {
                return Optional.empty();
            }
            List<OrderSummary> orderSummaries = convertProjectionResultsToOrderSummaries(results);
            return orderSummaries.stream().findFirst();
        }
        return Optional.empty();
    }

    // Get order with items for receipt
    public Optional<Order> getOrderWithItems(Long id) {
        return Optional.ofNullable(orderRepository.findByIdWithItems(id));
    }

    // Get all orders (for current business)
    public List<Order> getAllOrders() {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            List<Object[]> results = orderRepository.findAllOrdersWithMinimalRecipeDataByBusinessId(businessId);
            return convertProjectionResultsToOrders(results);
        }
        return new ArrayList<>();
    }
    
    // Get all orders as summary (optimized) (for current business)
    public List<OrderSummary> getAllOrdersSummary() {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            List<Object[]> results = orderRepository.findAllOrdersWithMinimalRecipeDataByBusinessId(businessId);
            return convertProjectionResultsToOrderSummaries(results);
        }
        return new ArrayList<>();
    }

    // Get orders by customer mobile (for current business)
    public List<Order> getOrdersByCustomerMobile(String customerMobile) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return orderRepository.findByCustomerMobileContainingIgnoreCaseAndBusinessId(customerMobile, businessId);
        }
        return new ArrayList<>();
    }

    // Get orders by date range (for current business)
    public List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return orderRepository.findByOrderDateBetweenAndBusinessId(startDate, endDate, businessId);
        }
        return new ArrayList<>();
    }

    // Get orders by payment status (for current business)
    public List<Order> getOrdersByPaymentStatus(PaymentStatus paymentStatus) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return orderRepository.findByPaymentStatusAndBusinessId(paymentStatus, businessId);
        }
        return new ArrayList<>();
    }

    // Update order payment status
    public Optional<Order> updatePaymentStatus(Long orderId, PaymentStatus paymentStatus) {
        return orderRepository.findById(orderId).map(order -> {
            order.setPaymentStatus(paymentStatus);
            return orderRepository.save(order);
        });
    }

    // Generate receipt
    public Optional<ReceiptResponse> generateReceipt(Long orderId) {
        return getOrderWithItems(orderId).map(this::convertToReceiptResponse);
    }

    // Calculate subtotal
    private BigDecimal calculateSubtotal(List<OrderItemRequest> orderItems) {
        return orderItems.stream()
                .map(item -> {
                    Optional<Recipe> recipe = recipeRepository.findById(item.getFoodItemId());
                    if (recipe.isPresent() && recipe.get().getPrice() != null) {
                        return BigDecimal.valueOf(recipe.get().getPrice()).multiply(BigDecimal.valueOf(item.getQuantity()));
                    }
                    return BigDecimal.ZERO;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Create order items
    private List<OrderItem> createOrderItems(Order order, List<OrderItemRequest> orderItemRequests) {
        System.out.println("Creating order items for order ID: " + order.getId());
        System.out.println("orderItemRequests size: " + orderItemRequests.size());
        
        List<OrderItem> orderItems = orderItemRequests.stream()
                .map(itemRequest -> {
                    System.out.println("Processing item - foodItemId: " + itemRequest.getFoodItemId() + 
                                     ", quantity: " + itemRequest.getQuantity());
                    
                    Optional<Recipe> recipe = recipeRepository.findById(itemRequest.getFoodItemId());
                    if (recipe.isPresent() && recipe.get().getPrice() != null) {
                        BigDecimal itemTotal = BigDecimal.valueOf(recipe.get().getPrice())
                                .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
                        
                        OrderItem orderItem = new OrderItem(order, recipe.get(), itemRequest.getQuantity(), itemTotal);
                        // Assign business to the order item
                        orderItem.setBusiness(order.getBusiness());
                        System.out.println("Created OrderItem - " + recipe.get().getTitle() + 
                                         " x" + itemRequest.getQuantity() + " = " + itemTotal);
                        return orderItem;
                    } else {
                        System.out.println("Recipe not found for ID: " + itemRequest.getFoodItemId());
                        return null;
                    }
                })
                .filter(item -> item != null)
                .collect(Collectors.toList());
        
        System.out.println("Total order items created: " + orderItems.size());
        return orderItems;
    }

    // Convert Order to ReceiptResponse
    private ReceiptResponse convertToReceiptResponse(Order order) {
        ReceiptResponse receipt = new ReceiptResponse();
        receipt.setOrderId(order.getId());
        receipt.setOrderNumber("ORD-" + String.format("%06d", order.getId()));
        receipt.setCustomerMobile(order.getCustomerMobile());
        receipt.setOrderDate(order.getOrderDate());
        receipt.setSubtotal(order.getSubtotal());
        receipt.setTaxAmount(order.getTaxAmount());
        receipt.setDiscountAmount(order.getDiscountAmount());
        receipt.setTotalAmount(order.getTotalAmount());
        receipt.setPaymentMethod(order.getPaymentMethod());
        receipt.setPaymentStatus(order.getPaymentStatus());
        receipt.setPromoCode(order.getPromoCode());

        // Convert order items to receipt items
        List<ReceiptResponse.ReceiptItem> receiptItems = order.getOrderItems().stream()
                .map(orderItem -> new ReceiptResponse.ReceiptItem(
                        orderItem.getRecipe().getTitle(),
                        orderItem.getQuantity(),
                        BigDecimal.valueOf(orderItem.getRecipe().getPrice()),
                        orderItem.getItemTotal()
                ))
                .collect(Collectors.toList());
        receipt.setItems(receiptItems);

        return receipt;
    }
    
    // Convert Order to OrderSummary (optimized)
    private OrderSummary convertToOrderSummary(Order order) {
        OrderSummary summary = new OrderSummary();
        summary.setId(order.getId());
        summary.setCustomerMobile(order.getCustomerMobile());
        summary.setOrderDate(order.getOrderDate());
        summary.setSubtotal(order.getSubtotal());
        summary.setTaxAmount(order.getTaxAmount());
        summary.setDiscountAmount(order.getDiscountAmount());
        summary.setTotalAmount(order.getTotalAmount());
        summary.setPaymentStatus(order.getPaymentStatus());
        summary.setPaymentMethod(order.getPaymentMethod());
        summary.setPromoCode(order.getPromoCode());
        
        // Convert order items to summary format
        if (order.getOrderItems() != null) {
            List<OrderItemSummary> itemSummaries = order.getOrderItems().stream()
                    .map(this::convertToOrderItemSummary)
                    .collect(Collectors.toList());
            summary.setOrderItems(itemSummaries);
        }
        
        return summary;
    }
    
    // Convert OrderItem to OrderItemSummary (optimized)
    private OrderItemSummary convertToOrderItemSummary(OrderItem orderItem) {
        OrderItemSummary summary = new OrderItemSummary();
        summary.setId(orderItem.getId());
        summary.setQuantity(orderItem.getQuantity());
        summary.setItemTotal(orderItem.getItemTotal());
        
        // Create minimal recipe summary
        if (orderItem.getRecipe() != null) {
            RecipeSummary recipeSummary = new RecipeSummary(
                orderItem.getRecipe().getId(),
                orderItem.getRecipe().getTitle(),
                BigDecimal.valueOf(orderItem.getRecipe().getPrice())
            );
            summary.setRecipe(recipeSummary);
        }
        
        return summary;
    }
    
    // Convert projection results to OrderSummary objects (optimized)
    private List<OrderSummary> convertProjectionResultsToOrderSummaries(List<Object[]> results) {
        Map<Long, OrderSummary> orderMap = new HashMap<>();
        
        for (Object[] row : results) {
            // Extract order data (first 10 fields)
            Long orderId = (Long) row[0];
            String customerMobile = (String) row[1];
            LocalDateTime orderDate = convertToLocalDateTime(row[2]);
            BigDecimal subtotal = (BigDecimal) row[3];
            BigDecimal taxAmount = (BigDecimal) row[4];
            BigDecimal discountAmount = (BigDecimal) row[5];
            BigDecimal totalAmount = (BigDecimal) row[6];
            PaymentStatus paymentStatus = convertToPaymentStatus(row[7]);
            PaymentMethod paymentMethod = convertToPaymentMethod(row[8]);
            String promoCode = (String) row[9];
            
            // Get or create order summary
            OrderSummary orderSummary = orderMap.computeIfAbsent(orderId, id -> {
                OrderSummary summary = new OrderSummary();
                summary.setId(id);
                summary.setCustomerMobile(customerMobile);
                summary.setOrderDate(orderDate);
                summary.setSubtotal(subtotal);
                summary.setTaxAmount(taxAmount);
                summary.setDiscountAmount(discountAmount);
                summary.setTotalAmount(totalAmount);
                summary.setPaymentStatus(paymentStatus);
                summary.setPaymentMethod(paymentMethod);
                summary.setPromoCode(promoCode);
                summary.setOrderItems(new ArrayList<>());
                return summary;
            });
            
            // Extract order item data (fields 10-12)
            Long orderItemId = (Long) row[10];
            if (orderItemId != null) {
                Integer quantity = (Integer) row[11];
                BigDecimal itemTotal = (BigDecimal) row[12];
                
                // Extract recipe data (fields 13-15)
                Long recipeId = (Long) row[13];
                String recipeTitle = (String) row[14];
                Double recipePrice = (Double) row[15];
                
                if (recipeId != null) {
                    RecipeSummary recipeSummary = new RecipeSummary(
                        recipeId, 
                        recipeTitle, 
                        BigDecimal.valueOf(recipePrice)
                    );
                    
                    OrderItemSummary orderItemSummary = new OrderItemSummary(
                        orderItemId,
                        recipeSummary,
                        quantity,
                        itemTotal
                    );
                    
                    orderSummary.getOrderItems().add(orderItemSummary);
                }
            }
        }
        
        return new ArrayList<>(orderMap.values());
    }
    
    // Convert projection results to Order objects (optimized)
    private List<Order> convertProjectionResultsToOrders(List<Object[]> results) {
        Map<Long, Order> orderMap = new HashMap<>();
        
        for (Object[] row : results) {
            // Extract order data (first 10 fields)
            Long orderId = (Long) row[0];
            String customerMobile = (String) row[1];
            LocalDateTime orderDate = convertToLocalDateTime(row[2]);
            BigDecimal subtotal = (BigDecimal) row[3];
            BigDecimal taxAmount = (BigDecimal) row[4];
            BigDecimal discountAmount = (BigDecimal) row[5];
            BigDecimal totalAmount = (BigDecimal) row[6];
            PaymentStatus paymentStatus = convertToPaymentStatus(row[7]);
            PaymentMethod paymentMethod = convertToPaymentMethod(row[8]);
            String promoCode = (String) row[9];
            
            // Get or create order
            Order order = orderMap.computeIfAbsent(orderId, id -> {
                Order newOrder = new Order();
                newOrder.setId(id);
                newOrder.setCustomerMobile(customerMobile);
                newOrder.setOrderDate(orderDate);
                newOrder.setSubtotal(subtotal);
                newOrder.setTaxAmount(taxAmount);
                newOrder.setDiscountAmount(discountAmount);
                newOrder.setTotalAmount(totalAmount);
                newOrder.setPaymentStatus(paymentStatus);
                newOrder.setPaymentMethod(paymentMethod);
                newOrder.setPromoCode(promoCode);
                newOrder.setOrderItems(new ArrayList<>());
                return newOrder;
            });
            
            // Extract order item data (fields 10-12)
            Long orderItemId = (Long) row[10];
            if (orderItemId != null) {
                Integer quantity = (Integer) row[11];
                BigDecimal itemTotal = (BigDecimal) row[12];
                
                // Extract recipe data (fields 13-15)
                Long recipeId = (Long) row[13];
                String recipeTitle = (String) row[14];
                Double recipePrice = (Double) row[15];
                
                if (recipeId != null) {
                    // Create a minimal Recipe object with only essential fields
                    Recipe recipe = new Recipe();
                    recipe.setId(recipeId);
                    recipe.setTitle(recipeTitle);
                    recipe.setPrice(recipePrice);
                    
                    OrderItem orderItem = new OrderItem();
                    orderItem.setId(orderItemId);
                    orderItem.setOrder(order);
                    orderItem.setRecipe(recipe);
                    orderItem.setQuantity(quantity);
                    orderItem.setItemTotal(itemTotal);
                    
                    order.getOrderItems().add(orderItem);
                }
            }
        }
        
        return new ArrayList<>(orderMap.values());
    }
    
    // Helper method to convert Timestamp to LocalDateTime
    private LocalDateTime convertToLocalDateTime(Object timestamp) {
        if (timestamp == null) {
            return null;
        }
        if (timestamp instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) timestamp).toLocalDateTime();
        }
        if (timestamp instanceof LocalDateTime) {
            return (LocalDateTime) timestamp;
        }
        throw new IllegalArgumentException("Cannot convert " + timestamp.getClass() + " to LocalDateTime");
    }
    
    // Helper method to convert String to PaymentStatus
    private PaymentStatus convertToPaymentStatus(Object status) {
        if (status == null) {
            return null;
        }
        if (status instanceof PaymentStatus) {
            return (PaymentStatus) status;
        }
        if (status instanceof String) {
            try {
                return PaymentStatus.valueOf((String) status);
            } catch (IllegalArgumentException e) {
                return PaymentStatus.PENDING; // Default value
            }
        }
        throw new IllegalArgumentException("Cannot convert " + status.getClass() + " to PaymentStatus");
    }
    
    // Helper method to convert String to PaymentMethod
    private PaymentMethod convertToPaymentMethod(Object method) {
        if (method == null) {
            return null;
        }
        if (method instanceof PaymentMethod) {
            return (PaymentMethod) method;
        }
        if (method instanceof String) {
            try {
                return PaymentMethod.valueOf((String) method);
            } catch (IllegalArgumentException e) {
                return null; // PaymentMethod can be null
            }
        }
        throw new IllegalArgumentException("Cannot convert " + method.getClass() + " to PaymentMethod");
    }
}
