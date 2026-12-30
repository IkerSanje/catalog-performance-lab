package com.example.catalog_performance_lab.infraestructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.catalog_performance_lab.application.port.in.FindAllProductsUseCase;
import com.example.catalog_performance_lab.application.port.in.FindProductByCategoryUseCase;
import com.example.catalog_performance_lab.application.port.in.FindProductByIdUseCase;
import com.example.catalog_performance_lab.application.usecase.FindAllProductsService;
import com.example.catalog_performance_lab.application.usecase.FindProductByIdService;
import com.example.catalog_performance_lab.application.usecase.FindProductsByCategoryService;
import com.example.catalog_performance_lab.domain.persistence.CategoryRepository;
import com.example.catalog_performance_lab.domain.persistence.ProductRepository;

@Configuration
public class UseCaseConfiguration {

    @Bean
    public FindProductByIdUseCase findProductByIdUseCase(ProductRepository productRepository) {
        return new FindProductByIdService(productRepository);
    }

    @Bean
    public FindProductByCategoryUseCase findProductByCategoryUseCase(ProductRepository productRepository,
            CategoryRepository categoryRepository) {
        return new FindProductsByCategoryService(productRepository, categoryRepository);
    }

    @Bean
    public FindAllProductsUseCase findAllProductsUseCase(ProductRepository productRepository) {
        return new FindAllProductsService(productRepository);
    }

}
