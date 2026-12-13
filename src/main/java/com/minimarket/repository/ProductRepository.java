package com.minimarket.repository;

import com.minimarket.model.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    boolean add(Product product);

    Optional<Product> findByCode(String code);

    List<Product> findByName(String keyword);

    boolean update(Product product);

    boolean deleteByCode(String code);

    List<Product> findAll();
}
