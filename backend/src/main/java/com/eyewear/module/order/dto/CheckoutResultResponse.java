package com.eyewear.module.order.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CheckoutResultResponse {

    private Long orderId;
    private String orderCode;
    private String status;
    private BigDecimal totalAmount;
}

