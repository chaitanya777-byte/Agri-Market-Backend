package com.agrimarket.agrimarket.repository;

import com.agrimarket.agrimarket.entity.Product;
import com.agrimarket.agrimarket.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    List<Wishlist> findByBuyerId(Long buyerId);

    @Query("SELECT w.product FROM Wishlist w WHERE w.buyer.id = :buyerId")
    List<Product> findProductsByBuyerId(@Param("buyerId") Long buyerId);

    boolean existsByBuyerIdAndProductId(Long buyerId, Long productId);

    void deleteByBuyerIdAndProductId(Long buyerId, Long productId);

    void deleteByBuyerId(Long buyerId);
}
