package com.example.catalog_performance_lab.domain.persistence;

import java.util.List;
import java.util.Optional;

import com.example.catalog_performance_lab.domain.model.Product;

public interface ProductRepository {

    Optional<Product> findById(Long id);

    List<Product> findAll(int page, int size);

    List<Product> findByCategory_Id(Long categoryId, int page, int size);
}
