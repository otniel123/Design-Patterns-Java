package com.training.patterns.service;

import com.training.patterns.model.Product;
import com.training.patterns.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public Product create(Product product) {
        return repository.save(product);
    }

    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public void decreaseStock(Long productId, int quantity) {
        Product p = findById(productId);
        if (p.getStock() < quantity) {
            throw new RuntimeException("Insufficient stock for product " + productId);
        }
        p.setStock(p.getStock() - quantity);
        repository.save(p);
    }
}
