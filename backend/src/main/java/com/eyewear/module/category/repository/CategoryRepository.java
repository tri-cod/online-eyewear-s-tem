package com.eyewear.module.category.repository;

import com.eyewear.module.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByStatus(String status);
    List<Category> findByParentIsNullAndStatus(String status);
    boolean existsByName(String name);
}

