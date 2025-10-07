package com.agrimarket.agrimarket.controller;

import com.agrimarket.agrimarket.Security.CustomUserPrincipal;
import com.agrimarket.agrimarket.dto.UserDTO;
import com.agrimarket.agrimarket.entity.Farmer;
import com.agrimarket.agrimarket.entity.Order;
import com.agrimarket.agrimarket.entity.Product;
import com.agrimarket.agrimarket.service.FarmerService;
import com.agrimarket.agrimarket.service.OrderService;
import com.agrimarket.agrimarket.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/farmers")
@PreAuthorize("hasRole('FARMER')")
public class FarmerController {

    @Autowired
    private FarmerService farmerService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard(Authentication authentication) {
        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
        Map<String, Object> dashboard = farmerService.getFarmerDashboard(userPrincipal.getId());
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/profile")
    public ResponseEntity<UserDTO> getProfile(Authentication authentication) {
        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
        return ResponseEntity.ok(new UserDTO(farmerService.getFarmerById(userPrincipal.getId())));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, Object> updates,
                                           Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            UserDTO user = farmerService.updateFarmerProfile(userPrincipal.getId(), updates);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my-products")
    public ResponseEntity<Page<Product>> getMyProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Product> products = productService.getFarmerProducts(userPrincipal.getId(), pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/my-orders")
    public ResponseEntity<Page<Order>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orders = orderService.getFarmerOrders(userPrincipal.getId(), pageable);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getAnalytics(Authentication authentication) {
        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
        Map<String, Object> analytics = farmerService.getFarmerAnalytics(userPrincipal.getId());
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/revenue")
    public ResponseEntity<Map<String, BigDecimal>> getMonthlyRevenue(
            @RequestParam(defaultValue = "12") int months,
            Authentication authentication) {

        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
        Map<String, BigDecimal> revenue = farmerService.getMonthlyRevenue(userPrincipal.getId(), months);
        return ResponseEntity.ok(revenue);
    }

    @GetMapping("/top-products")
    public ResponseEntity<List<Product>> getTopSellingProducts(
            @RequestParam(defaultValue = "10") int limit,
            Authentication authentication) {

        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
        List<Product> products = farmerService.getTopSellingProducts(userPrincipal.getId(), limit);
        return ResponseEntity.ok(products);
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyFarmer(@RequestBody Map<String, String> verificationData,
                                          Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            boolean verified = farmerService.verifyFarmer(userPrincipal.getId(), verificationData);

            if (verified) {
                return ResponseEntity.ok(Map.of("message", "Verification request submitted successfully"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("message", "Verification failed - missing required documents"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/nearby")
    @PreAuthorize("permitAll()")
    public ResponseEntity<List<Farmer>> getNearbyFarmers(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(defaultValue = "50.0") Double radius) {

        List<Farmer> farmers = farmerService.getNearbyFarmers(latitude, longitude, radius);
        return ResponseEntity.ok(farmers);
    }
    @GetMapping("/orders")
    public ResponseEntity<?> getFarmerOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

            Page<Order> orders = farmerService.getFarmerOrders(userPrincipal.getId(), pageable);

            return ResponseEntity.ok(Map.of(
                    "orders", orders.getContent(),
                    "totalElements", orders.getTotalElements(),
                    "totalPages", orders.getTotalPages(),
                    "currentPage", page,
                    "size", size
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to fetch orders",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/orders/statistics")
    public ResponseEntity<?> getFarmerOrderStatistics(Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            Map<String, Object> stats = farmerService.getFarmerOrderStatistics(userPrincipal.getId());

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to fetch order statistics",
                    "message", e.getMessage()
            ));
        }
    }

    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long orderId,
                                               @RequestParam Order.OrderStatus status,
                                               Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            Order order = farmerService.updateOrderStatus(orderId, status, userPrincipal.getId());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Order status updated successfully",
                    "order", order
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

}
