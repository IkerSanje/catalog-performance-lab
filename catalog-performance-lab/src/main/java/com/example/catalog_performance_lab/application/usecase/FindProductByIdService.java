package com.example.catalog_performance_lab.application.usecase;

import java.util.Optional;

import com.example.catalog_performance_lab.application.port.in.FindProductByIdUseCase;
import com.example.catalog_performance_lab.domain.model.Product;
import com.example.catalog_performance_lab.domain.persistence.ProductRepository;

public class FindProductByIdService implements FindProductByIdUseCase {

    private final ProductRepository productRepository;

    public FindProductByIdService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Optional<Product> findProductById(Long id) {
        return productRepository.findById(id);
    }
}
