package com.eyewear.module.product.controller;

import com.eyewear.common.exception.AppException;
import com.eyewear.common.exception.ResourceNotFoundException;
import com.eyewear.common.response.ApiResponse;
import com.eyewear.common.response.PageResponse;
import com.eyewear.module.product.dto.ProductCreateRequest;
import com.eyewear.module.product.dto.ProductDetailResponse;
import com.eyewear.module.product.dto.ProductResponse;
import com.eyewear.module.product.service.ProductService;
import com.eyewear.module.promotion.entity.Promotion;
import com.eyewear.module.promotion.repository.PromotionRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/manager/products")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('MANAGER','ADMIN')")
public class ManagerProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(ApiResponse.success("Products fetched",
                productService.getProducts(keyword, categoryId, brand, gender,
                        null, null, null, null,
                        null, null, null, null,
                        status, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Product detail fetched",
                productService.getProductById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductDetailResponse>> create(
            @Valid @RequestBody ProductCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created", productService.createProduct(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Product updated",
                productService.updateProduct(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Product deleted", null));
    }
}

@RestController
@RequestMapping("/api/manager/promotions")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('MANAGER','ADMIN')")
class ManagerPromotionController {

    private final ManagerPromotionService managerPromotionService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PromotionItemResponse>>> getPromotions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.success("Promotions fetched",
                managerPromotionService.getPromotions(page, size, keyword, status)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Long>>> create(@Valid @RequestBody PromotionSaveRequest request) {
        Long id = managerPromotionService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Promotion created", Map.of("id", id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Long>>> update(@PathVariable Long id,
                                                                  @Valid @RequestBody PromotionSaveRequest request) {
        Long updatedId = managerPromotionService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Promotion updated", Map.of("id", updatedId)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        managerPromotionService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Promotion deleted", null));
    }
}

interface ManagerPromotionService {
    PageResponse<PromotionItemResponse> getPromotions(int page, int size, String keyword, String status);
    Long create(PromotionSaveRequest request);
    Long update(Long id, PromotionSaveRequest request);
    void delete(Long id);
}

@Service
@RequiredArgsConstructor
class ManagerPromotionServiceImpl implements ManagerPromotionService {

    private final PromotionRepository promotionRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PromotionItemResponse> getPromotions(int page, int size, String keyword, String status) {
        String keywordFilter = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        String statusFilter = (status == null || status.isBlank()) ? null : status.trim();

        Page<PromotionItemResponse> result = promotionRepository.findWithFilters(
                        keywordFilter,
                        statusFilter,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .map(this::toItem);

        return PageResponse.from(result);
    }

    @Override
    @Transactional
    public Long create(PromotionSaveRequest request) {
        if (promotionRepository.existsByCode(request.getCode())) {
            throw new AppException("Promotion code already exists", HttpStatus.CONFLICT);
        }

        Promotion saved = promotionRepository.save(Promotion.builder()
                .name(request.getName())
                .code(request.getCode())
                .discountType(request.getDiscountType())
                .discountValue(request.getDiscountValue())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .minOrderValue(request.getMinOrderValue())
                .status(request.getStatus())
                .build());

        return saved.getId();
    }

    @Override
    @Transactional
    public Long update(Long id, PromotionSaveRequest request) {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promotion", "id", id));

        if (!promotion.getCode().equals(request.getCode()) && promotionRepository.existsByCode(request.getCode())) {
            throw new AppException("Promotion code already exists", HttpStatus.CONFLICT);
        }

        promotion.setName(request.getName());
        promotion.setCode(request.getCode());
        promotion.setDiscountType(request.getDiscountType());
        promotion.setDiscountValue(request.getDiscountValue());
        promotion.setStartDate(request.getStartDate());
        promotion.setEndDate(request.getEndDate());
        promotion.setMinOrderValue(request.getMinOrderValue());
        promotion.setStatus(request.getStatus());

        return promotionRepository.save(promotion).getId();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promotion", "id", id));
        promotion.setStatus("INACTIVE");
        promotionRepository.save(promotion);
    }

    private PromotionItemResponse toItem(Promotion promotion) {
        return PromotionItemResponse.builder()
                .id(promotion.getId())
                .name(promotion.getName())
                .code(promotion.getCode())
                .discountType(promotion.getDiscountType().name())
                .discountValue(promotion.getDiscountValue())
                .startDate(promotion.getStartDate())
                .endDate(promotion.getEndDate())
                .minOrderValue(promotion.getMinOrderValue())
                .status(promotion.getStatus())
                .build();
    }
}

@Data
class PromotionSaveRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String code;
    @NotNull
    private com.eyewear.common.constant.DiscountType discountType;
    @NotNull
    private BigDecimal discountValue;
    @NotNull
    private LocalDateTime startDate;
    @NotNull
    private LocalDateTime endDate;
    private BigDecimal minOrderValue = BigDecimal.ZERO;
    private String status = "ACTIVE";
}

@Data
@Builder
class PromotionItemResponse {
    private Long id;
    private String name;
    private String code;
    private String discountType;
    private BigDecimal discountValue;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal minOrderValue;
    private String status;
}

