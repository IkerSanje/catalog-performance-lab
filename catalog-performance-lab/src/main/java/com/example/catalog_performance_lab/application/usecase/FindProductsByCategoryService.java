package com.example.catalog_performance_lab.application.usecase;

import java.util.List;
import java.util.Optional;

import com.example.catalog_performance_lab.application.port.in.FindProductByCategoryUseCase;
import com.example.catalog_performance_lab.domain.model.Product;
import com.example.catalog_performance_lab.domain.persistence.CategoryRepository;
import com.example.catalog_performance_lab.domain.persistence.ProductRepository;

public class FindProductsByCategoryService implements FindProductByCategoryUseCase {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public FindProductsByCategoryService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Optional<List<Product>> findProductsByCategory(String slug, int page, int size) {
        return categoryRepository.findBySlug(slug)
                .map(category -> productRepository.findByCategory_Id(category.getId(), page, size));
    }

}
