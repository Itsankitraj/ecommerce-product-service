package com.example.ecommerceproductservice.service;

import com.example.ecommerceproductservice.dto.request.ProductRequest;
import com.example.ecommerceproductservice.dto.request.StockUpdateRequest;
import com.example.ecommerceproductservice.dto.response.PagedResponse;
import com.example.ecommerceproductservice.dto.response.ProductResponse;
import com.example.ecommerceproductservice.entity.Category;
import com.example.ecommerceproductservice.entity.Product;
import com.example.ecommerceproductservice.exception.ResourceNotFoundException;
import com.example.ecommerceproductservice.mapper.ProductMapper;
import com.example.ecommerceproductservice.repository.CategoryRepository;
import com.example.ecommerceproductservice.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProductService implementation.
 * Uses Mockito to isolate the service layer from repository dependencies.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductService productService;

    private Product sampleProduct;
    private ProductResponse sampleResponse;
    private Category sampleCategory;

    @BeforeEach
    void setUp() {
        sampleCategory = new Category();
        sampleCategory.setId(1L);
        sampleCategory.setName("Electronics");
        sampleCategory.setSlug("electronics");

        sampleProduct = new Product();
        sampleProduct.setId(1L);
        sampleProduct.setName("Wireless Mouse");
        sampleProduct.setDescription("Ergonomic wireless mouse with Bluetooth");
        sampleProduct.setPrice(new BigDecimal("29.99"));
        sampleProduct.setSku("WM-001");
        sampleProduct.setStockQuantity(150);
        sampleProduct.setActive(true);
        sampleProduct.setCategory(sampleCategory);
        sampleProduct.setCreatedAt(LocalDateTime.now());
        sampleProduct.setUpdatedAt(LocalDateTime.now());

        sampleResponse = new ProductResponse();
        sampleResponse.setId(1L);
        sampleResponse.setName("Wireless Mouse");
        sampleResponse.setDescription("Ergonomic wireless mouse with Bluetooth");
        sampleResponse.setPrice(new BigDecimal("29.99"));
        sampleResponse.setSku("WM-001");
        sampleResponse.setStockQuantity(150);
        sampleResponse.setActive(true);
        sampleResponse.setCategoryName("Electronics");
    }

    @Nested
    @DisplayName("Get Product by ID")
    class GetProductById {

        @Test
        @DisplayName("Should return product when found")
        void shouldReturnProductWhenFound() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productMapper.toResponse(sampleProduct)).thenReturn(sampleResponse);

            ProductResponse result = productService.getProductById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Wireless Mouse");
            verify(productRepository).findById(1L);
        }

        @Test
        @DisplayName("Should throw exception when product not found")
        void shouldThrowExceptionWhenNotFound() {
            when(productRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.getProductById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Product");
        }
    }

    @Nested
    @DisplayName("Create Product")
    class CreateProduct {

        @Test
        @DisplayName("Should create product successfully")
        void shouldCreateProductSuccessfully() {
            ProductRequest request = new ProductRequest();
            request.setName("Wireless Mouse");
            request.setDescription("Ergonomic wireless mouse");
            request.setPrice(new BigDecimal("29.99"));
            request.setSku("WM-001");
            request.setStockQuantity(150);
            request.setCategoryId(1L);

            when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleCategory));
            when(productMapper.toEntity(request)).thenReturn(sampleProduct);
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);
            when(productMapper.toResponse(sampleProduct)).thenReturn(sampleResponse);

            ProductResponse result = productService.createProduct(request);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Wireless Mouse");
            verify(productRepository).save(any(Product.class));
        }
    }

    @Nested
    @DisplayName("Delete Product")
    class DeleteProduct {

        @Test
        @DisplayName("Should delete product when found")
        void shouldDeleteProductWhenFound() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            doNothing().when(productRepository).delete(sampleProduct);

            productService.deleteProduct(1L);

            verify(productRepository).delete(sampleProduct);
        }

        @Test
        @DisplayName("Should throw exception when deleting non-existent product")
        void shouldThrowWhenDeletingNonExistent() {
            when(productRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.deleteProduct(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Update Stock")
    class UpdateStock {

        @Test
        @DisplayName("Should update stock quantity successfully")
        void shouldUpdateStockSuccessfully() {
            StockUpdateRequest stockRequest = new StockUpdateRequest();
            stockRequest.setQuantity(200);

            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);
            when(productMapper.toResponse(any(Product.class))).thenReturn(sampleResponse);

            ProductResponse result = productService.updateStock(1L, stockRequest);

            assertThat(result).isNotNull();
            verify(productRepository).save(any(Product.class));
        }
    }
}
