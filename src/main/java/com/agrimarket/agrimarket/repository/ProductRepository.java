package com.agrimarket.agrimarket.repository;


import com.agrimarket.agrimarket.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Basic queries
    Page<Product> findByStatus(Product.ProductStatus status, Pageable pageable);
    Page<Product> findByStatusAndFeatured(Product.ProductStatus status, Boolean featured, Pageable pageable);
    List<Product> findByFarmerId(Long farmerId);
    Page<Product> findByFarmerIdOrderByCreatedAtDesc(Long farmerId, Pageable pageable);

    // Category-based queries
    Page<Product> findByCategoryIdAndStatus(Long categoryId, Product.ProductStatus status, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.status = :status AND p.farmer.id != :farmerId")
    Page<Product> findByCategoryIdAndStatusAndFarmerIdNot(@Param("categoryId") Long categoryId,
                                                          @Param("status") Product.ProductStatus status,
                                                          @Param("farmerId") Long farmerId,
                                                          Pageable pageable);

    // Queries excluding specific farmer
    @Query("SELECT p FROM Product p WHERE p.status = :status AND p.farmer.id != :farmerId")
    Page<Product> findByStatusAndFarmerIdNot(@Param("status") Product.ProductStatus status,
                                             @Param("farmerId") Long farmerId,
                                             Pageable pageable);

    // Search queries (basic)
    @Query("SELECT p FROM Product p WHERE p.status = :status AND " +
            "(LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Product> findByStatusAndNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            @Param("status") Product.ProductStatus status,
            @Param("keyword") String keyword,
            Pageable pageable);

    // Search queries excluding farmer (THE MISSING METHOD)
    @Query("SELECT p FROM Product p WHERE p.status = :status AND p.farmer.id != :farmerId AND " +
            "(LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Product> findByStatusAndNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseAndFarmerIdNot(
            @Param("status") Product.ProductStatus status,
            @Param("keyword") String keyword,
            @Param("farmerId") Long farmerId,
            Pageable pageable);

    // Farmer-specific queries
    @Query("SELECT p FROM Product p WHERE p.farmer.id = :farmerId AND p.status = :status")
    List<Product> findByFarmerIdAndStatus(@Param("farmerId") Long farmerId,
                                          @Param("status") Product.ProductStatus status);

    // Featured products
    List<Product> findTop10ByStatusOrderByCreatedAtDesc(Product.ProductStatus status);
    List<Product> findByStatusAndFeaturedOrderByCreatedAtDesc(Product.ProductStatus status, Boolean featured);

    // Similar products
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.status = 'AVAILABLE' " +
            "AND p.id != :excludeProductId ORDER BY p.createdAt DESC")
    List<Product> findSimilarProducts(@Param("categoryId") Long categoryId,
                                      @Param("excludeProductId") Long excludeProductId);
}
