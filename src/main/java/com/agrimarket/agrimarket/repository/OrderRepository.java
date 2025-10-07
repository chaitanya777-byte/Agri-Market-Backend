package com.agrimarket.agrimarket.repository;

import com.agrimarket.agrimarket.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Find orders by buyer (FIXED - added Pageable parameter)
    Page<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId, Pageable pageable);

    // Find orders by date range (List is fine without Pageable)
    List<Order> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Find orders that contain products from a specific farmer (FIXED - added Pageable parameter)
    @Query("SELECT DISTINCT o FROM Order o JOIN o.items oi WHERE oi.product.farmer.id = :farmerId ORDER BY o.createdAt DESC")
    Page<Order> findOrdersByFarmerId(@Param("farmerId") Long farmerId, Pageable pageable);

    // List version without pagination for analytics
    @Query("SELECT DISTINCT o FROM Order o JOIN o.items oi WHERE oi.product.farmer.id = :farmerId ORDER BY o.createdAt DESC")
    List<Order> findOrdersByFarmerId(@Param("farmerId") Long farmerId);

    // Count orders by buyer and status
    @Query("SELECT COUNT(o) FROM Order o WHERE o.buyer.id = :buyerId AND (:status IS NULL OR o.status = :status)")
    Long countByBuyerIdAndStatus(@Param("buyerId") Long buyerId, @Param("status") Order.OrderStatus status);

    // Find orders in date range
    @Query("SELECT o FROM Order o WHERE o.createdAt >= :startDate AND o.createdAt <= :endDate ORDER BY o.createdAt DESC")
    List<Order> findOrdersInDateRange(@Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);

    // Additional useful methods
    List<Order> findByBuyerId(Long buyerId);

    @Query("SELECT o FROM Order o WHERE o.status = :status ORDER BY o.createdAt DESC")
    Page<Order> findByStatusOrderByCreatedAtDesc(@Param("status") Order.OrderStatus status, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE o.buyer.id = :buyerId AND o.status = :status ORDER BY o.createdAt DESC")
    Page<Order> findByBuyerIdAndStatusOrderByCreatedAtDesc(@Param("buyerId") Long buyerId,
                                                           @Param("status") Order.OrderStatus status,
                                                           Pageable pageable);
}
