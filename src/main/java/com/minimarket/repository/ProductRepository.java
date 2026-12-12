package com.minimarket.repository;

import com.minimarket.model.Product;
import java.util.Optional;

public interface ProductRepository {
    boolean add(Product product);

    Optional<Product> findByCode(String code);

    Product[] findByName(String keyword);

    boolean update(Product product);

    boolean deleteByCode(String code);

    Product[] findAll();
}
