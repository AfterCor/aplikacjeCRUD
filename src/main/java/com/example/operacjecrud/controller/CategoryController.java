package com.example.operacjecrud.controller;

import com.example.operacjecrud.model.Category;
import com.example.operacjecrud.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categories;

    public CategoryController(CategoryService categories) {
        this.categories = categories;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categories.findAll());
        return "categories/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    @PostMapping
    public String create(Category category) {
        categories.save(category);
        return "redirect:/categories";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        model.addAttribute("category", categories.findById(id));
        return "categories/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id, Category category) {
        category.setId(id);
        categories.save(category);
        return "redirect:/categories";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id) {
        categories.delete(id);
        return "redirect:/categories";
    }
}
