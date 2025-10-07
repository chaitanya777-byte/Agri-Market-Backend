package com.agrimarket.agrimarket.repository;

import com.agrimarket.agrimarket.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByBuyerId(Long buyerId);

    @Modifying
    @Transactional
    void deleteByBuyerId(Long buyerId);

    boolean existsByBuyerId(Long buyerId);

    @Query("SELECT COUNT(ci) FROM Cart c JOIN c.items ci WHERE c.buyer.id = :buyerId")
    Long countCartItemsByBuyerId(@Param("buyerId") Long buyerId);

    @Query("SELECT c FROM Cart c LEFT JOIN FETCH c.items WHERE c.buyer.id = :buyerId")
    Optional<Cart> findByBuyerIdWithItems(@Param("buyerId") Long buyerId);
}
