package com.example.projectlibrary.service.SoldProduct;

import com.example.projectlibrary.model.SoldProduct;
import com.example.projectlibrary.repository.ISoldProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class SoldProductService implements ISoldProductService {

    @Autowired
    private ISoldProductRepository ISoldProductRepository;

    @Override
    public List<SoldProduct> findAll() {
        return ISoldProductRepository.findAllByOrderByUser_IdAsc();
    }

    @Override
    public SoldProduct findById(Long id) {
        return null;
    }

    @Override
    public void save(SoldProduct SoldProduct) {
        ISoldProductRepository.save(SoldProduct);
    }

    @Override
    public List<SoldProduct> findByAuthenticateId( Long id) {
        return ISoldProductRepository.findCartsByUser_Id(id);
    }

    @Override
    public void delete(Long id) {
        ISoldProductRepository.deleteById(id);
    }

    @Override
    public void saveAll(List<SoldProduct> cartList) {
        ISoldProductRepository.saveAll(cartList);
    }
}
