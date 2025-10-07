package com.agrimarket.agrimarket.service;


import com.agrimarket.agrimarket.entity.Order;
import com.agrimarket.agrimarket.entity.Payment;
import com.agrimarket.agrimarket.repository.OrderRepository;
import com.agrimarket.agrimarket.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    public Payment createPayment(Long orderId, Payment.PaymentMethod paymentMethod) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        Payment payment = new Payment(order, paymentMethod, order.getTotalAmount());
        payment = paymentRepository.save(payment);

        // Update order payment info
        order.setPayment(payment);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus(Payment.PaymentStatus.PENDING);
        orderRepository.save(order);

        return payment;
    }

    public Payment processPayment(String paymentId, Map<String, String> paymentData) {
        Payment payment = paymentRepository.findByPaymentId(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        try {
            // Simulate payment processing
            payment.setTransactionId(paymentData.get("transactionId"));
            payment.setGatewayPaymentId(paymentData.get("gatewayPaymentId"));
            payment.setGatewayName(paymentData.get("gatewayName"));
            payment.setPaymentStatus(Payment.PaymentStatus.PROCESSING);

            // Update order status
            Order order = payment.getOrder();
            order.setPaymentStatus(Payment.PaymentStatus.PROCESSING);
            orderRepository.save(order);

            // Simulate successful payment
            payment.setPaymentStatus(Payment.PaymentStatus.COMPLETED);
            payment.setProcessedAt(LocalDateTime.now());

            // Update order status
            order.setPaymentStatus(Payment.PaymentStatus.COMPLETED);
            order.setStatus(Order.OrderStatus.CONFIRMED);
            orderRepository.save(order);

            return paymentRepository.save(payment);

        } catch (Exception e) {
            payment.setPaymentStatus(Payment.PaymentStatus.FAILED);
            payment.setFailureReason(e.getMessage());

            Order order = payment.getOrder();
            order.setPaymentStatus(Payment.PaymentStatus.FAILED);
            orderRepository.save(order);

            return paymentRepository.save(payment);
        }
    }

    public Payment refundPayment(String paymentId, String reason) {
        Payment payment = paymentRepository.findByPaymentId(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!payment.isRefundable()) {
            throw new RuntimeException("Payment is not refundable");
        }

        payment.setPaymentStatus(Payment.PaymentStatus.REFUNDED);
        payment.setRefundAmount(payment.getAmount());
        payment.setPaymentNotes(reason);

        // Update order status
        Order order = payment.getOrder();
        order.setPaymentStatus(Payment.PaymentStatus.REFUNDED);
        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);

        return paymentRepository.save(payment);
    }

    public Optional<Payment> getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    public Optional<Payment> getPaymentById(String paymentId) {
        return paymentRepository.findByPaymentId(paymentId);
    }

    public Payment updatePaymentStatus(String paymentId, Payment.PaymentStatus status) {
        Payment payment = paymentRepository.findByPaymentId(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setPaymentStatus(status);

        // Update order payment status
        Order order = payment.getOrder();
        order.setPaymentStatus(status);

        if (status == Payment.PaymentStatus.COMPLETED) {
            payment.setProcessedAt(LocalDateTime.now());
            order.setStatus(Order.OrderStatus.CONFIRMED);
        }

        orderRepository.save(order);
        return paymentRepository.save(payment);
    }
}
