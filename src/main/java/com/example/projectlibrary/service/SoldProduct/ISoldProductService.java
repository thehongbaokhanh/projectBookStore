package com.example.projectlibrary.service.SoldProduct;

import com.example.projectlibrary.model.SoldProduct;
import com.example.projectlibrary.service.IGenerationService;

import java.util.List;


public interface ISoldProductService extends IGenerationService<SoldProduct> {
    void delete(Long id);
    List<SoldProduct> findByAuthenticateId(Long id);
    void saveAll(List<SoldProduct> cartList);
}
