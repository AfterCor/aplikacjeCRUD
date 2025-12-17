package com.example.operacjecrud.model;

import jakarta.persistence.*;

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private double weight;
    private double price;
    private int productIndex;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    public Product() {}

    public Long getId() { return id; }
    public String getName() { return name; }
    public double getWeight() { return weight; }
    public double getPrice() { return price; }
    public int getProductIndex() { return productIndex; }
    public Category getCategory() { return category; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setWeight(double weight) { this.weight = weight; }
    public void setPrice(double price) { this.price = price; }
    public void setProductIndex(int productIndex) { this.productIndex = productIndex; }
    public void setCategory(Category category) { this.category = category; }
}
