package com.agrimarket.agrimarket.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "buyers")
public class Buyer extends User {

    @Column(name = "loyalty_points")
    private Integer loyaltyPoints = 0;

    @Column(name = "preferred_delivery_address", columnDefinition = "TEXT")
    private String preferredDeliveryAddress;

    @Column(name = "last_order_date")
    private LocalDateTime lastOrderDate;

    @OneToMany(mappedBy = "buyer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Order> orders = new ArrayList<>();

    @OneToOne(mappedBy = "buyer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Cart cart;

    // Constructors
    public Buyer() {
        super();
        setRole(Role.BUYER);
    }

    public Buyer(String email, String password, String firstName, String lastName, String phoneNumber) {
        super(email, password, firstName, lastName, phoneNumber, Role.BUYER);
        this.loyaltyPoints = 0;
    }

    // Getters and Setters
    public Integer getLoyaltyPoints() { return loyaltyPoints; }
    public void setLoyaltyPoints(Integer loyaltyPoints) { this.loyaltyPoints = loyaltyPoints; }

    public String getPreferredDeliveryAddress() { return preferredDeliveryAddress; }
    public void setPreferredDeliveryAddress(String preferredDeliveryAddress) { this.preferredDeliveryAddress = preferredDeliveryAddress; }

    public LocalDateTime getLastOrderDate() { return lastOrderDate; }
    public void setLastOrderDate(LocalDateTime lastOrderDate) { this.lastOrderDate = lastOrderDate; }

    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) { this.orders = orders; }

    public Cart getCart() { return cart; }
    public void setCart(Cart cart) { this.cart = cart; }

    // Utility methods
    public void addLoyaltyPoints(Integer points) {
        this.loyaltyPoints += points;
    }

    public boolean redeemLoyaltyPoints(Integer points) {
        if (this.loyaltyPoints >= points) {
            this.loyaltyPoints -= points;
            return true;
        }
        return false;
    }
}
