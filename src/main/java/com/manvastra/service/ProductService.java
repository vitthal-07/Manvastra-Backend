package com.manvastra.service;

import com.manvastra.entity.Product;
import com.manvastra.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllActiveProducts() {
        return productRepository.findByActiveTrue();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByActiveTrueAndCategory(category);
    }

    public List<Product> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllActiveProducts();
        }
        return productRepository.findByActiveTrueAndNameContainingIgnoreCase(query.trim());
    }

    public Page<Product> getProductsWithFilters(String category, BigDecimal minPrice,
            BigDecimal maxPrice, String search,
            int page, int size, String sortBy, String sortDir) {
        try {
            // Handle default values - don't pass 0 as minPrice if not set
            BigDecimal effectiveMinPrice = (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) > 0) ? minPrice
                    : null;
            BigDecimal effectiveMaxPrice = (maxPrice != null && maxPrice.compareTo(BigDecimal.valueOf(50000)) < 0)
                    ? maxPrice
                    : null;

            // Log parameters for debugging
            System.out.println("Service filter params - category: " + category +
                    ", minPrice: " + effectiveMinPrice +
                    ", maxPrice: " + effectiveMaxPrice +
                    ", search: " + search);

            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            return productRepository.findActiveProductsWithFilters(category, effectiveMinPrice, effectiveMaxPrice,
                    search, pageable);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error in filtering: " + e.getMessage());
            // Fallback to simple query if filtering fails
            Pageable pageable = PageRequest.of(page, size);
            return productRepository.findAll(pageable);
        }
    }

    public List<Product> getFeaturedProducts() {
        return productRepository.findByActiveTrueAndFeaturedTrue();
    }

    public List<Product> getProductsByBrand(String brand) {
        return productRepository.findByActiveTrueAndBrand(brand);
    }

    public List<Product> getProductsInStock() {
        return productRepository.findByActiveTrueAndStockGreaterThan(0);
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public boolean isProductInStock(Long productId, int quantity) {
        Optional<Product> product = getProductById(productId);
        return product.isPresent() && product.get().getStock() >= quantity;
    }

    // New method to filter by variant attributes
    public List<Product> filterByVariants(List<Product> products, List<String> sizes,
            List<String> colors, List<String> fabrics) {
        System.out.println("FilterByVariants called with:");
        System.out.println("  - Input products: " + products.size());
        System.out.println("  - Sizes filter: " + (sizes != null ? sizes : "null"));
        System.out.println("  - Colors filter: " + (colors != null ? colors : "null"));
        System.out.println("  - Fabrics filter: " + (fabrics != null ? fabrics : "null"));

        return products.stream()
                .filter(product -> {
                    boolean matches = true;

                    // Filter by sizes
                    if (sizes != null && !sizes.isEmpty()) {
                        List<String> productSizes = product.getSizes();
                        System.out.println("Product: " + product.getName() + " has sizes: " + productSizes);
                        boolean hasSize = productSizes != null &&
                                productSizes.stream().anyMatch(sizes::contains);
                        System.out.println("  Size match: " + hasSize);
                        if (!hasSize) {
                            matches = false;
                        }
                    }

                    // Filter by colors
                    if (matches && colors != null && !colors.isEmpty()) {
                        List<String> productColors = product.getColors();
                        System.out.println("Product: " + product.getName() + " has colors: " + productColors);
                        boolean hasColor = productColors != null &&
                                productColors.stream().anyMatch(colors::contains);
                        System.out.println("  Color match: " + hasColor);
                        if (!hasColor) {
                            matches = false;
                        }
                    }

                    // Filter by fabrics
                    if (matches && fabrics != null && !fabrics.isEmpty()) {
                        List<String> productFabrics = product.getFabrics();
                        System.out.println("Product: " + product.getName() + " has fabrics: " + productFabrics);
                        boolean hasFabric = productFabrics != null &&
                                productFabrics.stream().anyMatch(fabrics::contains);
                        System.out.println("  Fabric match: " + hasFabric);
                        if (!hasFabric) {
                            matches = false;
                        }
                    }

                    return matches;
                })
                .collect(Collectors.toList());
    }
}