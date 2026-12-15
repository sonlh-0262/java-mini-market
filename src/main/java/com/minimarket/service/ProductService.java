package com.minimarket.service;

import com.minimarket.exception.CsvFormatException;
import com.minimarket.exception.DuplicateCodeException;
import com.minimarket.exception.InvalidProductException;
import com.minimarket.exception.MiniMarketException;
import com.minimarket.exception.ProductNotFoundException;
import com.minimarket.io.CsvFiles;
import com.minimarket.model.Crockery;
import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import com.minimarket.repository.Repository;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProductService {
    private final Repository<Product> repo;
    private final Object inventoryLock = new Object();

    public ProductService(Repository<Product> repo) {
        if (repo == null) {
            throw new IllegalArgumentException("Kho lưu trữ không được để trống");
        }
        this.repo = repo;
    }

    public void add(Product product, LocalDate today) throws MiniMarketException {
        validate(product, today);
        synchronized (inventoryLock) {
            if (!repo.add(product)) {
                throw new DuplicateCodeException(product.getCode());
            }
        }
    }

    public void replaceAllValidated(Collection<Product> items, LocalDate today) throws MiniMarketException {
        Set<String> codes = new HashSet<>();
        for (Product product : items) {
            validate(product, today);
            if (!codes.add(product.getCode())) {
                throw new DuplicateCodeException(product.getCode());
            }
        }
        synchronized (inventoryLock) {
            repo.replaceAll(items);
        }
    }

    public void update(Product product, LocalDate today) throws MiniMarketException {
        validate(product, today);
        synchronized (inventoryLock) {
            if (!repo.update(product)) {
                throw new ProductNotFoundException(product.getCode());
            }
        }
    }

    public void delete(String code) throws MiniMarketException {
        synchronized (inventoryLock) {
            Product product = findByCode(code);
            repo.deleteByCode(product.getCode());
        }
    }

    public Product updateQuantity(String code, int delta) throws MiniMarketException {
        if (delta == 0) {
            throw new InvalidProductException("Số lượng nhập/xuất phải khác 0");
        }
        synchronized (inventoryLock) {
            Product product = findByCode(code);
            int next;
            try {
                next = Math.addExact(product.getQuantity(), delta);
            } catch (ArithmeticException e) {
                throw new InvalidProductException("Tồn kho vượt giới hạn khi cộng " + delta, e);
            }
            if (next < 0) {
                throw new InvalidProductException("Tồn kho không đủ: còn " + product.getQuantity()
                        + ", thay đổi " + delta);
            }
            product.setQuantity(next);
            return product;
        }
    }

    public List<String> snapshotCsv() throws CsvFormatException {
        synchronized (inventoryLock) {
            return CsvFiles.snapshotLines(repo.findAll());
        }
    }

    public List<ReportRow> reportSnapshot(LocalDate today) {
        synchronized (inventoryLock) {
            return repo.findAll().stream().map(p -> ReportRow.of(p, today)).toList();
        }
    }

    private Product findByCode(String code) throws MiniMarketException {
        String canonical;
        try {
            canonical = ProductCodes.normalize(code);
        } catch (IllegalArgumentException e) {
            throw new InvalidProductException(e.getMessage(), e);
        }
        return repo.findByCode(canonical).orElseThrow(() -> new ProductNotFoundException(canonical));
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
        try {
            CsvFiles.toCsvLine(product);
        } catch (CsvFormatException e) {
            throw new InvalidProductException(e.getMessage(), e);
        }
    }
}
