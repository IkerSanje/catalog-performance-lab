package com.example.catalog_performance_lab.application.port.in;

import java.util.List;
import java.util.Optional;

import com.example.catalog_performance_lab.domain.model.Product;

public interface FindProductByCategoryUseCase {

    Optional<List<Product>> findProductsByCategory(String slug, int page, int size);

}
