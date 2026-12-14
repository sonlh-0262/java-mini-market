package com.minimarket.service;

import com.minimarket.model.Product;
import com.minimarket.model.Taxable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class InventoryStats {
    private InventoryStats() {
    }

    public static Map<String, BigDecimal> valueByType(List<Product> items) {
        return items.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getClass().getSimpleName(),
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Product::taxableValue, BigDecimal::add)));
    }

    public static Map<String, Long> countBySale(List<Product> items, LocalDate today) {
        return items.stream()
                .collect(Collectors.groupingBy(p -> p.evaluateSale(today), TreeMap::new, Collectors.counting()));
    }

    public static List<Product> top3ByValue(List<Product> items) {
        return items.stream()
                .sorted(Comparator.comparing(Product::taxableValue).reversed())
                .limit(3)
                .toList();
    }

    public static List<String> lines(List<Product> items, LocalDate today) {
        return List.of(
                "Giá trị tồn theo loại: " + plain(valueByType(items)),
                "Số hàng theo mức bán: " + countBySale(items, today),
                "Top 3 giá trị tồn: " + top3ByValue(items).stream()
                        .map(Product::getCode)
                        .collect(Collectors.joining(", ")),
                "Tổng VAT: " + String.format(Locale.ROOT, "%,.0f", Taxable.totalVat(items)));
    }

    private static String plain(Map<String, BigDecimal> values) {
        return values.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue().toPlainString())
                .collect(Collectors.joining(", ", "{", "}"));
    }
}
