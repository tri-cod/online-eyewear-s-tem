package com.eyewear.module.product.service.impl;

import com.eyewear.common.constant.ProductStatus;
import com.eyewear.common.constant.VariantStatus;
import com.eyewear.common.exception.AppException;
import com.eyewear.common.exception.ResourceNotFoundException;
import com.eyewear.common.response.PageResponse;
import com.eyewear.module.category.entity.Category;
import com.eyewear.module.category.repository.CategoryRepository;
import com.eyewear.module.lens.dto.LensSummaryResponse;
import com.eyewear.module.lens.repository.LensRepository;
import com.eyewear.module.product.dto.ProductCreateRequest;
import com.eyewear.module.product.dto.ProductDetailResponse;
import com.eyewear.module.product.dto.ProductResponse;
import com.eyewear.module.product.entity.Product;
import com.eyewear.module.product.entity.ProductImage;
import com.eyewear.module.product.entity.ProductVariant;
import com.eyewear.module.product.repository.ProductRepository;
import com.eyewear.module.product.service.ProductService;
import com.eyewear.module.product.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final LensRepository lensRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getProducts(String keyword, Long categoryId,
                                                     String brand, String gender,
                                                     String color, String sizeName,
                                                     String frameMaterial, String shape,
                                                     BigDecimal minPrice, BigDecimal maxPrice,
                                                     String sortBy, String sortDir,
                                                     String status, int page, int size) {
        String statusFilter = (status == null || status.isBlank()) ? "ACTIVE" : status.toUpperCase();
        var spec = ProductSpecification.withFilters(keyword, categoryId, brand, gender,
                color, sizeName, frameMaterial, shape, minPrice, maxPrice, statusFilter);
        var pageable = PageRequest.of(page, size, resolveSort(sortBy, sortDir));
        return PageResponse.from(productRepository.findAll(spec, pageable).map(this::toProductResponse));
    }

    private Sort resolveSort(String sortBy, String sortDir) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String property = switch (sortBy == null ? "createdAt" : sortBy) {
            case "name" -> "name";
            case "price" -> "minPrice";
            default -> "createdAt";
        };
        return Sort.by(direction, property);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDetailResponse getProductById(Long id) {
        Product product = productRepository.findByIdAndStatus(id, ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return toDetailResponse(product);
    }

    @Override
    @Transactional
    public ProductDetailResponse createProduct(ProductCreateRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new AppException("SKU already exists", HttpStatus.CONFLICT);
        }
        Category category = resolveCategory(request.getCategoryId());
        Product product = Product.builder()
                .name(request.getName())
                .sku(request.getSku())
                .description(request.getDescription())
                .brand(request.getBrand())
                .gender(request.getGender())
                .frameMaterial(request.getFrameMaterial())
                .shape(request.getShape())
                .status(ProductStatus.valueOf(request.getStatus() != null ? request.getStatus() : "ACTIVE"))
                .category(category)
                .build();

        if (request.getVariants() != null) {
            request.getVariants().forEach(v -> product.getVariants().add(ProductVariant.builder()
                    .product(product).color(v.getColor()).size(v.getSize())
                    .stockQuantity(v.getStockQuantity()).basePrice(v.getBasePrice()).salePrice(v.getSalePrice())
                    .status(VariantStatus.valueOf(v.getStatus() != null ? v.getStatus() : "ACTIVE"))
                    .build()));
        }
        if (request.getImages() != null) {
            request.getImages().forEach(img -> product.getImages().add(ProductImage.builder()
                    .product(product).imageUrl(img.getImageUrl())
                    .isThumbnail(img.isThumbnail()).sortOrder(img.getSortOrder())
                    .build()));
        }
        return toDetailResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductDetailResponse updateProduct(Long id, ProductCreateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        if (!product.getSku().equals(request.getSku()) && productRepository.existsBySku(request.getSku())) {
            throw new AppException("SKU already exists", HttpStatus.CONFLICT);
        }
        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setDescription(request.getDescription());
        product.setBrand(request.getBrand());
        product.setGender(request.getGender());
        product.setFrameMaterial(request.getFrameMaterial());
        product.setShape(request.getShape());
        product.setCategory(resolveCategory(request.getCategoryId()));
        if (request.getStatus() != null) {
            product.setStatus(ProductStatus.valueOf(request.getStatus()));
        }
        return toDetailResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        product.setStatus(ProductStatus.INACTIVE);
        productRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LensSummaryResponse> getActiveLenses() {
        return lensRepository.findByActiveTrue().stream()
                .map(l -> LensSummaryResponse.builder()
                        .id(l.getId()).name(l.getName()).lensType(l.getLensType())
                        .indexValue(l.getIndexValue()).coating(l.getCoating()).basePrice(l.getBasePrice())
                        .build())
                .toList();
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) return null;
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
    }

    private ProductResponse toProductResponse(Product p) {
        String thumbnail = p.getImages().stream()
                .filter(ProductImage::isThumbnail).findFirst()
                .map(ProductImage::getImageUrl)
                .orElse(p.getImages().isEmpty() ? null : p.getImages().get(0).getImageUrl());
        return ProductResponse.builder()
                .id(p.getId()).name(p.getName()).sku(p.getSku()).brand(p.getBrand()).gender(p.getGender())
                .thumbnailUrl(thumbnail).minPrice(p.getMinPrice()).maxPrice(p.getMaxPrice())
                .status(p.getStatus().name())
                .categoryId(p.getCategory() != null ? p.getCategory().getId() : null)
                .categoryName(p.getCategory() != null ? p.getCategory().getName() : null)
                .build();
    }

    private ProductDetailResponse toDetailResponse(Product p) {
        return ProductDetailResponse.builder()
                .id(p.getId()).name(p.getName()).sku(p.getSku()).description(p.getDescription())
                .brand(p.getBrand()).gender(p.getGender()).frameMaterial(p.getFrameMaterial())
                .shape(p.getShape()).status(p.getStatus().name())
                .category(p.getCategory() == null ? null : ProductDetailResponse.CategoryInfo.builder()
                        .id(p.getCategory().getId()).name(p.getCategory().getName()).build())
                .images(p.getImages().stream()
                        .map(img -> ProductDetailResponse.ImageDto.builder()
                                .id(img.getId()).imageUrl(img.getImageUrl())
                                .isThumbnail(img.isThumbnail()).sortOrder(img.getSortOrder()).build())
                        .toList())
                .variants(p.getVariants().stream()
                        .filter(v -> v.getStatus() != VariantStatus.INACTIVE)
                        .map(v -> ProductDetailResponse.VariantDto.builder()
                                .id(v.getId()).color(v.getColor()).size(v.getSize())
                                .stockQuantity(v.getStockQuantity()).basePrice(v.getBasePrice())
                                .salePrice(v.getSalePrice()).status(v.getStatus().name()).build())
                        .toList())
                .createdAt(p.getCreatedAt()).updatedAt(p.getUpdatedAt())
                .build();
    }
}

