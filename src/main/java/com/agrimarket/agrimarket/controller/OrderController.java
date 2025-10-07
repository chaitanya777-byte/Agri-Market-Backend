package com.agrimarket.agrimarket.controller;


import com.agrimarket.agrimarket.Security.CustomUserPrincipal;
import com.agrimarket.agrimarket.dto.OrderDTO;
import com.agrimarket.agrimarket.entity.Order;
import com.agrimarket.agrimarket.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public ResponseEntity<?> getUserOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

            Page<OrderDTO> orders = orderService.getBuyerOrders(userPrincipal.getId(), pageable);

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

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id, Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            OrderDTO order = orderService.getOrderById(id, userPrincipal.getId());
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Order not found",
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@Valid @RequestBody OrderDTO orderDTO,
                                         Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            OrderDTO order = orderService.createOrder(userPrincipal.getId(), orderDTO);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Order created successfully",
                    "order", order
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/from-cart")
    public ResponseEntity<?> createOrderFromCart(@Valid @RequestBody OrderDTO orderDTO,
                                                 Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            OrderDTO order = orderService.createOrderFromCart(userPrincipal.getId(), orderDTO);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Order created from cart successfully",
                    "order", order
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id,
                                               @RequestParam Order.OrderStatus status,
                                               Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            OrderDTO order = orderService.updateOrderStatus(id, status, userPrincipal.getId());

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

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id, Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            OrderDTO order = orderService.cancelOrder(id, userPrincipal.getId());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Order cancelled successfully",
                    "order", order
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }



    @PostMapping("/{id}/review")
    public ResponseEntity<?> addOrderReview(@PathVariable Long id,
                                            @RequestBody Map<String, Object> reviewData,
                                            Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();

            Integer rating = (Integer) reviewData.get("rating");
            String comment = (String) reviewData.get("comment");

            orderService.addOrderReview(id, userPrincipal.getId(), rating, comment);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Review added successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }


}
