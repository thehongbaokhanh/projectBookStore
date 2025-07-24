package com.example.projectlibrary.model;

public class SoldProductInfo {
    private String username;
    private String bookTitle;
    private int quantity;
    private int price;
    private int totalPrice;

    public SoldProductInfo(String username, String bookTitle, int quantity, int price) {
        this.username = username;
        this.bookTitle = bookTitle;
        this.quantity = quantity;
        this.price = price;
        this.totalPrice = quantity * price;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(int totalPrice) {
        this.totalPrice = totalPrice;
    }
}
