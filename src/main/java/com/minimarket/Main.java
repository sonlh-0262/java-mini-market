package com.minimarket;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import com.minimarket.model.SaleEvaluable;
import com.minimarket.repository.InMemoryProductRepository;
import com.minimarket.repository.ProductRepository;
import com.minimarket.repository.ProductStore;
import com.minimarket.service.InventoryReport;
import com.minimarket.service.ProductComparators;
import com.minimarket.service.StockReport;
import com.minimarket.ui.ConsoleMenu;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

public class Main {
    private static final LocalDate DEMO_TODAY = LocalDate.of(2026, 10, 12);

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "";
        switch (mode) {
            case "store-demo" -> runStoreDemo();
            case "sort-demo" -> runSortDemo();
            case "report-demo" -> runReportDemo();
            case "inheritance-demo" -> runInheritanceDemo();
            case "interface-demo" -> runInterfaceDemo();
            case "repository-demo" -> runRepositoryDemo();
            case "comparator-demo" -> runComparatorDemo();
            default -> new ConsoleMenu(seededRepository()).run();
        }
    }

    private static ProductRepository seededRepository() {
        ProductRepository repo = new InMemoryProductRepository();
        repo.add(new Food("F01", "Sữa tươi Vinamilk", 20, new BigDecimal("32000"),
                LocalDate.of(2026, 7, 15), LocalDate.of(2027, 1, 15), "Vinamilk"));
        repo.add(new Crockery("C01", "Bát sứ Minh Long", 0, new BigDecimal("45000"),
                "Minh Long", LocalDate.of(2026, 10, 1)));
        repo.add(new Electronics("E01", "Nồi cơm điện", 7, new BigDecimal("1500000"), 12, new BigDecimal("0.7")));
        return repo;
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
            new Crockery("C01", "Bát sứ Minh Long", 60, new BigDecimal("45000"), "Minh Long", LocalDate.of(2026, 9, 1)),
            new Food("F01", "Sữa tươi Vinamilk", 12, new BigDecimal("32000"),
                    LocalDate.of(2026, 9, 5), LocalDate.of(2026, 10, 5), "Vinamilk"),
            new Food("F02", "Bánh mì", 5, new BigDecimal("15000"),
                    LocalDate.of(2026, 10, 10), LocalDate.of(2026, 10, 20), "Kinh Đô"),
            new Electronics("E01", "Nồi cơm điện", 7, new BigDecimal("1500000"), 12, new BigDecimal("0.7"))
        };
        System.out.println(report.title());
        for (String line : report.lines(items)) {
            System.out.println(line);
        }
    }

    private static void runInheritanceDemo() {
        ProductStore store = new ProductStore();
        Crockery bowl = new Crockery("C01", "Bát sứ Minh Long", 60, new BigDecimal("45000"),
                "Minh Long", LocalDate.of(2026, 9, 1));
        bowl.validateImportDate(DEMO_TODAY);
        store.add(new Food("F01", "Sữa tươi Vinamilk", 12, new BigDecimal("32000"),
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 5), "Vinamilk"));
        store.add(bowl);
        store.add(new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1290000"), 12, new BigDecimal("0.7")));
        try {
            store.add(new Electronics("E02", "Quạt điện", 1, new BigDecimal("500000"), -1, new BigDecimal("0.05")));
        } catch (IllegalArgumentException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
        printAll(store);
        for (String line : InventoryReport.vatLines(store.toArray())) {
            System.out.println(line);
        }
        for (String line : InventoryReport.reportLines(store.toArray(), DEMO_TODAY)) {
            System.out.println(line);
        }
        for (Product product : store.toArray()) {
            System.out.println(product + " - " + InventoryReport.describe(product));
        }
        Product sameCode = sample("f01", "Sữa chua", 1, new BigDecimal("10000"));
        System.out.println(sameCode.equals(store.findByCode("F01")));
    }

    private static Product[] m2Collections() {
        return new Product[] {
            new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                    LocalDate.of(2026, 9, 20), LocalDate.of(2026, 10, 20), "Vinamilk"),
            new Food("F02", "Bánh mì", 5, new BigDecimal("15000"),
                    LocalDate.of(2026, 9, 25), LocalDate.of(2026, 10, 1), "Kinh Đô"),
            new Crockery("C01", "Bộ chén sứ", 60, new BigDecimal("120000"), "Minh Long", LocalDate.of(2026, 9, 20)),
            new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1500000"), 12, new BigDecimal("0.7")),
            new Electronics("E02", "Quạt điện", 8, new BigDecimal("450000"), 12, new BigDecimal("0.05"))
        };
    }

    private static void runInterfaceDemo() {
        Product[] products = m2Collections();
        for (String line : InventoryReport.vatLines(products)) {
            System.out.println(line);
        }
        printSaleReport(products, DEMO_TODAY);
        printSaleReport(products, LocalDate.of(2026, 10, 25));
    }

    private static void printSaleReport(Product[] products, LocalDate today) {
        SaleEvaluable[] items = products;
        System.out.println("Mức bán ngày " + today + ":");
        for (int i = 0; i < items.length; i++) {
            System.out.println(products[i].getCode() + " → " + items[i].evaluateSale(today));
        }
    }

    private static void runRepositoryDemo() {
        ConsoleMenu menu = new ConsoleMenu(new InMemoryProductRepository());
        String[] codes = {"F01", "F02", "F03", "F04", "C01", "C02", "C03", "C04", "E01", "E02", "E03", "E04"};
        for (String code : codes) {
            menu.addProduct(sample(code, "Hàng " + code, 1, new BigDecimal("1000")));
        }
        menu.printAll();
        menu.addProduct(sample("F01", "Sữa chua", 5, new BigDecimal("10000")));
    }

    private static void runComparatorDemo() {
        Product[] products = Arrays.copyOf(m2Collections(), 6);
        products[5] = new Food("F03", "Bánh quy", 20, new BigDecimal("30000"),
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 3, 1), "Kinh Đô");
        Arrays.sort(products, ProductComparators.REPORT);
        for (Product product : products) {
            System.out.println(product.getType() + " | " + product.getCode() + " | "
                    + product.getUnitPrice().toPlainString());
        }
        System.out.println("TreeSet theo giá: " + treeSetSize(products, ProductComparators.BY_PRICE));
        System.out.println("TreeSet theo giá rồi mã: " + treeSetSize(products, ProductComparators.BY_PRICE_THEN_CODE));
    }

    private static int treeSetSize(Product[] products, Comparator<Product> comparator) {
        Set<Product> set = new TreeSet<>(comparator);
        set.addAll(Arrays.asList(products));
        return set.size();
    }

    private static void addAndReport(ProductStore store, String rawCode, String name, int quantity, String unitPrice) {
        Product product = sample(rawCode, name, quantity, new BigDecimal(unitPrice));
        if (store.add(product)) {
            System.out.println("Đã thêm " + product.getCode());
        } else {
            System.out.println("Mã đã tồn tại: " + rawCode);
        }
    }

    private static Product sample(String code, String name, int quantity, BigDecimal unitPrice) {
        return switch (ProductCodes.typeOf(code)) {
            case FOOD -> new Food(code, name, quantity, unitPrice, DEMO_TODAY, DEMO_TODAY.plusMonths(3), "Nhà cung cấp mẫu");
            case CROCKERY -> new Crockery(code, name, quantity, unitPrice, "Nhà sản xuất mẫu", DEMO_TODAY);
            case ELECTRONICS -> new Electronics(code, name, quantity, unitPrice, 12, BigDecimal.ONE);
        };
    }

    private static void printAll(ProductStore store) {
        for (Product product : store.toArray()) {
            System.out.println(product.display());
        }
    }
}
