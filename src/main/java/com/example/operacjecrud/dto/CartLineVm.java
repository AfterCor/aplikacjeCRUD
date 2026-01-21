package com.example.operacjecrud.dto;

import java.math.BigDecimal;

public class CartLineVm {
    private final Long productId;
    private final String label;
    private final BigDecimal price;
    private final int qty;
    private final BigDecimal lineTotal;

    public CartLineVm(Long productId, String label, BigDecimal price, int qty, BigDecimal lineTotal) {
        this.productId = productId;
        this.label = label;
        this.price = price;
        this.qty = qty;
        this.lineTotal = lineTotal;
    }

    public Long getProductId() { return productId; }
    public String getLabel() { return label; }
    public BigDecimal getPrice() { return price; }
    public int getQty() { return qty; }
    public BigDecimal getLineTotal() { return lineTotal; }

    public boolean isHasPrice() { return price != null; }
    public boolean isHasLineTotal() { return lineTotal != null; }
}
