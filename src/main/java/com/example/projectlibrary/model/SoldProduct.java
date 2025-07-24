package com.example.projectlibrary.model;

import javax.persistence.*;

@Entity
@Table(name = "SoldProduct")
public class SoldProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Liên kết đến người dùng (Authenticate)
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Liên kết đến sách (Book)
    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    // Số lượng sách trong giỏ hàng
    private int quantity;
    private static Long count = 1L;

    public SoldProduct() {
    }

    public SoldProduct(User user, Book book, int quantity) {
        this.id = count++;
        this.user = user;
        this.book = book;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getAuthenticate() {
        return user;
    }

    public void setAuthenticate(User user) {
        this.user = user;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Tổng tiền = giá sách * số lượng
    public int getTotalPrice() {
        return book != null ? book.getPrice() * quantity : 0;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public String toString() {
        return "Cart{" +
                "id=" + id +
                ", authenticate=" + user.getUsername() +
                ", book=" + book.getTitle() +
                ", quantity=" + quantity +
                ", totalPrice=" + getTotalPrice() +
                '}';
    }
}