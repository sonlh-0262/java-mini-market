package com.minimarket.service;

import com.minimarket.model.Product;
import java.time.LocalDate;

public final class ProductRules {
    public static final String SELLS_WELL = Product.SELLS_WELL;
    public static final String HARD_TO_SELL = Product.HARD_TO_SELL;
    public static final String SLOW_SELLING = Product.SLOW_SELLING;
    public static final String NORMAL = Product.NORMAL;

    private ProductRules() {
    }

    public static String evaluateSales(Product p, LocalDate today) {
        if (p == null || today == null) {
            throw new IllegalArgumentException("Hàng và ngày đánh giá không được để trống");
        }
        return p.evaluateSale(today);
    }
}
