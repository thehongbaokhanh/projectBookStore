package com.example.projectlibrary.repository;

import com.example.projectlibrary.model.SoldProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ISoldProductRepository extends JpaRepository<SoldProduct, Long> {
        List<SoldProduct> findAllByOrderByUser_IdAsc();
        List<SoldProduct> findCartsByUser_Id(Long id);
}
