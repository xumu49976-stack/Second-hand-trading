package com.campus.trade;

import java.math.BigDecimal;

public class ProductDetail {
    private final long id;
    private final String name;
    private final BigDecimal price;
    private final int stock;
    private final String ownerNickname;

    public ProductDetail(long id, String name, BigDecimal price, int stock, String ownerNickname) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.ownerNickname = ownerNickname;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public String getOwnerNickname() {
        return ownerNickname;
    }

    @Override
    public String toString() {
        return "ProductDetail{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", ownerNickname=" + ownerNickname +
                '}';
    }
}
