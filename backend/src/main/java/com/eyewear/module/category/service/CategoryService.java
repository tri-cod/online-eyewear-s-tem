package com.eyewear.module.category.service;

import com.eyewear.module.category.dto.CategoryResponse;

import java.util.List;

public interface CategoryService {
    List<CategoryResponse> getAllActive();
}

