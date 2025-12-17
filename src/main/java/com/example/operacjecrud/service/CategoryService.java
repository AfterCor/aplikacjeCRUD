package com.example.operacjecrud.service;

import com.example.operacjecrud.model.Category;
import com.example.operacjecrud.repo.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repo;

    public CategoryService(CategoryRepository repo) {
        this.repo = repo;
    }

    public List<Category> findAll() { return repo.findAll(); }
    public Category findById(long id) { return repo.findById(id).orElseThrow(); }
    public Category save(Category c) { return repo.save(c); }
    public void delete(long id) { repo.deleteById(id); }
}
