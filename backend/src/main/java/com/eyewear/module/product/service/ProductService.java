package com.eyewear.module.product.service;

import com.eyewear.common.response.PageResponse;
import com.eyewear.module.lens.dto.LensSummaryResponse;
import com.eyewear.module.product.dto.ProductCreateRequest;
import com.eyewear.module.product.dto.ProductDetailResponse;
import com.eyewear.module.product.dto.ProductResponse;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    PageResponse<ProductResponse> getProducts(String keyword, Long categoryId,
                                              String brand, String gender,
                                              String color, String sizeName,
                                              String frameMaterial, String shape,
                                              BigDecimal minPrice, BigDecimal maxPrice,
                                              String sortBy, String sortDir,
                                              String status, int page, int size);

    ProductDetailResponse getProductById(Long id);

    ProductDetailResponse createProduct(ProductCreateRequest request);

    ProductDetailResponse updateProduct(Long id, ProductCreateRequest request);

    void deleteProduct(Long id);

    List<LensSummaryResponse> getActiveLenses();
}

