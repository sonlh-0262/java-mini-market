package com.minimarket.service;

import com.minimarket.model.Product;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;

public class StockReport {
    public static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter TITLE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm XXX");

    private final Clock clock;

    public StockReport(Clock clock) {
        if (clock == null) {
            throw new IllegalArgumentException("Đồng hồ không được để trống");
        }
        this.clock = clock;
    }

    public ZonedDateTime now() {
        return ZonedDateTime.ofInstant(clock.instant(), ZONE);
    }

    public LocalDate today() {
        return now().toLocalDate();
    }

    public String title() {
        return "BÁO CÁO HẠN DÙNG VÀ LƯU KHO - " + now().format(TITLE_TIME);
    }

    public long daysLeft(Product product) {
        LocalDate expiryDate = requireProduct(product).getExpiryDate();
        if (expiryDate == null) {
            throw new IllegalArgumentException("Hàng " + product.getCode() + " không có hạn dùng");
        }
        return ChronoUnit.DAYS.between(today(), expiryDate);
    }

    public long daysInStock(Product product) {
        LocalDate importDate = requireProduct(product).getImportDate();
        if (importDate == null) {
            throw new IllegalArgumentException("Hàng " + product.getCode() + " không có ngày nhập kho");
        }
        return ChronoUnit.DAYS.between(importDate, today());
    }

    public String[] lines(Product[] items) {
        String[] lines = new String[items.length];
        int found = 0;
        for (Product item : items) {
            String status = status(item);
            if (status != null) {
                lines[found++] = item.getCode() + " | " + item.getName() + " | " + status;
            }
        }
        return Arrays.copyOf(lines, found);
    }

    private String status(Product item) {
        if (item.getExpiryDate() != null) {
            long left = daysLeft(item);
            return left < 0 ? "quá hạn " + (-left) + " ngày" : "còn hạn " + left + " ngày";
        }
        if (item.getImportDate() != null) {
            return "lưu kho " + daysInStock(item) + " ngày";
        }
        return null;
    }

    private static Product requireProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Hàng không được để trống");
        }
        return product;
    }
}
