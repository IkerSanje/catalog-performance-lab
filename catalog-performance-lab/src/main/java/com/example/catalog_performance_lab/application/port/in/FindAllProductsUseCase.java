package com.example.catalog_performance_lab.application.port.in;

import java.util.List;

import com.example.catalog_performance_lab.domain.model.Product;

public interface FindAllProductsUseCase {

    List<Product> findAll(int page, int size);
}
