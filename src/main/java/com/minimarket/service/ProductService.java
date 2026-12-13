package com.minimarket.service;

import com.minimarket.exception.DuplicateCodeException;
import com.minimarket.exception.InvalidProductException;
import com.minimarket.exception.MiniMarketException;
import com.minimarket.model.Crockery;
import com.minimarket.model.Product;
import com.minimarket.repository.Repository;
import java.time.LocalDate;

public class ProductService {
    private final Repository<Product> repo;

    public ProductService(Repository<Product> repo) {
        if (repo == null) {
            throw new IllegalArgumentException("Kho lưu trữ không được để trống");
        }
        this.repo = repo;
    }

    public void add(Product product, LocalDate today) throws MiniMarketException {
        validate(product, today);
        if (!repo.add(product)) {
            throw new DuplicateCodeException(product.getCode());
        }
    }

    private static void validate(Product product, LocalDate today) throws InvalidProductException {
        if (product == null) {
            throw new InvalidProductException("Thiếu sản phẩm");
        }
        try {
            if (product instanceof Crockery crockery) {
                crockery.validateImportDate(today);
            }
        } catch (IllegalArgumentException e) {
            throw new InvalidProductException(e.getMessage(), e);
        }
    }
}
