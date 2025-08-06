package com.example.projectlibrary.service.book;

import com.example.projectlibrary.model.Book;
import com.example.projectlibrary.repository.IBookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService implements IBookService {

    @Autowired
    private IBookRepository bookRepository;

    @Override
    public List<Book> findAll() {
        return bookRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Override
    public Book findById(Long id) {
        return bookRepository.findById(id).orElse(null);
    }

    @Override
    public void save(Book book) {
        bookRepository.save(book);
    }

    @Override
    public void delete(Long id) {
        bookRepository.deleteById(id);
    }

    @Override
    public List<Book> findByTitle(String title) {
        return bookRepository.findBookByTitleContainingIgnoreCase(title);
    }

    @Override
    public void updateAvailableByQuantity(List<Book> bookList) {
        for (Book book : bookList) {
            if (book.getQuantity() == 0) {
                book.setAvailable(false);
            }
        }
        bookRepository.saveAll(bookList);
    }

    public void updateQuantityByTitle(String title, int newQuantity) {
        Book book = bookRepository.findByTitle(title).orElse(null);
        if (book != null) {
            book.setQuantity(newQuantity);
            bookRepository.save(book);
        }
    }
}