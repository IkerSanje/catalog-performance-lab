package com.example.catalog_performance_lab.infraestructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.catalog_performance_lab.application.port.in.FindProductByIdUseCase;
import com.example.catalog_performance_lab.application.usecase.FindProductByIdService;
import com.example.catalog_performance_lab.domain.persistence.ProductRepository;

@Configuration
public class UseCaseConfiguration {

    @Bean
    public FindProductByIdUseCase findProductByIdUseCase(ProductRepository productRepository) {
        return new FindProductByIdService(productRepository);
    }
}
