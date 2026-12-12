package com.minimarket.service;

import com.minimarket.model.Crockery;
import com.minimarket.model.Product;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class ProductRules {
    public static final String SELLS_WELL = "bán được";
    public static final String HARD_TO_SELL = "khó bán";
    public static final String SLOW_SELLING = "bán chậm";
    public static final String NORMAL = "bình thường";

    private ProductRules() {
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
                if (p.getQuantity() > 0 && p.isExpired(today)) {
                    return HARD_TO_SELL;
                }
            }
            case CROCKERY -> {
                LocalDate importDate = ((Crockery) p).getImportDate();
                if (p.getQuantity() > 50 && ChronoUnit.DAYS.between(importDate, today) > 10) {
                    return SLOW_SELLING;
                }
            }
        }
        return NORMAL;
    }
}
