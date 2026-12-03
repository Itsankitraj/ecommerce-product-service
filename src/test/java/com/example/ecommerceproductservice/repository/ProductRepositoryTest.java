package com.example.ecommerceproductservice.repository;

import com.example.ecommerceproductservice.entity.Product;
import com.example.ecommerceproductservice.entity.Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests using @DataJpaTest.
 * Tests custom query methods with an embedded H2 database.
 */
@DataJpaTest
@ActiveProfiles("dev")
class ProductRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    @DisplayName("Should find product by SKU")
    void shouldFindProductBySku() {
        Category category = new Category();
        category.setName("Electronics");
        category.setSlug("electronics");
        entityManager.persist(category);

        Product product = new Product();
        product.setName("Keyboard");
        product.setDescription("Mechanical keyboard");
        product.setPrice(new BigDecimal("79.99"));
        product.setSku("KB-001");
        product.setStockQuantity(50);
        product.setActive(true);
        product.setCategory(category);
        entityManager.persist(product);
        entityManager.flush();

        Optional<Product> found = productRepository.findBySku("KB-001");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Keyboard");
    }

    @Test
    @DisplayName("Should return empty for non-existent SKU")
    void shouldReturnEmptyForNonExistentSku() {
        Optional<Product> found = productRepository.findBySku("NONEXISTENT");
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should find active products by category")
    void shouldFindActiveProductsByCategory() {
        Category category = new Category();
        category.setName("Books");
        category.setSlug("books");
        entityManager.persist(category);

        Product active = new Product();
        active.setName("Java Book");
        active.setDescription("Learning Java");
        active.setPrice(new BigDecimal("39.99"));
        active.setSku("BK-001");
        active.setStockQuantity(20);
        active.setActive(true);
        active.setCategory(category);
        entityManager.persist(active);

        Product inactive = new Product();
        inactive.setName("Old Book");
        inactive.setDescription("Deprecated");
        inactive.setPrice(new BigDecimal("9.99"));
        inactive.setSku("BK-002");
        inactive.setStockQuantity(0);
        inactive.setActive(false);
        inactive.setCategory(category);
        entityManager.persist(inactive);

        entityManager.flush();

        Page<Product> results = productRepository.findByCategoryIdAndActiveTrue(
                category.getId(), PageRequest.of(0, 10));

        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getContent().get(0).getName()).isEqualTo("Java Book");
    }
}
