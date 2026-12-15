package com.minimarket.service;

import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductType;
import java.time.LocalDate;
import java.util.function.Predicate;

public final class ProductFilters {
    public static final int EXPIRING_DAYS = 7;

    public static final Predicate<Product> LOW_STOCK =
            p -> p.getQuantity() > 0 && p.getQuantity() < InventoryReport.LOW_STOCK_THRESHOLD;

    public static final Predicate<Product> ELECTRONICS = p -> p instanceof Electronics;

    private ProductFilters() {
    }

    public static Predicate<Product> expired(LocalDate today) {
        return p -> p.isExpired(today);
    }

    public static Predicate<Product> expiringWithinSevenDays(LocalDate today) {
        LocalDate last = today.plusDays(EXPIRING_DAYS);
        return p -> p instanceof Food food
                && !food.getExpiryDate().isBefore(today)
                && !food.getExpiryDate().isAfter(last);
    }

    public static Predicate<Product> ofType(ProductType type) {
        return p -> p.getType() == type;
    }
}
