package com.minimarket.service;

import com.minimarket.model.Crockery;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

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

    public long daysLeft(Food food) {
        requireProduct(food);
        return ChronoUnit.DAYS.between(today(), food.getExpiryDate());
    }

    public long daysInStock(Crockery crockery) {
        requireProduct(crockery);
        return ChronoUnit.DAYS.between(crockery.getImportDate(), today());
    }

    public String[] lines(List<Product> items) {
        String[] lines = new String[items.size()];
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
        if (item instanceof Food food) {
            long left = daysLeft(food);
            return left < 0 ? "quá hạn " + (-left) + " ngày" : "còn hạn " + left + " ngày";
        }
        if (item instanceof Crockery crockery) {
            return "lưu kho " + daysInStock(crockery) + " ngày";
        }
        return null;
    }

    private static void requireProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Hàng không được để trống");
        }
    }
}
