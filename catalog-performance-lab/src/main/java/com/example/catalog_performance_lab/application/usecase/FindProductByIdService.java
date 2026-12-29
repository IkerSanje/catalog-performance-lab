package com.example.catalog_performance_lab.application.usecase;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.catalog_performance_lab.application.port.in.FindProductByIdUseCase;
import com.example.catalog_performance_lab.domain.model.Product;
import com.example.catalog_performance_lab.domain.persistence.ProductRepository;

public class FindProductByIdService implements FindProductByIdUseCase {

    private final static Logger logger = LoggerFactory.getLogger(FindProductByIdService.class);

    private final ProductRepository productRepository;

    public FindProductByIdService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Optional<Product> findProductById(Long id) {
        Optional<Product> product = productRepository.findById(id);

        if (product.isEmpty()) {
            logger.warn("Product not found productId={}", id);
        } else {
            logger.info("Product found productId={}", id);
        }

        return product;
    }
}
