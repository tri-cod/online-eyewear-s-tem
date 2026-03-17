package com.eyewear.module.cart.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CartItemCreatedResponse {
    private Long cartItemId;
}

