package com.manvastra.dto;

import com.manvastra.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer discount; // Add discount field
    private List<String> images;
    private String category;
    private String subcategory;
    private String brand;
    private String fabric;
    private String care;
    private List<String> tags;
    private List<String> sizes;
    private List<String> colors;
    private List<String> fabrics;
    private Integer stock;
    private boolean active;
    private boolean featured;
    private boolean inStock;
    private boolean newArrival;
    private boolean bestSeller;
    private boolean festive;
    private String badge;
    private String imageUrl; // For backward compatibility

    // Add variants structure for frontend compatibility
    private Variants variants;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Variants {
        private List<String> sizes;
        private List<String> colors;
        private List<String> fabrics;
    }

    public static ProductDto fromEntity(Product product) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setOriginalPrice(product.getOriginalPrice());

        // Calculate discount
        if (product.getOriginalPrice() != null && product.getPrice() != null
                && product.getOriginalPrice().compareTo(product.getPrice()) > 0) {
            BigDecimal discountAmount = product.getOriginalPrice().subtract(product.getPrice());
            BigDecimal discountPercent = discountAmount
                    .divide(product.getOriginalPrice(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100));
            dto.setDiscount(discountPercent.intValue());
        } else {
            dto.setDiscount(0);
        }

        dto.setImages(product.getImages());
        dto.setImageUrl(product.getImages() != null && !product.getImages().isEmpty()
                ? product.getImages().get(0)
                : null);
        dto.setCategory(product.getCategory());
        dto.setSubcategory(product.getSubcategory());
        dto.setBrand(product.getBrand());
        dto.setFabric(product.getFabric());
        dto.setCare(product.getCare());
        dto.setTags(product.getTags());
        dto.setSizes(product.getSizes());
        dto.setColors(product.getColors());
        dto.setFabrics(product.getFabrics());
        dto.setStock(product.getStock());
        dto.setActive(product.getActive() != null ? product.getActive() : false);
        dto.setFeatured(product.getFeatured() != null ? product.getFeatured() : false);
        dto.setInStock(product.getStock() != null && product.getStock() > 0);
        dto.setNewArrival(product.isNewArrival());
        dto.setBestSeller(product.isBestSeller());
        dto.setFestive(product.isFestive());
        dto.setBadge(product.getBadge());

        // Create variants structure
        Variants variants = new Variants();
        variants.setSizes(product.getSizes());
        variants.setColors(product.getColors());
        variants.setFabrics(product.getFabrics());
        dto.setVariants(variants);

        return dto;
    }
}
