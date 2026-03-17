package com.eyewear.module.category.service.impl;

import com.eyewear.module.category.dto.CategoryResponse;
import com.eyewear.module.category.entity.Category;
import com.eyewear.module.category.repository.CategoryRepository;
import com.eyewear.module.category.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllActive() {
        return categoryRepository.findByParentIsNullAndStatus("ACTIVE")
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private CategoryResponse toResponse(Category category) {
        List<CategoryResponse> children = category.getChildren().stream()
                .filter(c -> "ACTIVE".equals(c.getStatus()))
                .map(this::toResponse)
                .collect(Collectors.toList());

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .parentId(category.getParent() != null ? category.getParent().getId() : null)
                .status(category.getStatus())
                .children(children)
                .build();
    }
}

