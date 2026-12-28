package com.example.catalog_performance_lab.application.port.in;

import java.util.Optional;

import com.example.catalog_performance_lab.domain.model.Product;

public interface FindProductByIdUseCase {

    Optional<Product> findProductById(Long id);
}
