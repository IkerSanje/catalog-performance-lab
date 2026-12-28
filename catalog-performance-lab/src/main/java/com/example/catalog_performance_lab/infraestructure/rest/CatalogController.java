package com.example.catalog_performance_lab.infraestructure.rest;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.catalog_performance_lab.application.port.in.FindProductByCategoryUseCase;
import com.example.catalog_performance_lab.application.port.in.FindProductByIdUseCase;
import com.example.catalog_performance_lab.domain.model.Product;

@RestController
public class CatalogController {

    private final FindProductByIdUseCase findProductByIdUseCase;
    private final FindProductByCategoryUseCase findProductByCategoryUseCase;
    private final int maxPageSize;

    public CatalogController(FindProductByIdUseCase findProductByIdUseCase,
            FindProductByCategoryUseCase findProductByCategoryUseCase,
            @Value("${spring.data.web.pageable.max-page-size:100}") int maxPageSize) {
        this.findProductByIdUseCase = findProductByIdUseCase;
        this.findProductByCategoryUseCase = findProductByCategoryUseCase;
        this.maxPageSize = maxPageSize;
    }

    @GetMapping("/catalog/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return ResponseEntity.of(findProductByIdUseCase.findProductById(id));
    }

    @GetMapping("/catalog")
    public ResponseEntity<List<Product>> getProductsByCategory(@RequestParam(value = "category") String category,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        Optional<List<Product>> list = findProductByCategoryUseCase.findProductsByCategory(category,
                Math.max(page, 0), Math.min(size > 0 ? size : 20, maxPageSize));

        if (list.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(list.get());
    }

}
