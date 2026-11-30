package com.zevoryn.inventory.product.application;

import com.zevoryn.inventory.product.application.command.CreateProductCommand;
import com.zevoryn.inventory.product.domain.Product;
import com.zevoryn.inventory.product.domain.ProductStatus;
import com.zevoryn.inventory.product.application.command.UpdateProductCommand;
import com.zevoryn.inventory.product.domain.exception.InvalidProductException;
import com.zevoryn.inventory.product.domain.exception.DuplicateSkuException;
import com.zevoryn.inventory.product.domain.exception.ProductNotFoundException;
import com.zevoryn.inventory.product.infrastructure.persistence.InMemoryProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(
                new InMemoryProductRepository()
        );
    }

    @Test
    void shouldCreateProduct() {
        CreateProductCommand command = new CreateProductCommand(
                "IPHONE-16",
                "iPhone 16",
                "Latest iPhone model",
                new BigDecimal("79999.99")
        );

        Product product = productService.createProduct(command);

        assertNotNull(product.getId());
        assertEquals("IPHONE-16", product.getSku());
        assertEquals(ProductStatus.ACTIVE, product.getStatus());
    }

    @Test
    void shouldRejectDuplicateSku() {
        CreateProductCommand command = new CreateProductCommand(
                "IPHONE-16",
                "iPhone 16",
                null,
                new BigDecimal("79999.99")
        );

        productService.createProduct(command);

        assertThrows(
                DuplicateSkuException.class,
                () -> productService.createProduct(command)
        );
    }

    @Test
    void shouldReturnProductById() {
        Product createdProduct = productService.createProduct(
                new CreateProductCommand(
                        "MACBOOK-PRO-M4",
                        "MacBook Pro M4",
                        null,
                        new BigDecimal("169900.00")
                )
        );

        Product foundProduct = productService.getProductById(
                createdProduct.getId()
        );

        assertEquals(createdProduct.getId(), foundProduct.getId());
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {
        UUID unknownProductId = UUID.randomUUID();

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.getProductById(unknownProductId)
        );
    }

    @Test
    void shouldUpdateProduct() {

        Product product = productService.createProduct(
                new CreateProductCommand(
                        "IPHONE-16",
                        "iPhone 16",
                        "Latest iPhone",
                        new BigDecimal("79999.99")
                )
        );

        Product updatedProduct = productService.updateProduct(
                product.getId(),
                new UpdateProductCommand(
                        "iPhone 16 Pro",
                        "Updated iPhone",
                        new BigDecimal("89999.99")
                )
        );

        assertEquals("iPhone 16 Pro", updatedProduct.getName());
        assertEquals("Updated iPhone", updatedProduct.getDescription());
        assertEquals(
                new BigDecimal("89999.99"),
                updatedProduct.getUnitPrice()
        );
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingProduct() {

        UUID unknownProductId = UUID.randomUUID();

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.updateProduct(
                        unknownProductId,
                        new UpdateProductCommand(
                                "Updated Product",
                                "Description",
                                new BigDecimal("500.00")
                        )
                )
        );
    }

    @Test
    void shouldRejectInvalidProductDetailsDuringUpdate() {

        Product product = productService.createProduct(
                new CreateProductCommand(
                        "IPHONE-16",
                        "iPhone 16",
                        null,
                        new BigDecimal("79999.99")
                )
        );

        assertThrows(
                InvalidProductException.class,
                () -> productService.updateProduct(
                        product.getId(),
                        new UpdateProductCommand(
                                "",
                                "Description",
                                new BigDecimal("500.00")
                        )
                )
        );
    }

    @Test
    void shouldDeactivateProduct() {

        Product product = productService.createProduct(
                new CreateProductCommand(
                        "IPHONE-16",
                        "iPhone 16",
                        null,
                        new BigDecimal("79999.99")
                )
        );

        productService.deactivateProduct(product.getId());

        assertEquals(ProductStatus.INACTIVE, product.getStatus());
    }

    @Test
    void shouldKeepProductInactiveWhenAlreadyDeactivated() {

        Product product = productService.createProduct(
                new CreateProductCommand(
                        "IPHONE-16",
                        "iPhone 16",
                        null,
                        new BigDecimal("79999.99")
                )
        );

        productService.deactivateProduct(product.getId());
        productService.deactivateProduct(product.getId());

        assertEquals(ProductStatus.INACTIVE, product.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenDeactivatingNonExistingProduct() {

        UUID unknownProductId = UUID.randomUUID();

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.deactivateProduct(unknownProductId)
        );
    }
}