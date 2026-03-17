package com.eyewear.module.order.service.impl;

import com.eyewear.common.constant.OrderStatus;
import com.eyewear.common.constant.OrderType;
import com.eyewear.common.constant.PrescriptionStatus;
import com.eyewear.common.constant.ReturnStatus;
import com.eyewear.common.exception.AppException;
import com.eyewear.common.exception.ResourceNotFoundException;
import com.eyewear.common.response.PageResponse;
import com.eyewear.module.cart.entity.Cart;
import com.eyewear.module.cart.entity.CartItem;
import com.eyewear.module.cart.repository.CartRepository;
import com.eyewear.module.order.dto.*;
import com.eyewear.module.order.entity.Order;
import com.eyewear.module.order.entity.OrderItem;
import com.eyewear.module.order.repository.OrderRepository;
import com.eyewear.module.order.service.OrderService;
import com.eyewear.module.promotion.entity.Promotion;
import com.eyewear.module.promotion.repository.PromotionRepository;
import com.eyewear.module.returnrequest.entity.ReturnRequest;
import com.eyewear.module.returnrequest.repository.ReturnRequestRepository;
import com.eyewear.module.user.entity.Address;
import com.eyewear.module.user.repository.AddressRepository;
import com.eyewear.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final PromotionRepository promotionRepository;
    private final ReturnRequestRepository returnRequestRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CheckoutResultResponse checkout(Long userId, CheckoutRequest request) {
        userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException("Cart is empty", HttpStatus.BAD_REQUEST));
        if (cart.getItems().isEmpty()) {
            throw new AppException("Cart is empty", HttpStatus.BAD_REQUEST);
        }

        Address address = addressRepository.findByIdAndUserId(request.getAddressId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", request.getAddressId()));

        BigDecimal subtotal = cart.getTotalAmount();
        Promotion promotion = null;
        BigDecimal discount = BigDecimal.ZERO;
        if (request.getPromotionCode() != null && !request.getPromotionCode().isBlank()) {
            promotion = promotionRepository.findByCodeAndStatus(request.getPromotionCode(), "ACTIVE").orElse(null);
            if (promotion != null
                    && !LocalDateTime.now().isBefore(promotion.getStartDate())
                    && !LocalDateTime.now().isAfter(promotion.getEndDate())
                    && subtotal.compareTo(promotion.getMinOrderValue()) >= 0) {
                discount = switch (promotion.getDiscountType()) {
                    case PERCENT -> subtotal.multiply(promotion.getDiscountValue()).divide(BigDecimal.valueOf(100));
                    case FIXED -> promotion.getDiscountValue();
                };
            }
        }

        BigDecimal shippingFee = BigDecimal.ZERO;
        BigDecimal total = subtotal.subtract(discount).add(shippingFee);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }

        OrderType orderType = resolveOrderType(cart.getItems());
        Order order = Order.builder()
                .orderCode("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .user(cart.getUser())
                .orderType(orderType)
                .status(OrderStatus.PENDING)
                .paymentMethod(request.getPaymentMethod())
                .shipReceiverName(address.getReceiverName())
                .shipReceiverPhone(address.getReceiverPhone())
                .shipProvince(address.getProvince())
                .shipDistrict(address.getDistrict())
                .shipWard(address.getWard())
                .shipDetailAddress(address.getDetailAddress())
                .subtotal(subtotal)
                .discountAmount(discount)
                .shippingFee(shippingFee)
                .totalAmount(total)
                .promotion(promotion)
                .note(request.getNote())
                .build();

        List<OrderItem> items = cart.getItems().stream().map(ci -> OrderItem.builder()
                .order(order)
                .productVariant(ci.getProductVariant())
                .productName(ci.getProductVariant().getProduct().getName())
                .variantColor(ci.getProductVariant().getColor())
                .variantSize(ci.getProductVariant().getSize())
                .lens(ci.getLens())
                .prescription(ci.getPrescription())
                .quantity(ci.getQuantity())
                .unitPrice(ci.getUnitPrice())
                .totalPrice(ci.getTotalPrice())
                .itemType(ci.getOrderType())
                .build()).toList();

        order.setItems(items);
        Order saved = orderRepository.save(order);

        cart.getItems().clear();
        cartRepository.save(cart);

        return CheckoutResultResponse.builder()
                .orderId(saved.getId())
                .orderCode(saved.getOrderCode())
                .status(saved.getStatus().name())
                .totalAmount(saved.getTotalAmount())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderListItemResponse> getMyOrders(Long userId, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders = (status == null || status.isBlank())
                ? orderRepository.findByUserId(userId, pageable)
                : orderRepository.findByUserIdAndStatus(userId, OrderStatus.valueOf(status), pageable);

        return PageResponse.from(orders.map(this::toOrderListItem));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getMyOrderById(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        return toDetail(order);
    }

    @Override
    @Transactional
    public void cancelOrder(Long userId, Long orderId, CancelOrderRequest request) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new AppException("Cannot cancel this order");
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setNote(request != null ? request.getReason() : null);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public ReturnRequestResponse createReturnRequest(Long userId, Long orderId, CreateReturnRequest request) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw new AppException("Return request is only available for completed orders");
        }

        if (returnRequestRepository.findByOrderIdAndOrderUserId(orderId, userId).isPresent()) {
            throw new AppException("Return request already exists");
        }

        ReturnRequest returnRequest = ReturnRequest.builder()
                .order(order)
                .reason(request.getReason())
                .description(request.getDescription())
                .status(ReturnStatus.REQUESTED)
                .build();

        ReturnRequest saved = returnRequestRepository.save(returnRequest);
        order.setStatus(OrderStatus.RETURN_REQUESTED);

        return ReturnRequestResponse.builder()
                .id(saved.getId())
                .orderId(order.getId())
                .orderCode(order.getOrderCode())
                .reason(saved.getReason())
                .description(saved.getDescription())
                .status(saved.getStatus().name())
                .requestedAt(saved.getRequestedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StaffOrderListItemResponse> getAllOrders(String status, String orderType, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        OrderStatus statusFilter = (status == null || status.isBlank()) ? null : OrderStatus.valueOf(status);
        OrderType orderTypeFilter = (orderType == null || orderType.isBlank()) ? null : OrderType.valueOf(orderType);
        String keywordFilter = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        Page<Order> orders = orderRepository.findForStaffFilters(statusFilter, orderTypeFilter, keywordFilter, pageable);

        return PageResponse.from(orders.map(o -> StaffOrderListItemResponse.builder()
                .id(o.getId())
                .orderCode(o.getOrderCode())
                .orderType(o.getOrderType().name())
                .status(o.getStatus().name())
                .paymentStatus(o.getPaymentStatus().name())
                .totalAmount(o.getTotalAmount())
                .itemCount(o.getItems().size())
                .customerId(o.getUser().getId())
                .customerName(o.getUser().getFullName())
                .customerEmail(o.getUser().getEmail())
                .createdAt(o.getCreatedAt())
                .build()));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderByIdForStaff(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        return toDetail(order);
    }

    @Override
    @Transactional
    public void reviewPrescription(Long orderId, ReviewPrescriptionRequest request, Long reviewerId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        order.getItems().stream()
                .filter(item -> item.getPrescription() != null)
                .forEach(item -> {
                    item.getPrescription().setStatus(PrescriptionStatus.valueOf(request.getPrescriptionStatus()));
                    item.getPrescription().setReviewNote(request.getReviewNote());
                    item.getPrescription().setReviewedBy(reviewerId);
                    item.getPrescription().setReviewedAt(LocalDateTime.now());
                });

        if ("APPROVED".equalsIgnoreCase(request.getPrescriptionStatus())) {
            order.setStatus(OrderStatus.CONFIRMED);
        } else {
            order.setStatus(OrderStatus.PRESCRIPTION_NEEDS_UPDATE);
        }
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        order.setStatus(OrderStatus.valueOf(request.getStatus()));
        order.setNote(request.getNote());
    }

    @Override
    @Transactional
    public void confirmOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        order.setStatus(OrderStatus.CONFIRMED);
    }

    private OrderType resolveOrderType(List<CartItem> items) {
        if (items.stream().anyMatch(i -> i.getOrderType() == OrderType.PRESCRIPTION_ORDER)) {
            return OrderType.PRESCRIPTION_ORDER;
        }
        if (items.stream().anyMatch(i -> i.getOrderType() == OrderType.PRE_ORDER)) {
            return OrderType.PRE_ORDER;
        }
        return OrderType.IN_STOCK;
    }

    private OrderListItemResponse toOrderListItem(Order order) {
        return OrderListItemResponse.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .orderType(order.getOrderType().name())
                .status(order.getStatus().name())
                .paymentStatus(order.getPaymentStatus().name())
                .totalAmount(order.getTotalAmount())
                .itemCount(order.getItems().size())
                .createdAt(order.getCreatedAt())
                .build();
    }

    private OrderDetailResponse toDetail(Order order) {
        return OrderDetailResponse.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .orderType(order.getOrderType().name())
                .status(order.getStatus().name())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus().name())
                .address(OrderDetailResponse.AddressSnapshot.builder()
                        .receiverName(order.getShipReceiverName())
                        .receiverPhone(order.getShipReceiverPhone())
                        .province(order.getShipProvince())
                        .district(order.getShipDistrict())
                        .ward(order.getShipWard())
                        .detailAddress(order.getShipDetailAddress())
                        .build())
                .items(order.getItems().stream().map(i -> OrderItemDetailResponse.builder()
                        .id(i.getId())
                        .productVariantId(i.getProductVariant() != null ? i.getProductVariant().getId() : null)
                        .productName(i.getProductName())
                        .variantColor(i.getVariantColor())
                        .variantSize(i.getVariantSize())
                        .thumbnailUrl(null)
                        .lensId(i.getLens() != null ? i.getLens().getId() : null)
                        .lensName(i.getLens() != null ? i.getLens().getName() : null)
                        .prescriptionId(i.getPrescription() != null ? i.getPrescription().getId() : null)
                        .quantity(i.getQuantity())
                        .unitPrice(i.getUnitPrice())
                        .totalPrice(i.getTotalPrice())
                        .itemType(i.getItemType().name())
                        .build()).toList())
                .subtotal(order.getSubtotal())
                .discountAmount(order.getDiscountAmount())
                .shippingFee(order.getShippingFee())
                .totalAmount(order.getTotalAmount())
                .note(order.getNote())
                .promotion(order.getPromotion() == null ? null : OrderDetailResponse.PromotionInfo.builder()
                        .code(order.getPromotion().getCode())
                        .discountType(order.getPromotion().getDiscountType().name())
                        .discountValue(order.getPromotion().getDiscountValue())
                        .build())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}

