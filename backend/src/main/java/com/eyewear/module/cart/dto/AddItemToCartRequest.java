package com.eyewear.module.cart.dto;

import com.eyewear.common.constant.OrderType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddItemToCartRequest {

    @NotNull(message = "Product variant is required")
    private Long productVariantId;

    private Long lensId;

    private Long prescriptionId;

    @NotNull
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    @NotNull(message = "Order type is required")
    private OrderType orderType;
}

