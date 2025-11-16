package com.manvastra.controller;

import com.manvastra.dto.ApiResponse;
import com.manvastra.dto.ProductDto;
import com.manvastra.entity.Product;
import com.manvastra.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductDto>>> getAllProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String filter,
            @RequestParam(value = "sizes", required = false) List<String> sizes,
            @RequestParam(value = "colors", required = false) List<String> colors,
            @RequestParam(value = "fabrics", required = false) List<String> fabrics,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        try {
            // Log incoming parameters with proper null checks
            System.out.println("Controller params - category: " + category +
                    ", minPrice: " + minPrice +
                    ", maxPrice: " + maxPrice +
                    ", search: " + search +
                    ", filter: " + filter);
            System.out.println("Variant filters - sizes: " + (sizes != null ? sizes : "null") +
                    ", colors: " + (colors != null ? colors : "null") +
                    ", fabrics: " + (fabrics != null ? fabrics : "null"));

            List<Product> products;

            if (category != null || minPrice != null || maxPrice != null || search != null) {
                Page<Product> productPage = productService.getProductsWithFilters(
                        category, minPrice, maxPrice, search, page, size, sortBy, sortDir);
                products = productPage.getContent();
                System.out.println("After basic filtering: " + products.size() + " products");
            } else {
                products = productService.getAllActiveProducts();
                System.out.println("Got all active products: " + products.size() + " products");
            }

            // Apply variant filters (sizes, colors, fabrics)
            if ((sizes != null && !sizes.isEmpty()) ||
                    (colors != null && !colors.isEmpty()) ||
                    (fabrics != null && !fabrics.isEmpty())) {
                System.out.println("Applying variant filters...");
                products = productService.filterByVariants(products, sizes, colors, fabrics);
                System.out.println("After variant filtering: " + products.size() + " products");
            }

            // Apply filter for new/bestseller/festive if provided
            if (filter != null && !filter.isEmpty()) {
                System.out.println("Applying special filter: " + filter);
                final int beforeFilterCount = products.size();
                products = products.stream()
                        .filter(p -> {
                            switch (filter) {
                                case "new":
                                    return p.isNewArrival();
                                case "bestseller":
                                    return p.isBestSeller();
                                case "festive":
                                    return p.isFestive();
                                default:
                                    return true;
                            }
                        })
                        .collect(Collectors.toList());
                System.out.println(
                        "After special filter: " + products.size() + " products (was " + beforeFilterCount + ")");
            }

            // Convert to DTOs (always returns a list, even if empty)
            List<ProductDto> productDtos = products.stream()
                    .map(ProductDto::fromEntity)
                    .collect(Collectors.toList());

            System.out.println("Returning " + productDtos.size() + " products");

            // Return success with empty array if no products found
            String message = productDtos.isEmpty()
                    ? "No products found matching your criteria"
                    : "Products fetched successfully";

            return ResponseEntity.ok(ApiResponse.success(message, productDtos));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch products: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> getProductById(@PathVariable Long id) {
        try {
            Optional<Product> product = productService.getProductById(id);
            if (product.isPresent()) {
                ProductDto dto = ProductDto.fromEntity(product.get());
                return ResponseEntity.ok(ApiResponse.success("Product fetched successfully", dto));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Product not found"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch product", e.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Product>>> searchProducts(@RequestParam String q) {
        try {
            List<Product> products = productService.searchProducts(q);
            return ResponseEntity.ok(ApiResponse.success("Products searched successfully", products));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to search products", e.getMessage()));
        }
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<Product>>> getProductsByCategory(@PathVariable String category) {
        try {
            List<Product> products = productService.getProductsByCategory(category);
            return ResponseEntity.ok(ApiResponse.success("Products fetched by category successfully", products));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch products by category", e.getMessage()));
        }
    }

    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<Product>>> getFeaturedProducts() {
        try {
            List<Product> products = productService.getFeaturedProducts();
            return ResponseEntity.ok(ApiResponse.success("Featured products fetched successfully", products));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch featured products", e.getMessage()));
        }
    }

    @GetMapping("/brand/{brand}")
    public ResponseEntity<ApiResponse<List<Product>>> getProductsByBrand(@PathVariable String brand) {
        try {
            List<Product> products = productService.getProductsByBrand(brand);
            return ResponseEntity.ok(ApiResponse.success("Products fetched by brand successfully", products));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch products by brand", e.getMessage()));
        }
    }
}