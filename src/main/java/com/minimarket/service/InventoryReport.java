package com.minimarket.service;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductType;
import com.minimarket.model.Taxable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public final class InventoryReport {
    public static final int LOW_STOCK_THRESHOLD = 10;
    public static final int UNITS_PER_STAR = 5;

    private InventoryReport() {
    }

    public static BigDecimal totalInventoryValue(List<Product> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (Product item : items) {
            total = total.add(item.inventoryValue());
        }
        return total;
    }

    public static BigDecimal totalVat(List<Product> items) {
        return Taxable.totalVat(items);
    }

    public static Map<ProductType, BigDecimal> vatByType(List<Product> items) {
        Map<ProductType, BigDecimal> vat = new EnumMap<>(ProductType.class);
        for (ProductType type : ProductType.values()) {
            vat.put(type, BigDecimal.ZERO);
        }
        for (Product item : items) {
            vat.merge(item.getType(), item.vatAmount(), BigDecimal::add);
        }
        return vat;
    }

    public static String[] vatLines(List<Product> items) {
        String[] lines = new String[items.size() + 1];
        for (int i = 0; i < items.size(); i++) {
            Product item = items.get(i);
            lines[i] = item.getCode() + " | " + item.getType() + " | VAT " + percent(item.vatRate())
                    + " | " + money(item.vatAmount());
        }
        lines[items.size()] = "Tổng VAT: " + money(Taxable.totalVat(items));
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

    public static String[] reportLines(List<Product> items, LocalDate today) {
        String[] lines = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            lines[i] = items.get(i).reportLine(today);
        }
        return lines;
    }

    private static String percent(BigDecimal rate) {
        return rate.movePointRight(2).stripTrailingZeros().toPlainString() + "%";
    }

    private static String money(BigDecimal amount) {
        return String.format(Locale.ROOT, "%,.0f", amount);
    }

    public static Map<String, Integer> countByType(List<Product> items) {
        Map<String, Integer> countByType = new TreeMap<>();
        for (Product item : items) {
            String type = item.getClass().getSimpleName();
            countByType.put(type, countByType.getOrDefault(type, 0) + 1);
        }
        return countByType;
    }

    public static long totalQuantity(List<Product> items) {
        long total = 0;
        for (Product item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    public static int lowStockCount(List<Product> items) {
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
