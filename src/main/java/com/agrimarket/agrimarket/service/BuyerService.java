package com.agrimarket.agrimarket.service;


import com.agrimarket.agrimarket.dto.UserDTO;
import com.agrimarket.agrimarket.entity.*;
import com.agrimarket.agrimarket.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class BuyerService {

    @Autowired
    private BuyerRepository buyerRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private WishlistRepository wishlistRepository;

    // MAIN DASHBOARD METHOD
    public Map<String, Object> getBuyerDashboard(Long buyerId) {
        Map<String, Object> dashboard = new HashMap<>();

        try {
            Buyer buyer = getBuyerById(buyerId);

            // Get order statistics
            List<Order> orders = orderRepository.findByBuyerId(buyerId);

            // Calculate total spent
            BigDecimal totalSpent = orders.stream()
                    .filter(order -> order.getStatus() != Order.OrderStatus.CANCELLED)
                    .map(Order::getFinalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // Get cart information
            Map<String, Object> cartInfo = getBuyerCart(buyerId);

            // Get wishlist count
            int wishlistCount = getWishlist(buyerId).size();

            // Count orders by status
            Map<String, Long> orderStatusCount = new HashMap<>();
            for (Order order : orders) {
                orderStatusCount.merge(order.getStatus().toString(), 1L, Long::sum);
            }

            // Recent orders (last 5)
            List<Order> recentOrders = orders.stream()
                    .sorted((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()))
                    .limit(5)
                    .toList();

            // Recommended products
            List<Product> recommendedProducts = getRecommendedProducts(buyerId);

            // Build dashboard data
            dashboard.put("totalOrders", orders.size());
            dashboard.put("totalSpent", totalSpent);
            dashboard.put("loyaltyPoints", buyer.getLoyaltyPoints());
            dashboard.put("cartItems", cartInfo.get("totalItems"));
            dashboard.put("cartTotal", cartInfo.get("totalAmount"));
            dashboard.put("wishlistCount", wishlistCount);
            dashboard.put("orderStatusCount", orderStatusCount);
            dashboard.put("recentOrders", recentOrders);
            dashboard.put("recommendedProducts", recommendedProducts);
            dashboard.put("memberSince", buyer.getCreatedAt());
            dashboard.put("lastOrderDate", buyer.getLastOrderDate());

            // Calculate average order value
            BigDecimal averageOrder = orders.isEmpty() ? BigDecimal.ZERO :
                    totalSpent.divide(BigDecimal.valueOf(orders.size()), 2, BigDecimal.ROUND_HALF_UP);
            dashboard.put("averageOrderValue", averageOrder);

            // Count pending orders
            long pendingOrders = orders.stream()
                    .filter(order -> order.getStatus() == Order.OrderStatus.PENDING ||
                            order.getStatus() == Order.OrderStatus.CONFIRMED)
                    .count();
            dashboard.put("pendingOrders", pendingOrders);

        } catch (Exception e) {
            // Return default values on error
            dashboard.put("totalOrders", 0);
            dashboard.put("totalSpent", BigDecimal.ZERO);
            dashboard.put("loyaltyPoints", 0);
            dashboard.put("cartItems", 0);
            dashboard.put("cartTotal", BigDecimal.ZERO);
            dashboard.put("wishlistCount", 0);
            dashboard.put("orderStatusCount", Map.of());
            dashboard.put("recentOrders", List.of());
            dashboard.put("recommendedProducts", List.of());
            dashboard.put("averageOrderValue", BigDecimal.ZERO);
            dashboard.put("pendingOrders", 0L);
            dashboard.put("error", e.getMessage());
        }

        return dashboard;
    }

    // FIXED - Complete getBuyerById method
    public Buyer getBuyerById(Long buyerId) {
        return buyerRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer not found"));
    }

    // BUYER PROFILE METHODS
    public UserDTO updateBuyerProfile(Long buyerId, Map<String, Object> updates) {
        Buyer buyer = getBuyerById(buyerId);

        // Update base user fields
        if (updates.containsKey("firstName")) {
            buyer.setFirstName((String) updates.get("firstName"));
        }
        if (updates.containsKey("lastName")) {
            buyer.setLastName((String) updates.get("lastName"));
        }
        if (updates.containsKey("phoneNumber")) {
            buyer.setPhoneNumber((String) updates.get("phoneNumber"));
        }
        if (updates.containsKey("profileImageUrl")) {
            buyer.setProfileImageUrl((String) updates.get("profileImageUrl"));
        }

        // Update buyer-specific fields
        if (updates.containsKey("preferredDeliveryAddress")) {
            buyer.setPreferredDeliveryAddress((String) updates.get("preferredDeliveryAddress"));
        }

        buyer = buyerRepository.save(buyer);
        return new UserDTO(buyer);
    }

    // ORDER METHODS
    public Page<Order> getBuyerOrders(Long buyerId, Pageable pageable) {
        return orderRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId, pageable);
    }

    public Map<String, Object> getOrderStatistics(Long buyerId) {
        Map<String, Object> stats = new HashMap<>();

        try {
            List<Order> orders = orderRepository.findByBuyerId(buyerId);

            // Count by status
            Map<String, Long> statusCounts = new HashMap<>();
            BigDecimal totalSpent = BigDecimal.ZERO;

            for (Order order : orders) {
                statusCounts.merge(order.getStatus().toString(), 1L, Long::sum);
                if (order.getStatus() != Order.OrderStatus.CANCELLED) {
                    totalSpent = totalSpent.add(order.getFinalAmount());
                }
            }

            stats.put("totalOrders", orders.size());
            stats.put("totalSpent", totalSpent);
            stats.put("averageOrderValue", orders.isEmpty() ? BigDecimal.ZERO :
                    totalSpent.divide(BigDecimal.valueOf(orders.size()), 2, BigDecimal.ROUND_HALF_UP));
            stats.put("statusDistribution", statusCounts);

        } catch (Exception e) {
            stats.put("totalOrders", 0);
            stats.put("statusDistribution", Map.of());
            stats.put("totalSpent", BigDecimal.ZERO);
            stats.put("averageOrderValue", BigDecimal.ZERO);
        }

        return stats;
    }

    // RECOMMENDATION METHODS
    public List<Product> getRecommendedProducts(Long buyerId) {
        try {
            // Get featured products as recommendations
            List<Product> featuredProducts = productRepository.findByStatusAndFeaturedOrderByCreatedAtDesc(
                    Product.ProductStatus.AVAILABLE, true);

            if (featuredProducts.isEmpty()) {
                // If no featured products, get recent products
                return productRepository.findTop10ByStatusOrderByCreatedAtDesc(
                        Product.ProductStatus.AVAILABLE);
            }

            return featuredProducts.stream().limit(10).toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    // LOYALTY POINTS METHODS
    public boolean redeemLoyaltyPoints(Long buyerId, Integer points) {
        try {
            Buyer buyer = getBuyerById(buyerId);
            if (buyer.getLoyaltyPoints() >= points) {
                buyer.setLoyaltyPoints(buyer.getLoyaltyPoints() - points);
                buyerRepository.save(buyer);
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // WISHLIST METHODS
    public List<Product> getWishlist(Long buyerId) {
        try {
            return wishlistRepository.findProductsByBuyerId(buyerId);
        } catch (Exception e) {
            return List.of();
        }
    }

    public void addToWishlist(Long buyerId, Long productId) {
        Buyer buyer = getBuyerById(buyerId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Check if already in wishlist
        if (wishlistRepository.existsByBuyerIdAndProductId(buyerId, productId)) {
            throw new RuntimeException("Product already in wishlist");
        }

        Wishlist wishlist = new Wishlist(buyer, product);
        wishlistRepository.save(wishlist);
    }

    public void removeFromWishlist(Long buyerId, Long productId) {
        wishlistRepository.deleteByBuyerIdAndProductId(buyerId, productId);
    }

    // CART METHODS - FIXED AND COMPLETE
    public Map<String, Object> getBuyerCart(Long buyerId) {
        try {
            Buyer buyer = getBuyerById(buyerId);
            Cart cart = cartRepository.findByBuyerId(buyerId)
                    .orElseGet(() -> {
                        Cart newCart = new Cart(buyer);
                        return cartRepository.save(newCart);
                    });

            Map<String, Object> cartData = new HashMap<>();
            cartData.put("id", cart.getId());
            cartData.put("items", cart.getItems());
            cartData.put("totalAmount", cart.getTotalAmount());
            cartData.put("totalItems", cart.getTotalItems());
            cartData.put("isEmpty", cart.isEmpty());

            return cartData;
        } catch (Exception e) {
            // Return empty cart data on error
            Map<String, Object> emptyCart = new HashMap<>();
            emptyCart.put("items", List.of());
            emptyCart.put("totalAmount", BigDecimal.ZERO);
            emptyCart.put("totalItems", 0);
            emptyCart.put("isEmpty", true);
            return emptyCart;
        }
    }

    public void addToCart(Long buyerId, Long productId, Double quantity) {
        try {
            Buyer buyer = getBuyerById(buyerId);
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            // Validate quantity
            if (quantity <= 0) {
                throw new RuntimeException("Quantity must be greater than 0");
            }

            // Check product availability
            if (product.getStatus() != Product.ProductStatus.AVAILABLE) {
                throw new RuntimeException("Product is not available");
            }

            // Check stock availability
            if (product.getQuantity().compareTo(BigDecimal.valueOf(quantity)) < 0) {
                throw new RuntimeException("Insufficient stock available");
            }

            Cart cart = cartRepository.findByBuyerId(buyerId)
                    .orElseGet(() -> {
                        Cart newCart = new Cart(buyer);
                        return cartRepository.save(newCart);
                    });

            CartItem cartItem = new CartItem(cart, product, BigDecimal.valueOf(quantity));
            cart.addItem(cartItem);

            cartRepository.save(cart);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add to cart: " + e.getMessage());
        }
    }

    public void removeFromCart(Long buyerId, Long itemId) {
        try {
            Cart cart = cartRepository.findByBuyerId(buyerId)
                    .orElseThrow(() -> new RuntimeException("Cart not found"));

            cart.removeItemById(itemId);
            cartRepository.save(cart);
        } catch (Exception e) {
            throw new RuntimeException("Failed to remove from cart: " + e.getMessage());
        }
    }

    public void updateCartItemQuantity(Long buyerId, Long itemId, Double newQuantity) {
        try {
            if (newQuantity <= 0) {
                removeFromCart(buyerId, itemId);
                return;
            }

            Cart cart = cartRepository.findByBuyerId(buyerId)
                    .orElseThrow(() -> new RuntimeException("Cart not found"));

            CartItem item = cart.getItems().stream()
                    .filter(i -> i.getId().equals(itemId))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Cart item not found"));

            // Check stock availability
            Product product = item.getProduct();
            if (product.getQuantity().compareTo(BigDecimal.valueOf(newQuantity)) < 0) {
                throw new RuntimeException("Insufficient stock available");
            }

            item.setQuantity(BigDecimal.valueOf(newQuantity));
            cart.calculateTotals();

            cartRepository.save(cart);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update cart item: " + e.getMessage());
        }
    }

    public void clearCart(Long buyerId) {
        try {
            Cart cart = cartRepository.findByBuyerId(buyerId)
                    .orElseThrow(() -> new RuntimeException("Cart not found"));

            cart.clearCart();
            cartRepository.save(cart);
        } catch (Exception e) {
            throw new RuntimeException("Failed to clear cart: " + e.getMessage());
        }
    }

    public int getCartItemCount(Long buyerId) {
        try {
            Cart cart = cartRepository.findByBuyerId(buyerId).orElse(null);
            return cart != null ? cart.getTotalItems() : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    public BigDecimal getCartTotal(Long buyerId) {
        try {
            Cart cart = cartRepository.findByBuyerId(buyerId).orElse(null);
            return cart != null ? cart.getTotalAmount() : BigDecimal.ZERO;
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    // UTILITY METHODS
    public boolean isBuyerActive(Long buyerId) {
        try {
            Buyer buyer = getBuyerById(buyerId);
            return buyer.getIsActive();
        } catch (Exception e) {
            return false;
        }
    }

    public void updateLastActivity(Long buyerId) {
        try {
            Buyer buyer = getBuyerById(buyerId);
            buyer.setUpdatedAt(LocalDateTime.now());
            buyerRepository.save(buyer);
        } catch (Exception e) {
            // Ignore errors in activity tracking
        }
    }
}
