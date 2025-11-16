package com.manvastra.controller.admin;

import com.manvastra.dto.ApiResponse;
import com.manvastra.entity.Product;
import com.manvastra.entity.User;
import com.manvastra.service.AuditLogService;
import com.manvastra.service.CloudinaryService;
import com.manvastra.service.ProductService;
import com.manvastra.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final UserService userService;
    private final AuditLogService auditLogService;
    private final CloudinaryService cloudinaryService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<Product>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search) {
        try {
            Page<Product> products = productService.getProductsWithFilters(
                    null, null, null, search, page, size, "id", "asc");
            return ResponseEntity.ok(ApiResponse.success("Products fetched", products));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to fetch products", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Product>> createProduct(
            @RequestBody ProductRequest request,
            HttpServletRequest httpRequest) {
        try {
            User admin = getCurrentAdmin();

            Product product = new Product();
            product.setName(request.getName());
            product.setDescription(request.getDescription());
            product.setPrice(request.getPrice());
            product.setOriginalPrice(request.getOriginalPrice());
            product.setCategory(request.getCategory());
            product.setFabric(request.getFabric());
            product.setStock(request.getStock());
            product.setTags(request.getTags() != null ? request.getTags() : new ArrayList<>());
            product.setSizes(request.getSizes() != null ? request.getSizes() : new ArrayList<>());
            product.setColors(request.getColors() != null ? request.getColors() : new ArrayList<>());
            product.setFabrics(request.getFabrics() != null ? request.getFabrics() : new ArrayList<>());
            product.setFeatured(request.getFeatured() != null ? request.getFeatured() : false);
            product.setNewArrival(request.getNewArrival() != null ? request.getNewArrival() : false);
            product.setBestSeller(request.getBestSeller() != null ? request.getBestSeller() : false);
            product.setFestive(request.getFestive() != null ? request.getFestive() : false);
            product.setBadge(request.getBadge());
            product.setActive(true);
            product.setImages(request.getImages() != null ? request.getImages() : new ArrayList<>());

            Product saved = productService.saveProduct(product);

            auditLogService.log(admin, "CREATE_PRODUCT", "PRODUCT", saved.getId(),
                    "Created product: " + saved.getName(), httpRequest);

            return ResponseEntity.ok(ApiResponse.success("Product created", saved));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create product", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequest request,
            HttpServletRequest httpRequest) {
        try {
            User admin = getCurrentAdmin();
            Product product = productService.getProductById(id)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            product.setName(request.getName());
            product.setDescription(request.getDescription());
            product.setPrice(request.getPrice());
            product.setOriginalPrice(request.getOriginalPrice());
            product.setCategory(request.getCategory());
            product.setFabric(request.getFabric());
            product.setStock(request.getStock());
            product.setTags(request.getTags() != null ? request.getTags() : new ArrayList<>());
            product.setSizes(request.getSizes() != null ? request.getSizes() : new ArrayList<>());
            product.setColors(request.getColors() != null ? request.getColors() : new ArrayList<>());
            product.setFabrics(request.getFabrics() != null ? request.getFabrics() : new ArrayList<>());
            product.setFeatured(request.getFeatured() != null ? request.getFeatured() : false);
            product.setNewArrival(request.getNewArrival() != null ? request.getNewArrival() : false);
            product.setBestSeller(request.getBestSeller() != null ? request.getBestSeller() : false);
            product.setFestive(request.getFestive() != null ? request.getFestive() : false);
            product.setBadge(request.getBadge());
            product.setImages(request.getImages() != null ? request.getImages() : product.getImages());

            Product updated = productService.saveProduct(product);

            auditLogService.log(admin, "UPDATE_PRODUCT", "PRODUCT", id,
                    "Updated product: " + updated.getName(), httpRequest);

            return ResponseEntity.ok(ApiResponse.success("Product updated", updated));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update product", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteProduct(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            User admin = getCurrentAdmin();
            Product product = productService.getProductById(id)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            productService.deleteProduct(id);

            auditLogService.log(admin, "DELETE_PRODUCT", "PRODUCT", id,
                    "Deleted product: " + product.getName(), request);

            return ResponseEntity.ok(ApiResponse.success("Product deleted", "Deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to delete product", e.getMessage()));
        }
    }

    private User getCurrentAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userService.findByEmail(authentication.getName());
    }

    // Inner class for request body
    @lombok.Data
    public static class ProductRequest {
        private String name;
        private String description;
        private BigDecimal price;
        private BigDecimal originalPrice;
        private String category;
        private String fabric;
        private Integer stock;
        private List<String> tags;
        private List<String> sizes;
        private List<String> colors;
        private List<String> fabrics;
        private Boolean featured;
        private Boolean newArrival;
        private Boolean bestSeller;
        private Boolean festive;
        private String badge;
        private List<String> images;
    }
}