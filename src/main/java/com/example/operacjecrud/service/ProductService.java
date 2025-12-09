package com.example.operacjecrud.service;

import com.example.operacjecrud.model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final List<Product> products = new ArrayList<>();
    private long nextId = 1;

    public List<Product> findAll() {
        return products;
    }

    public Product findById(long id) {
        return products.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElseThrow();
    }

    public Product add(Product product) {
        product.setId(nextId++);
        products.add(product);
        return product;
    }

    public void update(long id, Product updated) {
        Product p = findById(id);
        p.setName(updated.getName());
        p.setWeight(updated.getWeight());
        p.setPrice(updated.getPrice());
        p.setCategory(updated.getCategory());
    }

    public void delete(long id) {
        products.removeIf(p -> p.getId() == id);
    }
}
