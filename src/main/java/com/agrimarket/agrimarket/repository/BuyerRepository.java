package com.agrimarket.agrimarket.repository;

import com.agrimarket.agrimarket.entity.Buyer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BuyerRepository extends JpaRepository<Buyer, Long> {

    Optional<Buyer> findByEmail(String email);

    List<Buyer> findByIsActiveTrue();

    @Query("SELECT COUNT(b) FROM Buyer b WHERE b.isActive = true")
    Long countActiveBuyers();

    @Query("SELECT b FROM Buyer b WHERE b.loyaltyPoints >= :minPoints")
    List<Buyer> findByMinimumLoyaltyPoints(@Param("minPoints") Integer minPoints);

    @Query("SELECT b FROM Buyer b ORDER BY b.loyaltyPoints DESC")
    List<Buyer> findTopLoyaltyCustomers();
}
