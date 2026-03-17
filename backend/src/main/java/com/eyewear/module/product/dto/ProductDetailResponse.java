package com.eyewear.module.product.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ProductDetailResponse {

    private Long id;
    private String name;
    private String sku;
    private String description;
    private String brand;
    private String gender;
    private String frameMaterial;
    private String shape;
    private String status;
    private CategoryInfo category;
    private List<ImageDto> images;
    private List<VariantDto> variants;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data @Builder
    public static class CategoryInfo {
        private Long id;
        private String name;
    }

    @Data @Builder
    public static class ImageDto {
        private Long id;
        private String imageUrl;
        private boolean isThumbnail;
        private int sortOrder;
    }

    @Data @Builder
    public static class VariantDto {
        private Long id;
        private String color;
        private String size;
        private int stockQuantity;
        private BigDecimal basePrice;
        private BigDecimal salePrice;
        private String status;
    }
}
