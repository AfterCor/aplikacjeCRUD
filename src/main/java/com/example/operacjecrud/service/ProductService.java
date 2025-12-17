package com.example.operacjecrud.service;

import com.example.operacjecrud.model.Product;
import com.example.operacjecrud.repo.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    public List<Product> findAll() { return repo.findAll(); }
    public Product findById(long id) { return repo.findById(id).orElseThrow(); }
    public Product save(Product p) { return repo.save(p); }
    public void delete(long id) { repo.deleteById(id); }
}
