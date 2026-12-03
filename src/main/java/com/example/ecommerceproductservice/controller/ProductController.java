package com.example.ecommerceproductservice.controller;

import com.example.ecommerceproductservice.dto.request.ProductRequest;
import com.example.ecommerceproductservice.dto.request.StockUpdateRequest;
import com.example.ecommerceproductservice.dto.response.MessageResponse;
import com.example.ecommerceproductservice.dto.response.PagedResponse;
import com.example.ecommerceproductservice.dto.response.ProductResponse;
import com.example.ecommerceproductservice.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * REST controller for product management operations.
 * Public endpoints for browsing products, admin-only endpoints for CRUD.
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product management endpoints")
public class ProductController {

    private final ProductService productService;

    /**
     * Get a paginated list of products with optional filters.
     *
     * @param categoryId filter by category ID
     * @param search     search term for product name/description
     * @param minPrice   minimum price filter
     * @param maxPrice   maximum price filter
     * @param page       page number (0-indexed)
     * @param size       page size
     * @param sortBy     field to sort by
     * @param sortDir    sort direction (asc/desc)
     * @return paginated product list
     */
    @GetMapping
    @Operation(summary = "List products", description = "Get paginated products with optional filters")
    public ResponseEntity<PagedResponse<ProductResponse>> getAllProducts(
            @Parameter(description = "Filter by category ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Search by name or description") @RequestParam(required = false) String search,
            @Parameter(description = "Minimum price") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Maximum price") @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {

        PagedResponse<ProductResponse> response = productService.getAllProducts(
                categoryId, search, minPrice, maxPrice, page, size, sortBy, sortDir);
        return ResponseEntity.ok(response);
    }

    /**
     * Get a single product by its ID.
     *
     * @param id the product ID
     * @return the product details
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieve a single product by its unique identifier")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        ProductResponse response = productService.getProductById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Create a new product. Requires ADMIN role.
     *
     * @param request the product creation details
     * @return the created product with HTTP 201
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create product (Admin)", description = "Create a new product - requires ADMIN role")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Update an existing product. Requires ADMIN role.
     *
     * @param id      the product ID
     * @param request the updated product details
     * @return the updated product
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update product (Admin)", description = "Update an existing product - requires ADMIN role")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.updateProduct(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a product by ID. Requires ADMIN role.
     *
     * @param id the product ID
     * @return success message
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete product (Admin)", description = "Delete a product - requires ADMIN role")
    public ResponseEntity<MessageResponse> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(new MessageResponse("Product deleted successfully"));
    }

    /**
     * Update the stock quantity of a product. Requires ADMIN role.
     *
     * @param id      the product ID
     * @param request the stock update details
     * @return the updated product
     */
    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update stock (Admin)", description = "Update product stock quantity - requires ADMIN role")
    public ResponseEntity<ProductResponse> updateStock(
            @PathVariable Long id, @Valid @RequestBody StockUpdateRequest request) {
        ProductResponse response = productService.updateStock(id, request);
        return ResponseEntity.ok(response);
    }
}
