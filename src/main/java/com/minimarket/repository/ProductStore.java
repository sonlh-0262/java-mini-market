package com.minimarket.repository;

import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

public class ProductStore {
    public static final int INITIAL_CAPACITY = 4;

    private Product[] items = new Product[INITIAL_CAPACITY];
    private int count;

    public boolean add(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Hàng thêm vào không được null");
        }
        if (indexOf(product.getCode()) >= 0) {
            return false;
        }
        if (count == items.length) {
            items = Arrays.copyOf(items, items.length * 2);
        }
        items[count++] = product;
        return true;
    }

    public boolean remove(String rawCode) {
        int index = indexOf(rawCode);
        if (index < 0) {
            return false;
        }
        System.arraycopy(items, index + 1, items, index, count - index - 1);
        items[--count] = null;
        return true;
    }

    public void sortByCode() {
        Arrays.sort(items, 0, count, Comparator.comparing(Product::getCode));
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

    public int size() {
        return count;
    }

    public int capacity() {
        return items.length;
    }

    public Product[] toArray() {
        return Arrays.copyOf(items, count);
    }
}
