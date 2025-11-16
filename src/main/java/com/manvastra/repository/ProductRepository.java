package com.manvastra.repository;

import com.manvastra.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

        // Find all active products
        List<Product> findByActiveTrue();

        // Find active products by category
        List<Product> findByActiveTrueAndCategory(String category);

        // Search products by name (case-insensitive)
        @Query("SELECT p FROM Product p WHERE p.active = true AND " +
                        "UPPER(CAST(p.name AS string)) LIKE UPPER(CONCAT('%', :search, '%'))")
        List<Product> findByActiveTrueAndNameContainingIgnoreCase(@Param("search") String search);

        // Advanced search with filters
        @Query("SELECT p FROM Product p WHERE p.active = true " +
                        "AND (:category IS NULL OR p.category = :category) " +
                        "AND ((:minPrice IS NULL AND :maxPrice IS NULL) OR " +
                        "     (:minPrice IS NULL AND p.price <= :maxPrice) OR " +
                        "     (:maxPrice IS NULL AND p.price >= :minPrice) OR " +
                        "     (p.price >= :minPrice AND p.price <= :maxPrice)) " +
                        "AND (:search IS NULL OR :search = '' OR " +
                        "UPPER(CAST(p.name AS string)) LIKE UPPER(CONCAT('%', :search, '%')) OR " +
                        "UPPER(CAST(p.description AS string)) LIKE UPPER(CONCAT('%', :search, '%')))" +
                        "ORDER BY p.id ASC")
        Page<Product> findActiveProductsWithFilters(@Param("category") String category,
                        @Param("minPrice") BigDecimal minPrice,
                        @Param("maxPrice") BigDecimal maxPrice,
                        @Param("search") String search,
                        Pageable pageable);

        // Find featured products
        List<Product> findByActiveTrueAndFeaturedTrue();

        // Find products by brand
        List<Product> findByActiveTrueAndBrand(String brand);

        // Find products in stock
        List<Product> findByActiveTrueAndStockGreaterThan(Integer minStock);
}