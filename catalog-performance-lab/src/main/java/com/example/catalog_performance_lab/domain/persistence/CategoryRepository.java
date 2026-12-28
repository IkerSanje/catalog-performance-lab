package com.example.catalog_performance_lab.domain.persistence;

import java.util.Optional;

import com.example.catalog_performance_lab.domain.model.Category;

public interface CategoryRepository {

    Optional<Category> findBySlug(String slug);

    Category save(Category category);
}
