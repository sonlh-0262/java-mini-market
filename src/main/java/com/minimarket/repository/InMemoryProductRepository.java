package com.minimarket.repository;

import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public class InMemoryProductRepository implements ProductRepository {
    private Product[] items = new Product[10];
    private int size;

    @Override
    public boolean add(Product product) {
        requireProduct(product);
        if (indexOf(product.getCode()) >= 0) {
            return false;
        }
        if (size == items.length) {
            items = Arrays.copyOf(items, size * 2);
        }
        items[size++] = product;
        return true;
    }

    @Override
    public Optional<Product> findByCode(String code) {
        int index = indexOf(code);
        return index < 0 ? Optional.empty() : Optional.of(items[index]);
    }

    @Override
    public Product[] findByName(String keyword) {
        String needle = ProductCodes.normalizeName(keyword).toLowerCase(Locale.ROOT);
        Product[] matches = new Product[size];
        int found = 0;
        for (int i = 0; i < size; i++) {
            if (items[i].getName().toLowerCase(Locale.ROOT).contains(needle)) {
                matches[found++] = items[i];
            }
        }
        return Arrays.copyOf(matches, found);
    }

    @Override
    public boolean update(Product product) {
        requireProduct(product);
        int index = indexOf(product.getCode());
        if (index < 0) {
            return false;
        }
        items[index] = product;
        return true;
    }

    @Override
    public boolean deleteByCode(String code) {
        int index = indexOf(code);
        if (index < 0) {
            return false;
        }
        System.arraycopy(items, index + 1, items, index, size - index - 1);
        items[--size] = null;
        return true;
    }

    @Override
    public Product[] findAll() {
        return Arrays.copyOf(items, size);
    }

    private int indexOf(String rawCode) {
        String code = ProductCodes.normalize(rawCode);
        for (int i = 0; i < size; i++) {
            if (items[i].getCode().equals(code)) {
                return i;
            }
        }
        return -1;
    }

    private static void requireProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Hàng không được null");
        }
    }
}
