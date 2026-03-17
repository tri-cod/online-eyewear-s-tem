package com.eyewear.module.order.controller;

import com.eyewear.common.response.ApiResponse;
import com.eyewear.common.response.PageResponse;
import com.eyewear.common.util.SecurityUtil;
import com.eyewear.module.order.dto.ReviewPrescriptionRequest;
import com.eyewear.module.order.dto.StaffOrderListItemResponse;
import com.eyewear.module.order.dto.UpdateOrderStatusRequest;
import com.eyewear.module.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/staff/orders")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('SALES_STAFF','OPERATIONS_STAFF','MANAGER','ADMIN')")
public class StaffOrderController {

    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<StaffOrderListItemResponse>>> getOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orderType,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(ApiResponse.success("Staff orders fetched", orderService.getAllOrders(status, orderType, keyword, page, size)));
    }

    @PutMapping("/{id}/review-prescription")
    @PreAuthorize("hasAnyAuthority('SALES_STAFF','MANAGER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> reviewPrescription(@PathVariable Long id,
                                                                @Valid @RequestBody ReviewPrescriptionRequest request) {
        Long reviewerId = SecurityUtil.getCurrentUserId().orElseThrow();
        orderService.reviewPrescription(id, request, reviewerId);
        return ResponseEntity.ok(ApiResponse.success("Prescription reviewed successfully", null));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Void>> updateStatus(@PathVariable Long id,
                                                          @Valid @RequestBody UpdateOrderStatusRequest request) {
        orderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Order status updated", null));
    }

    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasAnyAuthority('SALES_STAFF','MANAGER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> confirm(@PathVariable Long id) {
        orderService.confirmOrder(id);
        return ResponseEntity.ok(ApiResponse.success("Order confirmed", null));
    }
}

