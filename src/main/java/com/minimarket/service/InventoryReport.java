package com.minimarket.service;

import com.minimarket.model.Product;
import java.math.BigDecimal;

public final class InventoryReport {
    public static final int LOW_STOCK_THRESHOLD = 10;
    public static final int UNITS_PER_STAR = 5;

    private InventoryReport() {
    }

    public static BigDecimal totalInventoryValue(Product[] items) {
        BigDecimal total = BigDecimal.ZERO;
        for (Product item : items) {
            total = total.add(item.inventoryValue());
        }
        return total;
    }

    public static BigDecimal totalVat(Product[] items, BigDecimal rate) {
        BigDecimal total = BigDecimal.ZERO;
        for (Product item : items) {
            total = total.add(item.vatAmount(rate));
        }
        return total;
    }

    public static BigDecimal totalVat(Product[] items) {
        BigDecimal total = BigDecimal.ZERO;
        for (Product item : items) {
            total = total.add(ProductRules.vatAmount(item));
        }
        return total;
    }

    public static long totalQuantity(Product[] items) {
        long total = 0;
        for (Product item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    public static int lowStockCount(Product[] items) {
        int result = 0;
        for (Product item : items) {
            int quantity = item.getQuantity();
            if (quantity > 0 && quantity < LOW_STOCK_THRESHOLD) {
                result++;
            }
        }
        return result;
    }

    public static String stockBar(int quantity) {
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < quantity / UNITS_PER_STAR; i++) {
            bar.append('*');
        }
        return bar.toString();
    }
}
