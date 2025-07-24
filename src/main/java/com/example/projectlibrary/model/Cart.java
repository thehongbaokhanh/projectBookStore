package com.example.projectlibrary.model;

import java.util.List;

public class Cart {
    private long id;
    private List<SoldProduct> soldProductList;
    private static Long count = 1L;

    public Cart(List<SoldProduct> soldProductList) {
        this.id = count++;
        this.soldProductList = soldProductList;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public List<SoldProduct> getSoldProductList() {
        return soldProductList;
    }

    public void setSoldProductList(List<SoldProduct> soldProductList) {
        this.soldProductList = soldProductList;
    }

    public int getTotalPrice() {
        int totalPrice = 0;
        for (SoldProduct soldProduct : soldProductList) {
            totalPrice += soldProduct.getTotalPrice();
        }
        return totalPrice;
    }
}

