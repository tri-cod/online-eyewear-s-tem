package com.eyewear.module.order.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Builder
public class ReturnRequestResponse {
    private Long id;
    private Long orderId;
    private String orderCode;
    private String reason;
    private String description;
    private String status;
    private LocalDateTime requestedAt;
}

