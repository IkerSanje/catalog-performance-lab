package com.example.catalog_performance_lab.application.usecase;

import java.util.List;

import com.example.catalog_performance_lab.application.port.in.FindAllProductsUseCase;
import com.example.catalog_performance_lab.domain.model.Product;
import com.example.catalog_performance_lab.domain.persistence.ProductRepository;

public class FindAllProductsService implements FindAllProductsUseCase {

    private final ProductRepository productRepository;

    public FindAllProductsService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Product> findAll(int page, int size) {
        return productRepository.findAll(page, size);
    }

}
