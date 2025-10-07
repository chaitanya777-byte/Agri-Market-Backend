package com.agrimarket.agrimarket.repository;

import com.agrimarket.agrimarket.entity.Farmer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface FarmerRepository extends JpaRepository<Farmer, Long> {
    List<Farmer> findByOrganicCertified(Boolean organicCertified);
    List<Farmer> findByIsActive(Boolean isActive);

    @Query(value = "SELECT f.*, " +
            "(6371 * acos(cos(radians(:latitude)) * cos(radians(f.farm_latitude)) " +
            "* cos(radians(f.farm_longitude) - radians(:longitude)) " +
            "+ sin(radians(:latitude)) * sin(radians(f.farm_latitude)))) AS distance " +
            "FROM farmers f " +
            "INNER JOIN users u ON f.id = u.id " +
            "WHERE u.is_active = true " +
            "AND f.farm_latitude IS NOT NULL " +
            "AND f.farm_longitude IS NOT NULL " +
            "HAVING distance <= :radiusKm " +
            "ORDER BY distance",
            nativeQuery = true)
    List<Farmer> findNearbyFarmers(@Param("latitude") BigDecimal latitude,
                                   @Param("longitude") BigDecimal longitude,
                                   @Param("radiusKm") Double radiusKm);
}
