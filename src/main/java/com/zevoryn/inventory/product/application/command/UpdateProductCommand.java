package com.zevoryn.inventory.product.application.command;

import java.math.BigDecimal;

public record UpdateProductCommand(
        String name,
        String description,
        BigDecimal unitPrice
) {
}