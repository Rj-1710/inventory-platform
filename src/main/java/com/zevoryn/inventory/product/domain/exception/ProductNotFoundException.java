package com.zevoryn.inventory.product.domain.exception;

import java.util.UUID;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(UUID productId) {
        super("Product with ID '" + productId + "' was not found.");
    }
}