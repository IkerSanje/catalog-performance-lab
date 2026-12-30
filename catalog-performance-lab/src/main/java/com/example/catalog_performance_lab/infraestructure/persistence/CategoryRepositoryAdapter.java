package com.example.catalog_performance_lab.infraestructure.persistence;

import java.util.Optional;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.catalog_performance_lab.domain.model.Category;
import com.example.catalog_performance_lab.domain.persistence.CategoryRepository;

@Repository
@Transactional(readOnly = true)
public class CategoryRepositoryAdapter implements CategoryRepository {

    private final JpaCategoryRepository jpaCategoryRepository;

    public CategoryRepositoryAdapter(JpaCategoryRepository jpaCategoryRepository) {
        this.jpaCategoryRepository = jpaCategoryRepository;
    }

    @Cacheable(value = "category", key = "#slug", sync = true)
    @Override
    public Optional<Category> findBySlug(String slug) {
        return jpaCategoryRepository.findBySlug(slug).map(this::toDomain);
    }

    @Override
    @Transactional
    public Category save(Category category) {
        CategoryEntity entity = new CategoryEntity(category.getName(), category.getSlug());
        return toDomain(jpaCategoryRepository.save(entity));
    }

    private Category toDomain(CategoryEntity entity) {
        return new Category(entity.getId(), entity.getName(), entity.getSlug());
    }
}
