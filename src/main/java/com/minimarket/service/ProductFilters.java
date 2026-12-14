package com.minimarket.service;

import com.minimarket.model.Electronics;
import com.minimarket.model.Product;
import java.time.LocalDate;
import java.util.function.Predicate;

public final class ProductFilters {
    public static final Predicate<Product> LOW_STOCK =
            p -> p.getQuantity() > 0 && p.getQuantity() < InventoryReport.LOW_STOCK_THRESHOLD;

    public static final Predicate<Product> ELECTRONICS = p -> p instanceof Electronics;

    private ProductFilters() {
    }

    public static Predicate<Product> expired(LocalDate today) {
        return p -> p.isExpired(today);
    }
}
