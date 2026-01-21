package com.example.operacjecrud.dto;

import java.math.BigDecimal;

public class ShopProductVm {
    private final Long id;
    private final String label;
    private final BigDecimal price;

    public ShopProductVm(Long id, String label, BigDecimal price) {
        this.id = id;
        this.label = label;
        this.price = price;
    }

    public Long getId() { return id; }
    public String getLabel() { return label; }
    public BigDecimal getPrice() { return price; }
    public boolean isHasPrice() { return price != null; }
}