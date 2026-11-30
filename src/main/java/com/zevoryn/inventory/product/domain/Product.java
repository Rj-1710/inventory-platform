package com.zevoryn.inventory.product.domain;

import com.zevoryn.inventory.product.domain.exception.InvalidProductException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.regex.Pattern;

@Entity
@Table(name = "products")
public class Product {

    private static final Pattern SKU_PATTERN =
            Pattern.compile("^[A-Z0-9-]{3,30}$");

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true, length = 30)
    private String sku;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProductStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Product() {
        // Required by JPA/Hibernate.
    }

    public Product(String sku, String name, String description, BigDecimal unitPrice) {
        validateSku(sku);
        validateName(name);
        validateDescription(description);
        validateUnitPrice(unitPrice);

        this.id = UUID.randomUUID();
        this.sku = sku.trim();
        this.name = name.trim();
        this.description = description == null || description.isBlank()
                ? null
                : description.trim();
        this.unitPrice = unitPrice;
        this.status = ProductStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    private void validateSku(String sku) {
        if (sku == null || !SKU_PATTERN.matcher(sku.trim()).matches()) {
            throw new InvalidProductException(
                    "SKU must contain 3 to 30 uppercase letters, digits, or hyphens."
            );
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidProductException("Product name is required.");
        }

        int nameLength = name.trim().length();

        if (nameLength < 2 || nameLength > 150) {
            throw new InvalidProductException(
                    "Product name must contain between 2 and 150 characters."
            );
        }
    }

    private void validateDescription(String description) {
        if (description != null && description.trim().length() > 1000) {
            throw new InvalidProductException(
                    "Product description cannot exceed 1000 characters."
            );
        }
    }

    private void validateUnitPrice(BigDecimal unitPrice) {
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductException(
                    "Unit price must be greater than zero."
            );
        }
    }

    public void updateDetails(
            String name,
            String description,
            BigDecimal unitPrice
    ) {
        validateName(name);
        validateDescription(description);
        validateUnitPrice(unitPrice);

        this.name = name.trim();
        this.description = description == null || description.isBlank()
                ? null
                : description.trim();
        this.unitPrice = unitPrice;
    }


    public void deactivate() {
        if (this.status == ProductStatus.INACTIVE) {
            return;
        }

        this.status = ProductStatus.INACTIVE;
    }


    public UUID getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public ProductStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}