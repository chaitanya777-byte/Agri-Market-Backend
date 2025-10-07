package com.agrimarket.agrimarket.dto;


import com.agrimarket.agrimarket.entity.Cart;
import com.agrimarket.agrimarket.entity.CartItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class CartDTO {
    private Long id;
    private Long buyerId;
    private List<CartItemDTO> items;
    private Integer totalItems;
    private BigDecimal totalAmount;

    // Constructors
    public CartDTO() {}

    public CartDTO(Cart cart) {
        this.id = cart.getId();
        this.buyerId = cart.getBuyer().getId();
        this.items = cart.getItems().stream()
                .map(CartItemDTO::new)
                .collect(Collectors.toList());
        this.totalItems = cart.getItems().size();
        this.totalAmount = cart.getItems().stream()
                .map(item -> item.getProduct().getPrice().multiply(item.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBuyerId() { return buyerId; }
    public void setBuyerId(Long buyerId) { this.buyerId = buyerId; }

    public List<CartItemDTO> getItems() { return items; }
    public void setItems(List<CartItemDTO> items) { this.items = items; }

    public Integer getTotalItems() { return totalItems; }
    public void setTotalItems(Integer totalItems) { this.totalItems = totalItems; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public static class CartItemDTO {
        private Long id;
        private Long productId;
        private String productName;
        private BigDecimal productPrice;
        private String productUnit;
        private String productImageUrl;
        private BigDecimal quantity;
        private BigDecimal totalPrice;

        // Constructors
        public CartItemDTO() {}

        public CartItemDTO(CartItem cartItem) {
            this.id = cartItem.getId();
            this.productId = cartItem.getProduct().getId();
            this.productName = cartItem.getProduct().getName();
            this.productPrice = cartItem.getProduct().getPrice();
            this.productUnit = cartItem.getProduct().getUnit().toString();
            this.productImageUrl = cartItem.getProduct().getImages().isEmpty() ?
                    null : cartItem.getProduct().getImages().get(0).getImageUrl();
            this.quantity = cartItem.getQuantity();
            this.totalPrice = cartItem.getProduct().getPrice().multiply(cartItem.getQuantity());
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public BigDecimal getProductPrice() { return productPrice; }
        public void setProductPrice(BigDecimal productPrice) { this.productPrice = productPrice; }

        public String getProductUnit() { return productUnit; }
        public void setProductUnit(String productUnit) { this.productUnit = productUnit; }

        public String getProductImageUrl() { return productImageUrl; }
        public void setProductImageUrl(String productImageUrl) { this.productImageUrl = productImageUrl; }

        public BigDecimal getQuantity() { return quantity; }
        public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

        public BigDecimal getTotalPrice() { return totalPrice; }
        public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    }
}

