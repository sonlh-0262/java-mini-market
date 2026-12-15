package com.minimarket.service;

import com.minimarket.model.Product;
import java.util.Comparator;
import java.util.Locale;

public final class ProductComparators {
    public static final Comparator<Product> BY_CODE = Comparator.comparing(Product::getCode);

    public static final Comparator<Product> BY_NAME = Comparator.comparing(p -> p.getName().toLowerCase(Locale.ROOT));

    public static final Comparator<Product> BY_PRICE = Comparator.comparing(Product::getUnitPrice);

    public static final Comparator<Product> BY_PRICE_DESC = BY_PRICE.reversed();

    public static final Comparator<Product> BY_QUANTITY = Comparator.comparingInt(Product::getQuantity);

    public static final Comparator<Product> BY_PRICE_THEN_CODE = BY_PRICE.thenComparing(Product::getCode);

    public static final Comparator<Product> REPORT = Comparator.comparing((Product p) -> p.getType().name())
            .thenComparing(BY_PRICE.reversed())
            .thenComparing(Product::getCode);

    private ProductComparators() {
    }
}
