package com.example.catalog_performance_lab.infraestructure.rest;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.catalog_performance_lab.application.port.in.FindAllProductsUseCase;
import com.example.catalog_performance_lab.application.port.in.FindProductByCategoryUseCase;
import com.example.catalog_performance_lab.application.port.in.FindProductByIdUseCase;
import com.example.catalog_performance_lab.domain.model.Product;

@RestController
public class CatalogController {

    private final static Logger logger = LoggerFactory.getLogger(CatalogController.class);

    private final FindProductByIdUseCase findProductByIdUseCase;
    private final FindProductByCategoryUseCase findProductByCategoryUseCase;
    private final FindAllProductsUseCase findAllProductsUseCase;
    private final int maxPageSize;

    public CatalogController(FindProductByIdUseCase findProductByIdUseCase,
            FindProductByCategoryUseCase findProductByCategoryUseCase, FindAllProductsUseCase findAllProductsUseCase,
            @Value("${spring.data.web.pageable.max-page-size:100}") int maxPageSize) {
        this.findProductByIdUseCase = findProductByIdUseCase;
        this.findProductByCategoryUseCase = findProductByCategoryUseCase;
        this.findAllProductsUseCase = findAllProductsUseCase;
        this.maxPageSize = maxPageSize;
    }

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts(@RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        logger.debug("Searchig all products, page: {}, page_size: {}", page, size);

        return ResponseEntity.ok(findAllProductsUseCase.findAll(page, size));
    }

    @GetMapping("/catalog/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        logger.debug("Searching product with id: {}", id);
        return ResponseEntity.of(findProductByIdUseCase.findProductById(id));
    }

    @GetMapping("/catalog")
    public ResponseEntity<List<Product>> getProductsByCategory(@RequestParam(value = "category") String slug,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {

        logger.debug("Searching products with category: {}, page: {}, page_size: {}", slug, page, size);

        Optional<List<Product>> list = findProductByCategoryUseCase.findProductsByCategory(slug,
                Math.max(page, 0), Math.min(size > 0 ? size : 20, maxPageSize));

        if (list.isEmpty()) {
            logger.info("Category with name: {}, not found", slug);
            return ResponseEntity.notFound().build();
        }
        logger.info("Products with Category name: {}, founded", slug);
        return ResponseEntity.ok(list.get());
    }

}
