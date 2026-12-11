package com.minimarket.service;

import com.minimarket.model.Product;
import com.minimarket.model.ProductType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class ProductRules {
    public static final String SELLS_WELL = "bán được";
    public static final String HARD_TO_SELL = "khó bán";
    public static final String SLOW_SELLING = "bán chậm";
    public static final String NORMAL = "bình thường";

    private static final BigDecimal FOOD_VAT = new BigDecimal("0.05");
    private static final BigDecimal STANDARD_VAT = new BigDecimal("0.10");

    private ProductRules() {
    }

    public static BigDecimal vatRate(ProductType type) {
        if (type == null) {
            throw new IllegalArgumentException("Loại hàng không được để trống");
        }
        return switch (type) {
            case FOOD -> FOOD_VAT;
            case CROCKERY, ELECTRONICS -> STANDARD_VAT;
        };
    }

    public static BigDecimal vatAmount(Product p) {
        return p.vatAmount(vatRate(p.getType()));
    }

    public static String evaluateSales(Product p, LocalDate today) {
        if (p == null || today == null) {
            throw new IllegalArgumentException("Hàng và ngày đánh giá không được để trống");
        }
        switch (p.getType()) {
            case ELECTRONICS -> {
                if (p.getQuantity() < 3) {
                    return SELLS_WELL;
                }
            }
            case FOOD -> {
                LocalDate expiryDate = p.getExpiryDate();
                if (p.getQuantity() > 0 && expiryDate != null && expiryDate.isBefore(today)) {
                    return HARD_TO_SELL;
                }
            }
            case CROCKERY -> {
                LocalDate importDate = p.getImportDate();
                if (p.getQuantity() > 50 && importDate != null
                        && ChronoUnit.DAYS.between(importDate, today) > 10) {
                    return SLOW_SELLING;
                }
            }
        }
        return NORMAL;
    }
}
