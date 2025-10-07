package com.agrimarket.agrimarket.controller;


import com.agrimarket.agrimarket.entity.Payment;
import com.agrimarket.agrimarket.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create")
    public ResponseEntity<?> createPayment(@RequestBody Map<String, Object> request,
                                           Authentication authentication) {
        try {
            Long orderId = Long.valueOf(request.get("orderId").toString());
            Payment.PaymentMethod paymentMethod = Payment.PaymentMethod.valueOf(
                    request.get("paymentMethod").toString().toUpperCase()
            );

            Payment payment = paymentService.createPayment(orderId, paymentMethod);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Payment created successfully",
                    "payment", payment
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/process/{paymentId}")
    public ResponseEntity<?> processPayment(@PathVariable String paymentId,
                                            @RequestBody Map<String, String> paymentData) {
        try {
            Payment payment = paymentService.processPayment(paymentId, paymentData);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Payment processed successfully",
                    "payment", payment
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<?> getPayment(@PathVariable String paymentId) {
        try {
            return paymentService.getPaymentById(paymentId)
                    .map(payment -> ResponseEntity.ok(payment))
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/refund/{paymentId}")
    public ResponseEntity<?> refundPayment(@PathVariable String paymentId,
                                           @RequestBody Map<String, String> refundRequest) {
        try {
            String reason = refundRequest.get("reason");
            Payment payment = paymentService.refundPayment(paymentId, reason);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Payment refunded successfully",
                    "payment", payment
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
}
