package com.example.catalog_performance_lab.infraestructure.persistence;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaProductRepository extends JpaRepository<ProductEntity, Long> {

    Page<ProductEntity> findByCategory_Id(Long categoryId, Pageable pageable);

    @Query(value = "select p from ProductEntity p join fetch p.category", countQuery = "select count(p) from ProductEntity p")
    Page<ProductEntity> findAll(Pageable pageable);

    @Query("select p from ProductEntity p join fetch p.category where p.id = :id")
    Optional<ProductEntity> findById(@Param("id") Long id);
}
