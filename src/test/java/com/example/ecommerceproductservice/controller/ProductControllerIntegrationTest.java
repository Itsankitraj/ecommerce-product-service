package com.example.ecommerceproductservice.controller;

import com.example.ecommerceproductservice.dto.response.ProductResponse;
import com.example.ecommerceproductservice.dto.response.PagedResponse;
import com.example.ecommerceproductservice.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ProductController.
 * Tests the full request/response cycle including security.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/products - Should return paginated products without auth")
    void shouldReturnProductsWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/products")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /api/products - Should reject unauthenticated create")
    void shouldRejectUnauthenticatedCreate() throws Exception {
        String productJson = """
                {
                    "name": "Test Product",
                    "description": "A test product",
                    "price": 19.99,
                    "sku": "TST-001",
                    "stockQuantity": 100,
                    "categoryId": 1
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("DELETE /api/products/1 - Should reject unauthenticated delete")
    void shouldRejectUnauthenticatedDelete() throws Exception {
        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/products/999 - Should return 404 for non-existent product")
    void shouldReturn404ForNonExistentProduct() throws Exception {
        mockMvc.perform(get("/api/products/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
