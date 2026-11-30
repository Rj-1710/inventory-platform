package com.zevoryn.inventory.product.infrastructure.persistence;

import com.zevoryn.inventory.product.domain.Product;
import com.zevoryn.inventory.product.domain.ProductRepository;
import com.zevoryn.inventory.product.domain.exception.DuplicateSkuException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


public class InMemoryProductRepository implements ProductRepository {

    private final Map<String, Product> productsBySku = new ConcurrentHashMap<>();

    @Override
    public Product save(Product product) {
        Product existingProduct = productsBySku.putIfAbsent(
                product.getSku(),
                product
        );

        if (existingProduct != null) {
            throw new DuplicateSkuException(product.getSku());
        }

        return product;
    }

    @Override
    public List<Product> findAll() {
        return productsBySku.values().stream()
                .sorted(Comparator.comparing(Product::getCreatedAt).reversed())
                .toList();
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return productsBySku.values().stream()
                .filter(product -> product.getId().equals(id))
                .findFirst();
    }
}