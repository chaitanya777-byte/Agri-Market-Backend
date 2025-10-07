package com.agrimarket.agrimarket.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carts")
@EntityListeners(AuditingEntityListener.class)
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    @JsonIgnore
    private Buyer buyer;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "total_items")
    private Integer totalItems = 0;

    @CreatedDate
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public Cart() {}

    public Cart(Buyer buyer) {
        this.buyer = buyer;
        this.items = new ArrayList<>();
        this.totalAmount = BigDecimal.ZERO;
        this.totalItems = 0;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Buyer getBuyer() { return buyer; }
    public void setBuyer(Buyer buyer) { this.buyer = buyer; }

    public List<CartItem> getItems() {
        if (items == null) {
            items = new ArrayList<>();
        }
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        calculateTotals();
    }

    public BigDecimal getTotalAmount() {
        return totalAmount != null ? totalAmount : BigDecimal.ZERO;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
    }

    public Integer getTotalItems() {
        return totalItems != null ? totalItems : 0;
    }

    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems != null ? totalItems : 0;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Utility methods - THESE ARE THE MISSING METHODS
    public void calculateTotals() {
        if (items != null && !items.isEmpty()) {
            this.totalAmount = items.stream()
                    .map(CartItem::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            this.totalItems = items.size();
        } else {
            this.totalAmount = BigDecimal.ZERO;
            this.totalItems = 0;
        }
    }

    public void addItem(CartItem item) {
        if (items == null) {
            items = new ArrayList<>();
        }

        // Check if product already exists in cart
        CartItem existingItem = items.stream()
                .filter(ci -> ci.getProduct().getId().equals(item.getProduct().getId()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            // Update quantity of existing item
            existingItem.setQuantity(existingItem.getQuantity().add(item.getQuantity()));
        } else {
            // Add new item
            items.add(item);
            item.setCart(this);
        }

        calculateTotals();
    }

    public void removeItem(CartItem item) {
        if (items != null && items.contains(item)) {
            items.remove(item);
            item.setCart(null);
            calculateTotals();
        }
    }

    public void removeItemById(Long itemId) {
        if (items != null) {
            CartItem itemToRemove = items.stream()
                    .filter(item -> item.getId().equals(itemId))
                    .findFirst()
                    .orElse(null);

            if (itemToRemove != null) {
                removeItem(itemToRemove);
            }
        }
    }

    public void clearCart() {
        if (items != null) {
            items.clear();
        }
        calculateTotals();
    }

    public boolean isEmpty() {
        return items == null || items.isEmpty();
    }

    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public CartItem findItemByProductId(Long productId) {
        if (items != null) {
            return items.stream()
                    .filter(item -> item.getProduct().getId().equals(productId))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    public boolean hasProduct(Long productId) {
        return findItemByProductId(productId) != null;
    }
}
