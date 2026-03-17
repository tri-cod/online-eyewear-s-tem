package com.eyewear.module.cart.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class CartResponse {

    private Long id;
    private List<CartItemResponse> items;
    private int totalItems;
    private BigDecimal totalAmount;

    @Data
    @Builder
    public static class CartItemResponse {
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
        private String orderType;
    }
}

