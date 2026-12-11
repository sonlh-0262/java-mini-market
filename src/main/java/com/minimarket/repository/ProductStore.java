package com.minimarket.repository;

import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import java.util.Arrays;
import java.util.Locale;

public class ProductStore {
    public static final int CAPACITY = 100;

    private final Product[] items = new Product[CAPACITY];
    private int count;

    public boolean add(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Hàng thêm vào không được null");
        }
        if (isFull() || indexOf(product.getCode()) >= 0) {
            return false;
        }
        items[count++] = product;
        return true;
    }

    public int indexOf(String rawCode) {
        String code = ProductCodes.normalize(rawCode);
        for (int i = 0; i < count; i++) {
            if (items[i].getCode().equals(code)) {
                return i;
            }
        }
        return -1;
    }

    public Product findByCode(String rawCode) {
        int index = indexOf(rawCode);
        return index < 0 ? null : items[index];
    }

    public Product[] findByName(String keyword) {
        String needle = ProductCodes.normalizeName(keyword).toLowerCase(Locale.ROOT);
        Product[] matches = new Product[count];
        int found = 0;
        for (int i = 0; i < count; i++) {
            if (items[i].getName().toLowerCase(Locale.ROOT).contains(needle)) {
                matches[found++] = items[i];
            }
        }
        return Arrays.copyOf(matches, found);
    }

    public boolean isFull() {
        return count == CAPACITY;
    }

    public int size() {
        return count;
    }

    public Product[] toArray() {
        return Arrays.copyOf(items, count);
    }
}
