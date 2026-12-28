package com.example.catalog_performance_lab.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.catalog_performance_lab.domain.model.Product;
import com.example.catalog_performance_lab.domain.persistence.ProductRepository;

@ExtendWith(MockitoExtension.class)
class FindProductByIdServiceTests {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private FindProductByIdService service;

    @Test
    void returnsProductFromOutputPort() {
        Product product = new Product(7L, "DDD", 3L);
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));

        assertThat(service.findProductById(7L)).containsSame(product);
        verify(productRepository).findById(7L);
    }

    @Test
    void preservesAbsenceWithoutDependingOnHttp() {
        when(productRepository.findById(7L)).thenReturn(Optional.empty());

        assertThat(service.findProductById(7L)).isEmpty();
        verify(productRepository).findById(7L);
    }
}
