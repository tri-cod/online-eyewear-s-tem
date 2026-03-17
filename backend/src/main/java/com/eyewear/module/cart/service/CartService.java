package com.eyewear.module.cart.service;

import com.eyewear.module.cart.dto.AddItemToCartRequest;
import com.eyewear.module.cart.dto.CartResponse;

public interface CartService {

    CartResponse getCart(Long userId);

    Long addItem(Long userId, AddItemToCartRequest request);

    CartResponse updateItemQuantity(Long userId, Long itemId, int quantity);

    void removeItem(Long userId, Long itemId);

    void clearCart(Long userId);
}

