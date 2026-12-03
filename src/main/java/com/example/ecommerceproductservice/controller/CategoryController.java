package com.example.ecommerceproductservice.controller;

import com.example.ecommerceproductservice.dto.request.CategoryRequest;
import com.example.ecommerceproductservice.dto.response.CategoryResponse;
import com.example.ecommerceproductservice.dto.response.MessageResponse;
import com.example.ecommerceproductservice.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for product category management.
 * Public endpoints for browsing categories, admin-only for CRUD.
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Product category management endpoints")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Get all product categories.
     *
     * @return list of all categories
     */
    @GetMapping
    @Operation(summary = "List all categories", description = "Get all product categories")
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        List<CategoryResponse> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    /**
     * Get a category by its ID.
     *
     * @param id the category ID
     * @return the category details
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID", description = "Retrieve a single category")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable Long id) {
        CategoryResponse response = categoryService.getCategoryById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Get a category by its URL slug.
     *
     * @param slug the category slug
     * @return the category details
     */
    @GetMapping("/slug/{slug}")
    @Operation(summary = "Get category by slug", description = "Retrieve a category by its URL-friendly slug")
    public ResponseEntity<CategoryResponse> getCategoryBySlug(@PathVariable String slug) {
        CategoryResponse response = categoryService.getCategoryBySlug(slug);
        return ResponseEntity.ok(response);
    }

    /**
     * Create a new category. Requires ADMIN role.
     *
     * @param request the category creation details
     * @return the created category with HTTP 201
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create category (Admin)", description = "Create a new category - requires ADMIN role")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse response = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Update an existing category. Requires ADMIN role.
     *
     * @param id      the category ID
     * @param request the updated category details
     * @return the updated category
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update category (Admin)", description = "Update an existing category - requires ADMIN role")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        CategoryResponse response = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a category. Requires ADMIN role.
     *
     * @param id the category ID
     * @return success message
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete category (Admin)", description = "Delete a category - requires ADMIN role")
    public ResponseEntity<MessageResponse> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(new MessageResponse("Category deleted successfully"));
    }
}
