package com.example.projectlibrary.service.book;

import com.example.projectlibrary.model.Book;
import com.example.projectlibrary.service.IGenerationService;

import java.util.List;

public interface IBookService extends IGenerationService<Book> {
    void delete(Long id);
    List<Book> findByTitle(String title);
    void  updateAvailableByQuantity(List<Book> bookList);
    void updateQuantityByTitle(String title, int newQuantity);
    List<Book> findAllSortByAvailable();
}
