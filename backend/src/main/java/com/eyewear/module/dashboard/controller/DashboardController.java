package com.eyewear.module.dashboard.controller;

import com.eyewear.common.constant.OrderStatus;
import com.eyewear.common.constant.RoleName;
import com.eyewear.common.constant.VariantStatus;
import com.eyewear.common.response.ApiResponse;
import com.eyewear.module.order.repository.OrderRepository;
import com.eyewear.module.product.repository.ProductVariantRepository;
import com.eyewear.module.user.repository.UserRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/manager/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('MANAGER','ADMIN')")
public class DashboardController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository productVariantRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        LocalDateTime from = fromDate != null ? fromDate.atStartOfDay() : null;
        LocalDateTime to   = toDate   != null ? toDate.atTime(23, 59, 59) : null;

        long totalOrders      = orderRepository.countByCreatedAtBetween(from, to);
        long completedOrders  = orderRepository.countByStatusAndCreatedAtBetween(OrderStatus.COMPLETED, from, to);
        long pendingOrders    = orderRepository.countByStatusAndCreatedAtBetween(OrderStatus.PENDING, from, to);
        long cancelledOrders  = orderRepository.countByStatusAndCreatedAtBetween(OrderStatus.CANCELLED, from, to);
        BigDecimal revenue    = orderRepository.sumRevenueBetween(from, to);
        long totalCustomers   = userRepository.countByRoleName(RoleName.CUSTOMER);
        long lowStockProducts = productVariantRepository.countByStockQuantityLessThanAndStatusNot(5, VariantStatus.INACTIVE);

        DashboardResponse data = DashboardResponse.builder()
                .totalOrders(totalOrders)
                .completedOrders(completedOrders)
                .pendingOrders(pendingOrders)
                .cancelledOrders(cancelledOrders)
                .revenue(revenue != null ? revenue : BigDecimal.ZERO)
                .totalCustomers(totalCustomers)
                .lowStockProducts(lowStockProducts)
                .build();

        return ResponseEntity.ok(ApiResponse.success("Dashboard data fetched", data));
    }
}

@Data
@Builder
class DashboardResponse {
    private long totalOrders;
    private long completedOrders;
    private long pendingOrders;
    private long cancelledOrders;
    private BigDecimal revenue;
    private long totalCustomers;
    private long lowStockProducts;
}

