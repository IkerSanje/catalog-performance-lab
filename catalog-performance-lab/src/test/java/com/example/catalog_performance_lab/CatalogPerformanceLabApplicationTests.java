package com.example.catalog_performance_lab;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import com.example.catalog_performance_lab.domain.model.Category;
import com.example.catalog_performance_lab.domain.persistence.CategoryRepository;
import com.example.catalog_performance_lab.domain.persistence.ProductRepository;
import com.example.catalog_performance_lab.infraestructure.persistence.CategoryEntity;
import com.example.catalog_performance_lab.infraestructure.persistence.JpaCategoryRepository;
import com.example.catalog_performance_lab.infraestructure.persistence.JpaProductRepository;
import com.example.catalog_performance_lab.infraestructure.persistence.ProductEntity;
import com.example.catalog_performance_lab.infraestructure.rest.CatalogController;

import jakarta.persistence.EntityManager;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:catalog;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.open-in-view=false"
})
@Transactional
class CatalogPerformanceLabApplicationTests {

	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private JpaCategoryRepository jpaCategoryRepository;

	@Autowired
	private JpaProductRepository jpaProductRepository;

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private CatalogController catalogController;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(catalogController).build();
	}

	@Test
	void returnsProductByIdThroughTheUseCase() throws Exception {
		CategoryEntity category = saveCategory("Books", "books");
		ProductEntity product = saveProduct("DDD", category);
		entityManager.clear();

		mockMvc.perform(get("/catalog/{id}", product.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(product.getId()))
				.andExpect(jsonPath("$.name").value("DDD"))
				.andExpect(jsonPath("$.category_id").value(category.getId()))
				.andExpect(jsonPath("$.category").doesNotExist());
	}

	@Test
	void returnsNotFoundWhenProductDoesNotExist() throws Exception {
		mockMvc.perform(get("/catalog/{id}", Long.MAX_VALUE))
				.andExpect(status().isNotFound())
				.andExpect(content().string(""));
	}

	@Test
	void findsOnlyProductsInTheRequestedCategory() {
		CategoryEntity books = saveCategory("Books", "books");
		CategoryEntity games = saveCategory("Games", "games");
		ProductEntity firstBook = saveProduct("DDD", books);
		ProductEntity secondBook = saveProduct("Hexagonal architecture", books);
		saveProduct("Chess", games);
		entityManager.clear();

		var products = productRepository.findByCategory(books.getId());

		assertThat(products).extracting(product -> product.getId())
				.containsExactlyInAnyOrder(firstBook.getId(), secondBook.getId());
		assertThat(products).extracting(product -> product.getName())
				.containsExactlyInAnyOrder("DDD", "Hexagonal architecture");
		assertThat(products).allSatisfy(product ->
				assertThat(product.getCategory_id()).isEqualTo(books.getId()));
	}

	@Test
	void returnsEmptyListWhenCategoryHasNoProducts() {
		CategoryEntity category = saveCategory("Books", "books");

		assertThat(productRepository.findByCategory(category.getId())).isEmpty();
	}

	@Test
	void findsCategoryBySlugAsDomainModel() {
		CategoryEntity saved = saveCategory("Books", "books");
		entityManager.clear();

		Category category = categoryRepository.findBySlug("books").orElseThrow();

		assertThat(category.getId()).isEqualTo(saved.getId());
		assertThat(category.getName()).isEqualTo("Books");
		assertThat(category.getSlug()).isEqualTo("books");
	}

	@Test
	void returnsEmptyWhenSlugDoesNotExist() {
		assertThat(categoryRepository.findBySlug("missing")).isEmpty();
	}

	@Test
	void savesNewCategoryAndReturnsGeneratedId() {
		Category category = categoryRepository.save(new Category("Books", "books"));
		entityManager.flush();
		entityManager.clear();

		assertThat(category.getId()).isNotNull();
		CategoryEntity stored = jpaCategoryRepository.findById(category.getId()).orElseThrow();
		assertThat(stored.getName()).isEqualTo("Books");
		assertThat(stored.getSlug()).isEqualTo("books");
	}

	@Test
	void createsCategoryWithGeneratedIdInsteadOfUpdatingSuppliedId() {
		CategoryEntity saved = saveCategory("Books", "books");
		entityManager.clear();

		Category created = categoryRepository.save(new Category(saved.getId(), "Games", "games"));
		entityManager.flush();
		entityManager.clear();

		assertThat(created.getId()).isNotNull().isNotEqualTo(saved.getId());
		CategoryEntity original = jpaCategoryRepository.findById(saved.getId()).orElseThrow();
		assertThat(original.getName()).isEqualTo("Books");
		assertThat(original.getSlug()).isEqualTo("books");
		CategoryEntity stored = jpaCategoryRepository.findBySlug("games").orElseThrow();
		assertThat(stored.getId()).isEqualTo(created.getId());
		assertThat(stored.getName()).isEqualTo("Games");
	}

	private CategoryEntity saveCategory(String name, String slug) {
		return jpaCategoryRepository.saveAndFlush(new CategoryEntity(name, slug));
	}

	private ProductEntity saveProduct(String name, CategoryEntity category) {
		return jpaProductRepository.saveAndFlush(new ProductEntity(null, name, category));
	}

}
