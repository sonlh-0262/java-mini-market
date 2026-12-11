package com.minimarket;

import com.minimarket.model.Product;
import com.minimarket.repository.ProductStore;
import com.minimarket.service.StockReport;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "";
        switch (mode) {
            case "store-demo" -> runStoreDemo();
            case "sort-demo" -> runSortDemo();
            case "report-demo" -> runReportDemo();
            default -> new MarketApp().run();
        }
    }

    private static void runStoreDemo() {
        ProductStore store = new ProductStore();
        addAndReport(store, "F01", "Sữa tươi Vinamilk", 12, "32000");
        addAndReport(store, "C01", "Bát sứ Minh Long", 60, "45000");
        addAndReport(store, "f01", "Sữa chua", 5, "10000");
        printAll(store);
    }

    private static void runSortDemo() {
        ProductStore store = new ProductStore();
        String[] codes = {"F03", "E02", "C02", "F01", "E01", "C03", "F02", "C01", "E03", "F04"};
        for (String code : codes) {
            addAndReport(store, code, "Hàng " + code, 1, "1000");
        }
        System.out.println("Số hàng: " + store.size() + ", sức chứa: " + store.capacity());
        System.out.println(store.remove("C03") ? "Đã xóa C03" : "Không tìm thấy C03");
        printAll(store);
        store.sortByCode();
        System.out.println("Sau khi sắp xếp theo mã:");
        printAll(store);
    }

    private static void runReportDemo() {
        Clock fixed = Clock.fixed(Instant.parse("2026-10-12T00:00:00Z"), StockReport.ZONE);
        StockReport report = new StockReport(fixed);
        Product[] items = {
            Product.crockery("C01", "Bát sứ Minh Long", 60, new BigDecimal("45000"), LocalDate.of(2026, 9, 1)),
            Product.food("F01", "Sữa tươi Vinamilk", 12, new BigDecimal("32000"),
                    LocalDate.of(2026, 9, 5), LocalDate.of(2026, 10, 5)),
            Product.food("F02", "Bánh mì", 5, new BigDecimal("15000"),
                    LocalDate.of(2026, 10, 10), LocalDate.of(2026, 10, 20)),
            Product.electronics("E01", "Nồi cơm điện", 7, new BigDecimal("1500000"))
        };
        System.out.println(report.title());
        for (String line : report.lines(items)) {
            System.out.println(line);
        }
    }

    private static void addAndReport(ProductStore store, String rawCode, String name, int quantity, String unitPrice) {
        Product product = new Product(rawCode, name, quantity, new BigDecimal(unitPrice));
        if (store.add(product)) {
            System.out.println("Đã thêm " + product.getCode());
        } else {
            System.out.println("Mã đã tồn tại: " + rawCode);
        }
    }

    private static void printAll(ProductStore store) {
        for (Product product : store.toArray()) {
            System.out.println(product);
        }
    }
}
