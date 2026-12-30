package com.example.catalog_performance_lab.infraestructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.catalog_performance_lab.domain.model.Category;
import com.example.catalog_performance_lab.domain.model.Product;
import com.example.catalog_performance_lab.domain.persistence.ProductRepository;

@Repository
@Transactional(readOnly = true)
public class ProductRepositoryAdapter implements ProductRepository {

    private final JpaProductRepository jpaProductRepository;

    public ProductRepositoryAdapter(JpaProductRepository jpaProductRepository) {
        this.jpaProductRepository = jpaProductRepository;
    }

    @Cacheable(value = "products", key = "#id", sync = true)
    @Override
    public Optional<Product> findById(Long id) {
        return jpaProductRepository.findById(id).map(this::toDomain);
    }

    private Product toDomain(ProductEntity entity) {
        CategoryEntity categoryEntity = entity.getCategory();
        Category category = new Category(categoryEntity.getId(), categoryEntity.getName(), categoryEntity.getSlug());
        return new Product(entity.getId(), entity.getName(), category);
    }

    @Cacheable(value = "products", key = "#categoryId + '-' + #page + '-' + #size", sync = true)
    @Override
    public List<Product> findByCategory_Id(Long categoryId, int page, int size) {
        return jpaProductRepository.findByCategory_Id(categoryId, PageRequest.of(page, size, Sort.by("id")))
                .getContent().stream()
                .map(this::toDomain).toList();
    }

    @Cacheable(value = "products", key = "#page + '-' + #size", sync = true)
    @Override
    public List<Product> findAll(int page, int size) {
        return jpaProductRepository.findAll(PageRequest.of(page, size, Sort.by("id")))
                .getContent()
                .stream()
                .map(this::toDomain)
                .toList();
    }
}
