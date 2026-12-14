package com.minimarket.repository;

import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProductStore {
    private final Map<String, Product> byCode = new LinkedHashMap<>();

    public boolean add(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Hàng thêm vào không được null");
        }
        if (byCode.containsKey(product.getCode())) {
            return false;
        }
        byCode.put(product.getCode(), product);
        return true;
    }

    public boolean remove(String rawCode) {
        return byCode.remove(ProductCodes.normalize(rawCode)) != null;
    }

    public Product findByCode(String rawCode) {
        return byCode.get(ProductCodes.normalize(rawCode));
    }

    public List<Product> findByName(String keyword) {
        String needle = ProductCodes.normalizeName(keyword).toLowerCase(Locale.ROOT);
        List<Product> matches = new ArrayList<>();
        for (Product product : byCode.values()) {
            if (product.getName().toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(product);
            }
        }
        return matches;
    }

    public int size() {
        return byCode.size();
    }

    public List<Product> getAll() {
        return new ArrayList<>(byCode.values());
    }
}
