package com.minimarket.service;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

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
            total = total.add(item.vatAmount());
        }
        return total;
    }

    public static String[] vatLines(Product[] items) {
        String[] lines = new String[items.length + 1];
        for (int i = 0; i < items.length; i++) {
            Product item = items[i];
            lines[i] = item.getCode() + " | " + item.getType() + " | VAT " + percent(item.vatRate())
                    + " | " + money(item.vatAmount());
        }
        lines[items.length] = "Tổng VAT: " + money(totalVat(items));
        return lines;
    }

    public static String describe(Product p) {
        return switch (p) {
            case Food f -> "Thực phẩm, HSD " + f.getExpiryDate();
            case Crockery c -> "Sành sứ của " + c.getManufacturer();
            case Electronics e when e.getWarrantyMonths() >= 24 -> "Điện máy, bảo hành dài";
            case Electronics e -> "Điện máy";
        };
    }

    public static String[] reportLines(Product[] items, LocalDate today) {
        String[] lines = new String[items.length];
        for (int i = 0; i < items.length; i++) {
            lines[i] = items[i].reportLine(today);
        }
        return lines;
    }

    private static String percent(BigDecimal rate) {
        return rate.movePointRight(2).stripTrailingZeros().toPlainString() + "%";
    }

    private static String money(BigDecimal amount) {
        return String.format(Locale.ROOT, "%,.0f", amount);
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
