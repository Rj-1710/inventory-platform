package com.zevoryn.inventory.product.api;

import com.zevoryn.inventory.common.exception.GlobalExceptionHandler;
import com.zevoryn.inventory.product.application.ProductService;
import com.zevoryn.inventory.product.application.command.CreateProductCommand;
import com.zevoryn.inventory.product.domain.Product;
import com.zevoryn.inventory.product.domain.exception.DuplicateSkuException;
import com.zevoryn.inventory.product.domain.exception.ProductNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.zevoryn.inventory.product.application.command.UpdateProductCommand;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void shouldCreateProduct() throws Exception {
        Product product = new Product(
                "IPHONE-16",
                "iPhone 16",
                "Latest iPhone model",
                new BigDecimal("79999.99")
        );

        given(productService.createProduct(any(CreateProductCommand.class)))
                .willReturn(product);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sku": "IPHONE-16",
                                  "name": "iPhone 16",
                                  "description": "Latest iPhone model",
                                  "unitPrice": 79999.99
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(product.getId().toString()))
                .andExpect(jsonPath("$.sku").value("IPHONE-16"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldRejectInvalidProductRequest() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sku": "invalid sku",
                                  "name": "",
                                  "unitPrice": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.sku").exists())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.unitPrice").exists());
    }

    @Test
    void shouldReturnConflictWhenSkuAlreadyExists() throws Exception {
        given(productService.createProduct(any(CreateProductCommand.class)))
                .willThrow(new DuplicateSkuException("IPHONE-16"));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "sku": "IPHONE-16",
                              "name": "iPhone 16",
                              "description": "Latest iPhone model",
                              "unitPrice": 79999.99
                            }
                            """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_SKU"));
    }

    @Test
    void shouldReturnProducts() throws Exception {
        Product product = new Product(
                "MACBOOK-PRO-M4",
                "MacBook Pro M4",
                "14-inch laptop with M4 chip",
                new BigDecimal("169900.00")
        );

        given(productService.listProducts())
                .willReturn(List.of(product));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("MACBOOK-PRO-M4"))
                .andExpect(jsonPath("$[0].name").value("MacBook Pro M4"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void shouldReturnProductById() throws Exception {
        Product product = new Product(
                "MACBOOK-PRO-M4",
                "MacBook Pro M4",
                null,
                new BigDecimal("169900.00")
        );

        given(productService.getProductById(product.getId()))
                .willReturn(product);

        mockMvc.perform(get("/api/products/{productId}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(product.getId().toString()))
                .andExpect(jsonPath("$.sku").value("MACBOOK-PRO-M4"));
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        UUID unknownProductId = UUID.randomUUID();

        given(productService.getProductById(unknownProductId))
                .willThrow(new ProductNotFoundException(unknownProductId));

        mockMvc.perform(get("/api/products/{productId}", unknownProductId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
    }

    @Test
    void shouldUpdateProduct() throws Exception {

        Product product = new Product(
                "IPHONE-16",
                "iPhone 16",
                "Latest iPhone model",
                new BigDecimal("79999.99")
        );

        product.updateDetails(
                "iPhone 16 Pro",
                "Updated iPhone model",
                new BigDecimal("89999.99")
        );

        given(productService.updateProduct(
                eq(product.getId()),
                any(UpdateProductCommand.class)
        )).willReturn(product);

        mockMvc.perform(put("/api/products/{productId}", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "iPhone 16 Pro",
                              "description": "Updated iPhone model",
                              "unitPrice": 89999.99
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(product.getId().toString()))
                .andExpect(jsonPath("$.name").value("iPhone 16 Pro"))
                .andExpect(jsonPath("$.description").value("Updated iPhone model"))
                .andExpect(jsonPath("$.unitPrice").value(89999.99));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingProductDoesNotExist() throws Exception {

        UUID unknownProductId = UUID.randomUUID();

        given(productService.updateProduct(
                eq(unknownProductId),
                any(UpdateProductCommand.class)
        )).willThrow(new ProductNotFoundException(unknownProductId));

        mockMvc.perform(put("/api/products/{productId}", unknownProductId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Updated Product",
                              "description": "Updated description",
                              "unitPrice": 500.00
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
    }

    @Test
    void shouldDeactivateProduct() throws Exception {

        UUID productId = UUID.randomUUID();

        mockMvc.perform(patch("/api/products/{productId}/deactivate", productId))
                .andExpect(status().isNoContent());

        verify(productService).deactivateProduct(productId);
    }

    @Test
    void shouldReturnNotFoundWhenDeactivatingProductDoesNotExist() throws Exception {

        UUID unknownProductId = UUID.randomUUID();

        willThrow(new ProductNotFoundException(unknownProductId))
                .given(productService)
                .deactivateProduct(unknownProductId);

        mockMvc.perform(patch(
                        "/api/products/{productId}/deactivate",
                        unknownProductId
                ))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
    }
}