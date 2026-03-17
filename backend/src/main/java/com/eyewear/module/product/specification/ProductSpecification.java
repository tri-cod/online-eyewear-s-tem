package com.eyewear.module.product.specification;

import com.eyewear.module.product.entity.Product;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {

    private ProductSpecification() {}

    public static Specification<Product> withFilters(
            String keyword, Long categoryId, String brand,
            String gender, String color, String sizeName,
            String frameMaterial, String shape,
            BigDecimal minPrice, BigDecimal maxPrice,
            String status) {
        return (root, query, cb) -> {
            query.distinct(true);
            List<Predicate> predicates = new ArrayList<>();

            boolean needVariantJoin = (color != null && !color.isBlank())
                    || (sizeName != null && !sizeName.isBlank())
                    || minPrice != null
                    || maxPrice != null;

            var variants = needVariantJoin ? root.join("variants") : null;

            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("sku")),  pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("brand"), "")), pattern)
                ));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (brand != null && !brand.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("brand")), brand.toLowerCase()));
            }
            if (gender != null && !gender.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("gender")), gender.toLowerCase()));
            }

            if (color != null && !color.isBlank() && variants != null) {
                predicates.add(cb.equal(cb.lower(variants.get("color")), color.toLowerCase()));
            }
            if (sizeName != null && !sizeName.isBlank() && variants != null) {
                predicates.add(cb.equal(cb.lower(variants.get("size")), sizeName.toLowerCase()));
            }

            if (frameMaterial != null && !frameMaterial.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("frameMaterial")), frameMaterial.toLowerCase()));
            }
            if (shape != null && !shape.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("shape")), shape.toLowerCase()));
            }

            if (variants != null && (minPrice != null || maxPrice != null)) {
                Expression<BigDecimal> salePrice = variants.get("salePrice");
                Expression<BigDecimal> basePrice = variants.get("basePrice");
                Expression<BigDecimal> effectivePrice = cb.coalesce(salePrice, basePrice);
                if (minPrice != null) {
                    predicates.add(cb.greaterThanOrEqualTo(effectivePrice, minPrice));
                }
                if (maxPrice != null) {
                    predicates.add(cb.lessThanOrEqualTo(effectivePrice, maxPrice));
                }
            }

            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status").as(String.class), status.toUpperCase()));
            }

            if (variants != null) {
                predicates.add(cb.notEqual(variants.get("status"), com.eyewear.common.constant.VariantStatus.INACTIVE));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}



