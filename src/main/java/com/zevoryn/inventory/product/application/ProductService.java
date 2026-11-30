package com.zevoryn.inventory.product.application;

import com.zevoryn.inventory.product.application.command.CreateProductCommand;
import com.zevoryn.inventory.product.application.command.UpdateProductCommand;
import com.zevoryn.inventory.product.domain.Product;
import com.zevoryn.inventory.product.domain.ProductRepository;
import com.zevoryn.inventory.product.domain.exception.ProductNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product createProduct(CreateProductCommand command) {
        Product product = new Product(
                command.sku(),
                command.name(),
                command.description(),
                command.unitPrice()
        );

        return productRepository.save(product);
    }

    public List<Product> listProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(UUID productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    @Transactional
    public Product updateProduct(
            UUID productId,
            UpdateProductCommand command
    ) {
        Product product = getProductById(productId);

        product.updateDetails(
                command.name(),
                command.description(),
                command.unitPrice()
        );

        return product;
    }

    @Transactional
    public void deactivateProduct(UUID productId) {
        Product product = getProductById(productId);

        product.deactivate();
    }

}