package com.agrimarket.agrimarket.controller;


import com.agrimarket.agrimarket.Security.CustomUserPrincipal;
import com.agrimarket.agrimarket.dto.UserDTO;
import com.agrimarket.agrimarket.entity.Order;
import com.agrimarket.agrimarket.entity.Product;
import com.agrimarket.agrimarket.service.BuyerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/buyers")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
@PreAuthorize("hasRole('BUYER')")
public class BuyerController {

    @Autowired
    private BuyerService buyerService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard(Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            Map<String, Object> dashboard = buyerService.getBuyerDashboard(userPrincipal.getId());
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to load dashboard",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            UserDTO user = new UserDTO(buyerService.getBuyerById(userPrincipal.getId()));
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to load profile",
                    "message", e.getMessage()
            ));
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, Object> updates,
                                           Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            UserDTO user = buyerService.updateBuyerProfile(userPrincipal.getId(), updates);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Profile updated successfully",
                    "user", user
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/recommendations")
    public ResponseEntity<?> getRecommendations(Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            List<Product> recommendations = buyerService.getRecommendedProducts(userPrincipal.getId());
            return ResponseEntity.ok(recommendations);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to load recommendations",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/order-history")
    public ResponseEntity<?> getOrderHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            Pageable pageable = PageRequest.of(page, size);
            Page<Order> ordersPage = buyerService.getBuyerOrders(userPrincipal.getId(), pageable);

            return ResponseEntity.ok(Map.of(
                    "orders", ordersPage.getContent(),
                    "totalElements", ordersPage.getTotalElements(),
                    "totalPages", ordersPage.getTotalPages(),
                    "currentPage", page,
                    "size", size
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to load order history",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/statistics")
    public ResponseEntity<?> getOrderStatistics(Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            Map<String, Object> stats = buyerService.getOrderStatistics(userPrincipal.getId());
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to load statistics",
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/loyalty/redeem")
    public ResponseEntity<?> redeemLoyaltyPoints(@RequestBody Map<String, Integer> request,
                                                 Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            Integer points = request.get("points");

            if (points == null || points <= 0) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Invalid points amount"
                ));
            }

            boolean success = buyerService.redeemLoyaltyPoints(userPrincipal.getId(), points);

            if (success) {
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Loyalty points redeemed successfully"
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Insufficient loyalty points"
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/wishlist")
    public ResponseEntity<?> getWishlist(Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            List<Product> wishlist = buyerService.getWishlist(userPrincipal.getId());
            return ResponseEntity.ok(wishlist);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to load wishlist",
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/wishlist/{productId}")
    public ResponseEntity<?> addToWishlist(@PathVariable Long productId,
                                           Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            buyerService.addToWishlist(userPrincipal.getId(), productId);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Product added to wishlist"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @DeleteMapping("/wishlist/{productId}")
    public ResponseEntity<?> removeFromWishlist(@PathVariable Long productId,
                                                Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            buyerService.removeFromWishlist(userPrincipal.getId(), productId);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Product removed from wishlist"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/cart")
    public ResponseEntity<?> getCart(Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            Map<String, Object> cart = buyerService.getBuyerCart(userPrincipal.getId());
            return ResponseEntity.ok(cart);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to load cart",
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/cart/{productId}")
    public ResponseEntity<?> addToCart(@PathVariable Long productId,
                                       @RequestBody Map<String, Object> request,
                                       Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            Double quantity = Double.valueOf(request.get("quantity").toString());

            buyerService.addToCart(userPrincipal.getId(), productId, quantity);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Product added to cart"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @DeleteMapping("/cart/{itemId}")
    public ResponseEntity<?> removeFromCart(@PathVariable Long itemId,
                                            Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            buyerService.removeFromCart(userPrincipal.getId(), itemId);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Item removed from cart"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
}
