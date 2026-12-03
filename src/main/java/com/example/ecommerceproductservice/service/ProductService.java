package com.example.ecommerceproductservice.service;

import com.example.ecommerceproductservice.dto.request.ProductRequest;
import com.example.ecommerceproductservice.dto.request.StockUpdateRequest;
import com.example.ecommerceproductservice.dto.response.PagedResponse;
import com.example.ecommerceproductservice.dto.response.ProductResponse;
import com.example.ecommerceproductservice.entity.Category;
import com.example.ecommerceproductservice.entity.Product;
import com.example.ecommerceproductservice.exception.DuplicateResourceException;
import com.example.ecommerceproductservice.exception.ResourceNotFoundException;
import com.example.ecommerceproductservice.mapper.ProductMapper;
import com.example.ecommerceproductservice.repository.CategoryRepository;
import com.example.ecommerceproductservice.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository,
                           CategoryRepository categoryRepository,
                           ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "'search_' + #categoryId + '_' + #minPrice + '_' + #maxPrice + '_' + #search + '_' + #page + '_' + #size + '_' + #sortBy + '_' + #sortDir")
    public PagedResponse<ProductResponse> getAllProducts(Long categoryId, BigDecimal minPrice,
                                                          BigDecimal maxPrice, String search,
                                                          int page, int size,
                                                          String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage = productRepository.searchProducts(
                categoryId, minPrice, maxPrice, search, pageable);

        return toPagedResponse(productPage);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "'id_' + #id")
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return productMapper.toResponse(product);
    }

    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse createProduct(ProductRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("Product", "sku", request.getSku());
        }

        Product product = productMapper.toEntity(request);

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            product.setCategory(category);
        }

        Product savedProduct = productRepository.save(product);
        logger.info("Created product with id: {} and sku: {}", savedProduct.getId(), savedProduct.getSku());
        return productMapper.toResponse(savedProduct);
    }

    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        // Check SKU uniqueness if it's being changed
        if (!product.getSku().equals(request.getSku()) && productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("Product", "sku", request.getSku());
        }

        productMapper.updateEntityFromRequest(request, product);

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            product.setCategory(category);
        }

        Product updatedProduct = productRepository.save(product);
        logger.info("Updated product with id: {}", updatedProduct.getId());
        return productMapper.toResponse(updatedProduct);
    }

    @CacheEvict(value = "products", allEntries = true)
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        productRepository.delete(product);
        logger.info("Deleted product with id: {}", id);
    }

    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse updateStock(Long id, StockUpdateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        product.setStockQuantity(request.getStockQuantity());
        Product updatedProduct = productRepository.save(product);
        logger.info("Updated stock for product id: {} to {}", id, request.getStockQuantity());
        return productMapper.toResponse(updatedProduct);
    }

    private PagedResponse<ProductResponse> toPagedResponse(Page<Product> productPage) {
        return PagedResponse.of(
                productPage.getContent().stream()
                        .map(productMapper::toResponse)
                        .toList(),
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages(),
                productPage.isLast());
    }
}
