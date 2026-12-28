package com.example.catalog_performance_lab.infraestructure.rest;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.catalog_performance_lab.application.port.in.FindProductByIdUseCase;
import com.example.catalog_performance_lab.domain.model.Product;

import jakarta.websocket.server.PathParam;

@RestController
public class CatalogController {

    private final FindProductByIdUseCase findProductByIdUseCase;

    public CatalogController(FindProductByIdUseCase findProductByIdUseCase) {
        this.findProductByIdUseCase = findProductByIdUseCase;
    }

    @GetMapping("/catalog/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return ResponseEntity.of(findProductByIdUseCase.findProductById(id));
    }

    @GetMapping("/catalog")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathParam(value = "category") String category) {
        return null;
    }

}
