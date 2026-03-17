package com.eyewear.module.product.controller;

import com.eyewear.common.response.ApiResponse;
import com.eyewear.common.response.PageResponse;
import com.eyewear.module.lens.dto.LensSummaryResponse;
import com.eyewear.module.product.dto.ProductDetailResponse;
import com.eyewear.module.product.dto.ProductResponse;
import com.eyewear.module.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String sizeName,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String frameMaterial,
            @RequestParam(required = false) String shape,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(ApiResponse.success("Products fetched",
                productService.getProducts(keyword, categoryId, brand, gender,
                        color, sizeName, frameMaterial, shape,
                        minPrice, maxPrice, sortBy, sortDir,
                        status, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Product detail fetched",
                productService.getProductById(id)));
    }

    @GetMapping("/lenses")
    public ResponseEntity<ApiResponse<List<LensSummaryResponse>>> getLenses() {
        return ResponseEntity.ok(ApiResponse.success("Lenses fetched",
                productService.getActiveLenses()));
    }
}

