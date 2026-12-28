package com.example.catalog_performance_lab.infraestructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaProductRepository extends JpaRepository<ProductEntity, Long> {

    Page<ProductEntity> findByCategory_Id(Long categoryId, Pageable pageable);
}
