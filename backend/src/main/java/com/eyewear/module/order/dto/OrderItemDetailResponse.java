package com.eyewear.module.order.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data @Builder
public class OrderItemDetailResponse {
    private Long id;
    private Long productVariantId;
    private String productName;
    private String variantColor;
    private String variantSize;
    private String thumbnailUrl;
    private Long lensId;
    private String lensName;
    private Long prescriptionId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String itemType;
}

