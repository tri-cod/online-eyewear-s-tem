package com.eyewear.module.product.repository;

import com.eyewear.common.constant.VariantStatus;
import com.eyewear.module.product.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {
    List<ProductVariant> findByProductIdAndStatusNot(Long productId, VariantStatus status);
    long countByStockQuantityLessThanAndStatusNot(int threshold, VariantStatus status);
}
