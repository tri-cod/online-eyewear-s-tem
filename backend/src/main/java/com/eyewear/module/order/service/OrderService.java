package com.eyewear.module.order.service;

import com.eyewear.common.response.PageResponse;
import com.eyewear.module.order.dto.*;

public interface OrderService {
    CheckoutResultResponse checkout(Long userId, CheckoutRequest request);
    PageResponse<OrderListItemResponse> getMyOrders(Long userId, String status, int page, int size);
    OrderDetailResponse getMyOrderById(Long userId, Long orderId);
    void cancelOrder(Long userId, Long orderId, CancelOrderRequest request);
    ReturnRequestResponse createReturnRequest(Long userId, Long orderId, CreateReturnRequest request);

    // Staff operations
    PageResponse<StaffOrderListItemResponse> getAllOrders(String status, String orderType, String keyword, int page, int size);
    OrderDetailResponse getOrderByIdForStaff(Long orderId);
    void reviewPrescription(Long orderId, ReviewPrescriptionRequest request, Long reviewerId);
    void updateOrderStatus(Long orderId, UpdateOrderStatusRequest request);
    void confirmOrder(Long orderId);
}

