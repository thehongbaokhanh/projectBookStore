package com.example.projectlibrary.service;

import java.util.List;

public interface IGenerationService<T> {
    List<T> findAll();
    T findById(Long id);
    void save(T t);
}
