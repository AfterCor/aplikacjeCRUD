package com.example.operacjecrud.controller;

import com.example.operacjecrud.model.Product;
import com.example.operacjecrud.service.CategoryService;
import com.example.operacjecrud.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService products;
    private final CategoryService categories;

    public ProductController(ProductService products, CategoryService categories) {
        this.products = products;
        this.categories = categories;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", products.findAll());
        return "products/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categories.findAll());
        return "products/form";
    }

    @PostMapping
    public String create(@ModelAttribute Product product) {
        products.save(product);
        return "redirect:/products";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable long id, Model model) {
        model.addAttribute("product", products.findById(id));
        return "products/details";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        model.addAttribute("product", products.findById(id));
        model.addAttribute("categories", categories.findAll());
        return "products/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id, @ModelAttribute Product product) {
        product.setId(id);
        products.save(product);
        return "redirect:/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id) {
        products.delete(id);
        return "redirect:/products";
    }
}
