package com.example.catalog_performance_lab;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import com.example.catalog_performance_lab.infraestructure.persistence.CategoryEntity;
import com.example.catalog_performance_lab.infraestructure.persistence.JpaCategoryRepository;
import com.example.catalog_performance_lab.infraestructure.persistence.JpaProductRepository;
import com.example.catalog_performance_lab.infraestructure.persistence.ProductEntity;
import com.example.catalog_performance_lab.infraestructure.rest.CatalogController;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:catalog-pagination;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.open-in-view=false"
})
@Transactional
class CategoryPaginationTests {

    @Autowired
    private JpaCategoryRepository categories;

    @Autowired
    private JpaProductRepository products;

    @Autowired
    private CatalogController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void pagesProductsInIdOrderAndLimitsThePageSize() throws Exception {
        CategoryEntity category = categories.saveAndFlush(new CategoryEntity("Books", "books"));
        List<ProductEntity> saved = new ArrayList<>();
        for (int i = 0; i < 105; i++) {
            saved.add(products.save(new ProductEntity(null, "Book " + i, category)));
        }
        products.flush();

        mockMvc.perform(get("/catalog").param("category", "books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(20))
                .andExpect(jsonPath("$[0].id").value(saved.get(0).getId()))
                .andExpect(jsonPath("$[19].id").value(saved.get(19).getId()));

        mockMvc.perform(get("/catalog").param("category", "books").param("page", "1").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(20))
                .andExpect(jsonPath("$[0].id").value(saved.get(20).getId()))
                .andExpect(jsonPath("$[19].id").value(saved.get(39).getId()));

        mockMvc.perform(get("/catalog").param("category", "books").param("size", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(100));
    }

    @Test
    void distinguishesMissingCategoryFromAnEmptyCategory() throws Exception {
        categories.saveAndFlush(new CategoryEntity("Books", "books"));

        mockMvc.perform(get("/catalog").param("category", "books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/catalog").param("category", "missing"))
                .andExpect(status().isNotFound());
    }
}
