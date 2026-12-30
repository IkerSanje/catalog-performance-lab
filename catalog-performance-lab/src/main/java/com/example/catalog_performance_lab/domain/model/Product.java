package com.example.catalog_performance_lab.domain.model;

public class Product {

    private Long id;
    private String name;
    private Category category_id;

    public Product() {
    }

    public Product(Long id, String name, Category category_id) {
        this.id = id;
        this.name = name;
        this.category_id = category_id;
    }

    public Product(String name, Category category_id) {
        this.name = name;
        this.category_id = category_id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory_id() {
        return category_id;
    }

    public void setCategory_id(Category category_id) {
        this.category_id = category_id;
    }

}
