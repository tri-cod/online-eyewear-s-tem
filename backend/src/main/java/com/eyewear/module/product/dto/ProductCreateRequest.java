package com.eyewear.module.product.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductCreateRequest {

    @NotBlank(message = "Product name is required")
    private String name;

    @NotBlank(message = "SKU is required")
    private String sku;

    private String description;
    private String brand;
    private String gender;
    private String frameMaterial;
    private String shape;

    private String status = "ACTIVE";

    private Long categoryId;

    @Valid
    private List<VariantRequest> variants;

    private List<ImageRequest> images;

    @Data
    public static class VariantRequest {
        private String color;
        private String size;
        @Min(0) private int stockQuantity;
        @NotNull private BigDecimal basePrice;
        private BigDecimal salePrice;
        private String status = "ACTIVE";
    }

    @Data
    public static class ImageRequest {
        @NotBlank private String imageUrl;
        private boolean isThumbnail;
        private int sortOrder;
    }
}
