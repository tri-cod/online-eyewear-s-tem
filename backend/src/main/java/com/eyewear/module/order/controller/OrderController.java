package com.eyewear.module.order.controller;

import com.eyewear.common.response.ApiResponse;
import com.eyewear.common.response.PageResponse;
import com.eyewear.common.util.SecurityUtil;
import com.eyewear.module.order.dto.*;
import com.eyewear.module.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<CheckoutResultResponse>> checkout(@Valid @RequestBody CheckoutRequest request) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order created successfully", orderService.checkout(userId, request)));
    }

    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<PageResponse<OrderListItemResponse>>> myOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.ok(ApiResponse.success("Orders fetched", orderService.getMyOrders(userId, status, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> detail(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.ok(ApiResponse.success("Order detail fetched", orderService.getMyOrderById(userId, id)));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable Long id,
                                                    @RequestBody(required = false) CancelOrderRequest request) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        orderService.cancelOrder(userId, id, request == null ? new CancelOrderRequest() : request);
        return ResponseEntity.ok(ApiResponse.success("Order cancelled", null));
    }

    @PostMapping("/{id}/return-request")
    public ResponseEntity<ApiResponse<ReturnRequestResponse>> createReturnRequest(
            @PathVariable Long id,
            @Valid @RequestBody CreateReturnRequest request) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Return request created", orderService.createReturnRequest(userId, id, request)));
    }
}

