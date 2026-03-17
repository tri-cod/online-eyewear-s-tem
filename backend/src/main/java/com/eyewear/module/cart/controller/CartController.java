package com.eyewear.module.cart.controller;

import com.eyewear.common.response.ApiResponse;
import com.eyewear.common.util.SecurityUtil;
import com.eyewear.module.cart.dto.AddItemToCartRequest;
import com.eyewear.module.cart.dto.CartItemCreatedResponse;
import com.eyewear.module.cart.dto.CartResponse;
import com.eyewear.module.cart.service.CartService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart() {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.ok(ApiResponse.success("Cart fetched", cartService.getCart(userId)));
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartItemCreatedResponse>> addItem(@Valid @RequestBody AddItemToCartRequest request) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        Long cartItemId = cartService.addItem(userId, request);
        CartItemCreatedResponse response = CartItemCreatedResponse.builder()
                .cartItemId(cartItemId)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Item added to cart", response));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CartResponse>> updateItem(@PathVariable Long itemId,
                                                                @Valid @RequestBody UpdateQuantityRequest request) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.ok(ApiResponse.success("Cart updated",
                cartService.updateItemQuantity(userId, itemId, request.getQuantity())));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<Void>> removeItem(@PathVariable Long itemId) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        cartService.removeItem(userId, itemId);
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart", null));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart() {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        cartService.clearCart(userId);
        return ResponseEntity.ok(ApiResponse.success("Cart cleared", null));
    }
}

@Data
class UpdateQuantityRequest {
    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity;
}

