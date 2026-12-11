package com.minimarket.service;

import com.minimarket.model.Product;
import java.math.BigDecimal;

public final class InventoryReport {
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
}
