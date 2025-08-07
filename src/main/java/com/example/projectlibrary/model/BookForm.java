package com.example.projectlibrary.model;

import org.springframework.web.multipart.MultipartFile;

public class BookForm {
    private Long id;
    private MultipartFile image;
    private String title;
    private String author;
    private int published;
    private int quantity;
    private String description;
    private int price;
    private boolean available;
    private int category;

    public BookForm(Long id, MultipartFile image, String title, String author, int published, int quantity, String description, int price, boolean available, int category) {
        this.id = id;
        this.image = image;
        this.title = title;
        this.author = author;
        this.published = published;
        this.quantity = quantity;
        this.description = description;
        this.price = price;
        this.available = available;
        this.category = category;
    }

    public BookForm() {
    }

    public BookForm(Long id, String title, String author, int published, int quantity, String description, int price, boolean available, int category) {
    this.id = id;
    this.title = title;
    this.author = author;
    this.published = published;
    this.quantity = quantity;
    this.description = description;
    this.price = price;
    this.available = available;
    this.category = category;
    }

    public int getCategory() {
        return category;
    }

    public void setCategory(int category) {
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MultipartFile getImage() {
        return image;
    }

    public void setImage(MultipartFile image) {
        this.image = image;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getPublished() {
        return published;
    }

    public void setPublished(int published) {
        this.published = published;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
