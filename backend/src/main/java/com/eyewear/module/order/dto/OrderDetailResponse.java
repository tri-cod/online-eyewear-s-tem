package com.eyewear.module.order.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder
public class OrderDetailResponse {
    private Long id;
    private String orderCode;
    private String orderType;
    private String status;
    private String paymentMethod;
    private String paymentStatus;
    private AddressSnapshot address;
    private List<OrderItemDetailResponse> items;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
    private String note;
    private PromotionInfo promotion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data @Builder
    public static class AddressSnapshot {
        private String receiverName;
        private String receiverPhone;
        private String province;
        private String district;
        private String ward;
        private String detailAddress;
    }

    @Data @Builder
    public static class PromotionInfo {
        private String code;
        private String discountType;
        private BigDecimal discountValue;
    }
}

