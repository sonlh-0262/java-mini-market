package com.minimarket.repository;

import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryProductRepository implements ProductRepository {
    private final Map<String, Product> byCode = new LinkedHashMap<>();

    @Override
    public boolean add(Product product) {
        requireProduct(product);
        if (byCode.containsKey(product.getCode())) {
            return false;
        }
        byCode.put(product.getCode(), product);
        return true;
    }

    @Override
    public Optional<Product> findByCode(String code) {
        return Optional.ofNullable(byCode.get(ProductCodes.normalize(code)));
    }

    @Override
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

    @Override
    public boolean update(Product product) {
        requireProduct(product);
        return byCode.replace(product.getCode(), product) != null;
    }

    @Override
    public boolean deleteByCode(String code) {
        return byCode.remove(ProductCodes.normalize(code)) != null;
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(byCode.values());
    }

    private static void requireProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Hàng không được null");
        }
    }
}
