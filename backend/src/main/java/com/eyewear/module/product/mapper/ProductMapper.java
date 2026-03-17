package com.eyewear.module.product.mapper;

import com.eyewear.module.product.dto.ProductResponse;
import com.eyewear.module.product.entity.Product;
import com.eyewear.module.product.entity.ProductImage;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "categoryId",
            expression = "java(product.getCategory() != null ? product.getCategory().getId() : null)")
    @Mapping(target = "categoryName",
            expression = "java(product.getCategory() != null ? product.getCategory().getName() : null)")
    @Mapping(target = "status", expression = "java(product.getStatus().name())")
    @Mapping(target = "thumbnailUrl", ignore = true)
    @Mapping(target = "minPrice", source = "minPrice")
    @Mapping(target = "maxPrice", source = "maxPrice")
    ProductResponse toProductResponse(Product product);

    @AfterMapping
    default void setThumbnailUrl(Product product, @MappingTarget ProductResponse response) {
        String url = product.getImages().stream()
                .filter(ProductImage::isThumbnail)
                .findFirst()
                .map(ProductImage::getImageUrl)
                .orElse(null);
        response.setThumbnailUrl(url);
    }
}
