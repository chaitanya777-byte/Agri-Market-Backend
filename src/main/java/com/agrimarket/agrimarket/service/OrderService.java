package com.agrimarket.agrimarket.service;


import com.agrimarket.agrimarket.dto.OrderDTO;
import com.agrimarket.agrimarket.entity.*;
import com.agrimarket.agrimarket.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private BuyerRepository buyerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    // CREATE ORDER METHODS
    public OrderDTO createOrder(Long buyerId, OrderDTO orderDTO) {
        Buyer buyer = buyerRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer not found"));

        Order order = new Order(buyer, orderDTO.getDeliveryAddress());
        order.setPaymentMethod(orderDTO.getPaymentMethod());
        order.setOrderNotes(orderDTO.getOrderNotes());
        order.setDeliveryTimeSlot(orderDTO.getDeliveryTimeSlot());
        order.setDeliveryDate(orderDTO.getDeliveryDate());

        // Add items to order
        if (orderDTO.getItems() != null && !orderDTO.getItems().isEmpty()) {
            for (OrderDTO.OrderItemDTO itemDTO : orderDTO.getItems()) {
                Product product = productRepository.findById(itemDTO.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found: " + itemDTO.getProductId()));

                // Check product availability
                if (product.getStatus() != Product.ProductStatus.AVAILABLE) {
                    throw new RuntimeException("Product is not available: " + product.getName());
                }

                // Check stock
                if (product.getQuantity().compareTo(itemDTO.getQuantity()) < 0) {
                    throw new RuntimeException("Insufficient stock for product: " + product.getName());
                }

                OrderItem orderItem = new OrderItem(product, itemDTO.getQuantity());
                order.addItem(orderItem);

                // Update product stock
                product.setQuantity(product.getQuantity().subtract(itemDTO.getQuantity()));
                productRepository.save(product);
            }
        }

        // Set delivery fee and calculate totals
        order.calculateTax(BigDecimal.valueOf(0.05)); // 5% tax
        order.calculateTotalAmount();

        order = orderRepository.save(order);

        // Update buyer's last order date and loyalty points
        buyer.setLastOrderDate(LocalDateTime.now());
        buyer.addLoyaltyPoints((int) (order.getFinalAmount().doubleValue() / 10)); // 1 point per ₹10
        buyerRepository.save(buyer);

        return new OrderDTO(order);
    }

    public OrderDTO createOrderFromCart(Long buyerId, OrderDTO orderDTO) {
        Cart cart = cartRepository.findByBuyerId(buyerId)
                .orElseThrow(() -> new RuntimeException("Cart not found or empty"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // Convert cart items to order items
        List<OrderDTO.OrderItemDTO> orderItems = cart.getItems().stream()
                .map(cartItem -> new OrderDTO.OrderItemDTO(
                        cartItem.getProduct().getId(),
                        cartItem.getQuantity(),
                        cartItem.getUnitPrice()
                ))
                .toList();

        orderDTO.setItems(orderItems);

        OrderDTO createdOrder = createOrder(buyerId, orderDTO);

        // Clear cart after successful order
        cart.clearCart();
        cartRepository.save(cart);

        return createdOrder;
    }

    // GET ORDER METHODS
    public Page<OrderDTO> getBuyerOrders(Long buyerId, Pageable pageable) {
        return orderRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId, pageable)
                .map(OrderDTO::new);
    }

    public OrderDTO getOrderById(Long orderId, Long buyerId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Check if order belongs to the buyer or if it's a farmer checking their order
        if (!order.getBuyer().getId().equals(buyerId)){
            throw new RuntimeException("Access denied: Order does not belong to user");
        }

        return new OrderDTO(order);
    }

    public Optional<OrderDTO> getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .map(OrderDTO::new);
    }

    // UPDATE ORDER METHODS
    public OrderDTO updateOrderStatus(Long orderId, Order.OrderStatus status, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));


        order = orderRepository.save(order);
        return new OrderDTO(order);
    }

    public OrderDTO cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Check if order belongs to the user
        if (!order.getBuyer().getId().equals(userId)) {
            throw new RuntimeException("Access denied: Order does not belong to user");
        }

        // Check if order can be cancelled
        if (order.getStatus() != Order.OrderStatus.PENDING &&
                order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new RuntimeException("Order cannot be cancelled at this stage");
        }

        order.setStatus(Order.OrderStatus.CANCELLED);




        order = orderRepository.save(order);
        return new OrderDTO(order);
    }


    // ORDER REVIEW METHODS
    public void addOrderReview(Long orderId, Long buyerId, Integer rating, String comment) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getBuyer().getId().equals(buyerId)) {
            throw new RuntimeException("Access denied: Order does not belong to user");
        }

        if (order.getStatus() != Order.OrderStatus.DELIVERED) {
            throw new RuntimeException("Can only review delivered orders");
        }

        if (rating < 1 || rating > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        // In a complete implementation, you would save the review to a Review entity
        // For now, we'll add it to order notes
        String reviewNote = String.format("Review: %d/5 stars - %s", rating, comment);
        String currentNotes = order.getOrderNotes() != null ? order.getOrderNotes() : "";
        order.setOrderNotes(currentNotes + "\n" + reviewNote);

        orderRepository.save(order);

        // Update product ratings (simplified)
        updateProductRatings(order, rating);
    }

    // FARMER-SPECIFIC ORDER METHODS
    public Page<Order> getFarmerOrders(Long farmerId, Pageable pageable) {
        return orderRepository.findOrdersByFarmerId(farmerId, pageable);
    }

    public Map<String, Object> getFarmerOrderStatistics(Long farmerId) {
        List<Order> orders = orderRepository.findOrdersByFarmerId(farmerId);
        Map<String, Object> stats = new HashMap<>();

        // Count by status
        Map<String, Long> statusCounts = new HashMap<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (Order order : orders) {
            statusCounts.merge(order.getStatus().toString(), 1L, Long::sum);

            // Calculate farmer's revenue from this order
            BigDecimal orderRevenue = order.getItems().stream()
                    .filter(item -> item.getProduct().getFarmer().getId().equals(farmerId))
                    .map(OrderItem::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            totalRevenue = totalRevenue.add(orderRevenue);
        }

        stats.put("totalOrders", orders.size());
        stats.put("totalRevenue", totalRevenue);
        stats.put("statusDistribution", statusCounts);
        stats.put("averageOrderValue", orders.isEmpty() ? BigDecimal.ZERO :
                totalRevenue.divide(BigDecimal.valueOf(orders.size()), 2, RoundingMode.HALF_UP));

        return stats;
    }

    // PRIVATE HELPER METHODS
    private boolean hasOrderAccess(Order order, Long userId) {
        // Check if user is a farmer who has products in this order
        return order.getItems().stream()
                .anyMatch(item -> item.getProduct().getFarmer().getId().equals(userId));
    }

    private void validateStatusUpdate(Order order, Order.OrderStatus newStatus, Long userId) {
        Order.OrderStatus currentStatus = order.getStatus();

        // Buyers can only cancel orders
        if (order.getBuyer().getId().equals(userId)) {
            if (newStatus != Order.OrderStatus.CANCELLED) {
                throw new RuntimeException("Buyers can only cancel orders");
            }
            if (currentStatus != Order.OrderStatus.PENDING &&
                    currentStatus != Order.OrderStatus.CONFIRMED) {
                throw new RuntimeException("Order cannot be cancelled at this stage");
            }
        }

        // Farmers can update order progress
        if (hasOrderAccess(order, userId)) {
            validateFarmerStatusUpdate(currentStatus, newStatus);
        }
    }

    private void validateFarmerStatusUpdate(Order.OrderStatus current, Order.OrderStatus newStatus) {
        // Define valid status transitions for farmers
        Map<Order.OrderStatus, List<Order.OrderStatus>> validTransitions = Map.of(
                Order.OrderStatus.PENDING, List.of(Order.OrderStatus.CONFIRMED, Order.OrderStatus.CANCELLED),
                Order.OrderStatus.CONFIRMED, List.of(Order.OrderStatus.PROCESSING, Order.OrderStatus.CANCELLED),
                Order.OrderStatus.PROCESSING, List.of(Order.OrderStatus.SHIPPED),
                Order.OrderStatus.SHIPPED, List.of(Order.OrderStatus.DELIVERED)
        );

        List<Order.OrderStatus> allowed = validTransitions.get(current);
        if (allowed == null || !allowed.contains(newStatus)) {
            throw new RuntimeException("Invalid status transition from " + current + " to " + newStatus);
        }
    }

    private void handleStatusChange(Order order, Order.OrderStatus newStatus) {
        switch (newStatus) {
            case CONFIRMED:
                // Create payment record
                createPaymentRecord(order);
                break;
            case SHIPPED:
                // Set expected delivery date
                order.setDeliveryDate(LocalDateTime.now().plusDays(2));
                break;
            case DELIVERED:
                order.setDeliveredAt(LocalDateTime.now());
                // Award loyalty points
                awardDeliveryLoyaltyPoints(order);
                break;
            case CANCELLED:
                handleOrderCancellation(order);
                break;
        }
    }

    private void handleOrderCancellation(Order order) {
        // Restore product quantities
        restoreProductQuantities(order);

        // Handle payment refund
        if (order.getPaymentStatus() == Payment.PaymentStatus.COMPLETED) {
            initiateRefund(order);
        }
    }

    private void restoreProductQuantities(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity().add(item.getQuantity()));
            productRepository.save(product);
        }
    }

    private void createPaymentRecord(Order order) {
        try {
            Payment payment = new Payment(order, order.getPaymentMethod(), order.getFinalAmount());
            payment.setPaymentStatus(Payment.PaymentStatus.PENDING);
            paymentRepository.save(payment);

            order.setPayment(payment);
        } catch (Exception e) {
            // Handle payment creation error
        }
    }

    private void initiateRefund(Order order) {
        try {
            if (order.getPayment() != null) {
                Payment payment = order.getPayment();
                payment.setPaymentStatus(Payment.PaymentStatus.REFUNDED);
                payment.setRefundAmount(payment.getAmount());
                paymentRepository.save(payment);

                order.setPaymentStatus(Payment.PaymentStatus.REFUNDED);
            }
        } catch (Exception e) {
            // Handle refund error
        }
    }

    private void awardDeliveryLoyaltyPoints(Order order) {
        try {
            Buyer buyer = order.getBuyer();
            int bonusPoints = (int) (order.getFinalAmount().doubleValue() / 20); // Bonus points for delivery
            buyer.addLoyaltyPoints(bonusPoints);
            buyerRepository.save(buyer);
        } catch (Exception e) {
            // Handle loyalty points error
        }
    }

    private BigDecimal calculateDeliveryFee(Order order) {
        BigDecimal baseFee = BigDecimal.valueOf(50); // Base delivery fee ₹50

        // Free delivery for orders above ₹500
        if (order.getTotalAmount().compareTo(BigDecimal.valueOf(500)) >= 0) {
            return BigDecimal.ZERO;
        }

        // Express delivery (same day) costs extra
        if (order.getDeliveryTimeSlot() != null && order.getDeliveryTimeSlot().contains("Express")) {
            return baseFee.add(BigDecimal.valueOf(30));
        }

        return baseFee;
    }

    private List<Map<String, Object>> createOrderTimeline(Order order) {
        List<Map<String, Object>> timeline = List.of(
                createTimelineEvent("Order Placed", order.getCreatedAt(), Order.OrderStatus.PENDING, order.getStatus()),
                createTimelineEvent("Order Confirmed", order.getCreatedAt().plusMinutes(30), Order.OrderStatus.CONFIRMED, order.getStatus()),
                createTimelineEvent("Processing", order.getCreatedAt().plusHours(2), Order.OrderStatus.PROCESSING, order.getStatus()),
                createTimelineEvent("Shipped", order.getCreatedAt().plusDays(1), Order.OrderStatus.SHIPPED, order.getStatus()),
                createTimelineEvent("Delivered", order.getDeliveredAt(), Order.OrderStatus.DELIVERED, order.getStatus())
        );

        return timeline.stream()
                .filter(event -> (boolean) event.get("completed"))
                .toList();
    }

    private Map<String, Object> createTimelineEvent(String description, LocalDateTime timestamp,
                                                    Order.OrderStatus eventStatus, Order.OrderStatus currentStatus) {
        Map<String, Object> event = new HashMap<>();
        event.put("description", description);
        event.put("timestamp", timestamp);
        event.put("status", eventStatus.toString());
        event.put("completed", eventStatus.ordinal() <= currentStatus.ordinal());
        return event;
    }

    private Map<String, BigDecimal> calculateMonthlySpending(List<Order> orders) {
        Map<String, BigDecimal> monthlySpending = new HashMap<>();

        orders.stream()
                .filter(order -> order.getStatus() != Order.OrderStatus.CANCELLED)
                .forEach(order -> {
                    String monthKey = order.getCreatedAt().getMonth().toString() + " " +
                            order.getCreatedAt().getYear();
                    monthlySpending.merge(monthKey, order.getFinalAmount(), BigDecimal::add);
                });

        return monthlySpending;
    }

    private void updateProductRatings(Order order, Integer rating) {
        // Simplified product rating update
        // In a real implementation, you would maintain separate Review entities
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            // Update product average rating logic would go here
            productRepository.save(product);
        }
    }

    // PUBLIC UTILITY METHODS
    public long getTotalOrderCount() {
        return orderRepository.count();
    }

    public BigDecimal getTotalRevenue() {
        return orderRepository.findAll().stream()
                .filter(order -> order.getStatus() != Order.OrderStatus.CANCELLED)
                .map(Order::getFinalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Order> getRecentOrders(int limit) {
        return orderRepository.findAll().stream()
                .sorted((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()))
                .limit(limit)
                .toList();
    }
}
