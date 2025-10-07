package com.agrimarket.agrimarket.dto;


import com.agrimarket.agrimarket.entity.Order;
import com.agrimarket.agrimarket.entity.OrderItem;
import com.agrimarket.agrimarket.entity.Payment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class OrderDTO {
    private Long id;
    private String orderNumber;
    private Order.OrderStatus status;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount = BigDecimal.ZERO;
    private BigDecimal deliveryFee;
    private BigDecimal discountAmount = BigDecimal.ZERO;
    private BigDecimal finalAmount;

    @NotBlank(message = "Delivery address is required")
    private String deliveryAddress;

    private LocalDateTime deliveryDate;
    private String deliveryTimeSlot;
    private Payment.PaymentStatus paymentStatus;

    @NotNull(message = "Payment method is required")
    private Payment.PaymentMethod paymentMethod;

    private String orderNotes;
    private Long buyerId;
    private String buyerName;
    private List<OrderItemDTO> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public OrderDTO() {}

    public OrderDTO(Order order) {
        if (order != null) {
            this.id = order.getId();
            this.orderNumber = order.getOrderNumber();
            this.status = order.getStatus();
            this.totalAmount = order.getTotalAmount();
            this.taxAmount = order.getTaxAmount();
            this.deliveryFee = order.getDeliveryFee();
            this.discountAmount = order.getDiscountAmount();
            this.finalAmount = order.getFinalAmount();
            this.deliveryAddress = order.getDeliveryAddress();
            this.deliveryDate = order.getDeliveryDate();
            this.deliveryTimeSlot = order.getDeliveryTimeSlot();
            this.paymentStatus = order.getPaymentStatus();
            this.paymentMethod = order.getPaymentMethod();
            this.orderNotes = order.getOrderNotes();
            this.createdAt = order.getCreatedAt();
            this.updatedAt = order.getUpdatedAt();

            if (order.getBuyer() != null) {
                this.buyerId = order.getBuyer().getId();
                this.buyerName = order.getBuyer().getFirstName() + " " + order.getBuyer().getLastName();
            }

            // Convert order items to DTOs
            if (order.getItems() != null) {
                this.items = order.getItems().stream()
                        .map(OrderItemDTO::new)
                        .collect(Collectors.toList());
            }
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public Order.OrderStatus getStatus() { return status; }
    public void setStatus(Order.OrderStatus status) { this.status = status; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }

    public BigDecimal getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(BigDecimal deliveryFee) { this.deliveryFee = deliveryFee; }

    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }

    public BigDecimal getFinalAmount() { return finalAmount; }
    public void setFinalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public LocalDateTime getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(LocalDateTime deliveryDate) { this.deliveryDate = deliveryDate; }

    public String getDeliveryTimeSlot() { return deliveryTimeSlot; }
    public void setDeliveryTimeSlot(String deliveryTimeSlot) { this.deliveryTimeSlot = deliveryTimeSlot; }

    public Payment.PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(Payment.PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }

    public Payment.PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(Payment.PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getOrderNotes() { return orderNotes; }
    public void setOrderNotes(String orderNotes) { this.orderNotes = orderNotes; }

    public Long getBuyerId() { return buyerId; }
    public void setBuyerId(Long buyerId) { this.buyerId = buyerId; }

    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }

    public List<OrderItemDTO> getItems() { return items; }
    public void setItems(List<OrderItemDTO> items) { this.items = items; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Inner class for Order Items
    public static class OrderItemDTO {
        private Long id;

        @NotNull(message = "Product ID is required")
        private Long productId;

        private String productName;
        private String productImageUrl;

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be positive")
        private BigDecimal quantity;

        @NotNull(message = "Unit price is required")
        @Positive(message = "Unit price must be positive")
        private BigDecimal unitPrice;

        private BigDecimal totalPrice;
        private String unit;
        private String farmerName;
        private Long farmerId;

        // Constructors
        public OrderItemDTO() {}

        public OrderItemDTO(Long productId, BigDecimal quantity, BigDecimal unitPrice) {
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.totalPrice = quantity.multiply(unitPrice);
        }

        // Constructor from OrderItem entity
        public OrderItemDTO(OrderItem orderItem) {
            if (orderItem != null) {
                this.id = orderItem.getId();
                this.quantity = orderItem.getQuantity();
                this.unitPrice = orderItem.getUnitPrice();
                this.totalPrice = orderItem.getTotalPrice();

                if (orderItem.getProduct() != null) {
                    this.productId = orderItem.getProduct().getId();
                    this.productName = orderItem.getProduct().getName();
                    this.unit = orderItem.getProduct().getUnit().getDisplayName();

                    // Get first image URL safely
                    if (orderItem.getProduct().getImages() != null &&
                            !orderItem.getProduct().getImages().isEmpty()) {
                        this.productImageUrl = orderItem.getProduct().getImages().get(0).getImageUrl();
                    }

                    // Get farmer name safely
                    if (orderItem.getProduct().getFarmer() != null) {
                        this.farmerId = orderItem.getProduct().getFarmer().getId();
                        this.farmerName = orderItem.getProduct().getFarmer().getFirstName() +
                                " " + orderItem.getProduct().getFarmer().getLastName();
                    }
                }
            }
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public String getProductImageUrl() { return productImageUrl; }
        public void setProductImageUrl(String productImageUrl) { this.productImageUrl = productImageUrl; }

        public BigDecimal getQuantity() { return quantity; }
        public void setQuantity(BigDecimal quantity) {
            this.quantity = quantity;
            calculateTotalPrice();
        }

        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
            calculateTotalPrice();
        }

        public BigDecimal getTotalPrice() { return totalPrice; }
        public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }

        public String getFarmerName() { return farmerName; }
        public void setFarmerName(String farmerName) { this.farmerName = farmerName; }

        public Long getFarmerId() { return farmerId; }
        public void setFarmerId(Long farmerId) { this.farmerId = farmerId; }

        private void calculateTotalPrice() {
            if (quantity != null && unitPrice != null) {
                this.totalPrice = quantity.multiply(unitPrice);
            }
        }
    }
}
