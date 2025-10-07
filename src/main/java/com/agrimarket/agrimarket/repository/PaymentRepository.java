package com.agrimarket.agrimarket.repository;

import com.agrimarket.agrimarket.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Find by payment ID
    Optional<Payment> findByPaymentId(String paymentId);

    // Find by order
    Optional<Payment> findByOrderId(Long orderId);

    // Find by transaction ID
    Optional<Payment> findByTransactionId(String transactionId);

    // Find by gateway payment ID
    Optional<Payment> findByGatewayPaymentId(String gatewayPaymentId);

    // Find by payment method
    Page<Payment> findByPaymentMethod(Payment.PaymentMethod paymentMethod, Pageable pageable);

    // Find by payment status
    Page<Payment> findByPaymentStatus(Payment.PaymentStatus paymentStatus, Pageable pageable);

    // Find payments by buyer
    @Query("SELECT p FROM Payment p WHERE p.order.buyer.id = :buyerId ORDER BY p.createdAt DESC")
    Page<Payment> findByBuyerId(@Param("buyerId") Long buyerId, Pageable pageable);

    // Find payments by farmer
    @Query("SELECT DISTINCT p FROM Payment p JOIN p.order.items oi WHERE oi.product.farmer.id = :farmerId ORDER BY p.createdAt DESC")
    Page<Payment> findByFarmerId(@Param("farmerId") Long farmerId, Pageable pageable);

    // Find payments by date range
    List<Payment> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Find successful payments
    List<Payment> findByPaymentStatusOrderByCreatedAtDesc(Payment.PaymentStatus paymentStatus);

    // Statistics queries
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentStatus = :status")
    Long countByPaymentStatus(@Param("status") Payment.PaymentStatus status);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.paymentStatus = 'COMPLETED' AND p.createdAt BETWEEN :startDate AND :endDate")
    Double getTotalRevenueInPeriod(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
