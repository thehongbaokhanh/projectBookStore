package com.example.projectlibrary.repository;

import com.example.projectlibrary.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import java.util.List;

public interface IBookRepository extends JpaRepository<Book, Long> {
    List<Book> findBookByTitleContainingIgnoreCase(String title);
    Optional<Book> findByTitle(String title);
}
