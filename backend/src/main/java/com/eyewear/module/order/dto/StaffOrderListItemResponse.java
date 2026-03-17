package com.eyewear.module.order.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder
public class StaffOrderListItemResponse {
    private Long id;
    private String orderCode;
    private String orderType;
    private String status;
    private String paymentStatus;
    private BigDecimal totalAmount;
    private int itemCount;
    private Long customerId;
    private String customerName;
    private String customerEmail;
    private LocalDateTime createdAt;
}

