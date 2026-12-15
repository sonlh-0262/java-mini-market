package com.minimarket;

import com.minimarket.exception.MiniMarketException;
import com.minimarket.io.CsvFiles;
import com.minimarket.io.ImportError;
import com.minimarket.io.ImportResult;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.ProductStore;
import com.minimarket.repository.Repository;
import com.minimarket.service.CollectionUtils;
import com.minimarket.service.InventoryReport;
import com.minimarket.service.InventoryStats;
import com.minimarket.service.ProductComparators;
import com.minimarket.service.ProductFilters;
import com.minimarket.service.ProductService;
import com.minimarket.service.StockReport;
import com.minimarket.task.AutoSaver;
import com.minimarket.task.SnapshotWriter;
import com.minimarket.ui.ConsoleMenu;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class Main {
    private static final LocalDate DEMO_TODAY = LocalDate.of(2026, 10, 12);
    private static final Path AUTOSAVE_FILE = Path.of("data/autosave.csv");
    private static final Duration AUTOSAVE_INTERVAL = Duration.ofSeconds(5);
    private static final Duration STOP_TIMEOUT = Duration.ofSeconds(5);

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "";
        switch (mode) {
            case "store-demo" -> runStoreDemo();
            case "collections-demo" -> runCollectionsDemo();
            case "filter-demo" -> runFilterDemo();
            case "lambda-demo" -> runLambdaDemo();
            case "generic-demo" -> runGenericDemo();
            case "stats-demo" -> runStatsDemo();
            case "sort-demo" -> runSortDemo();
            case "report-demo" -> runReportDemo();
            case "inheritance-demo" -> runInheritanceDemo();
            case "interface-demo" -> runInterfaceDemo();
            case "repository-demo" -> runRepositoryDemo();
            case "comparator-demo" -> runComparatorDemo();
            case "csv-debug" -> runCsvDebug(args.length > 1 ? args[1] : "data/products.csv");
            default -> runMenu();
        }
    }

    private static void runMenu() {
        Repository<Product> repo = new InMemoryRepository<>();
        ProductService service = new ProductService(repo);
        try {
            loadInventory(service, AUTOSAVE_FILE, new StockReport(Clock.systemUTC()).today());
        } catch (MiniMarketException e) {
            System.out.println("Không nạp được " + AUTOSAVE_FILE + ": " + e.getMessage());
            System.out.println("Chương trình dừng và không ghi đè file. Hãy sửa hoặc di chuyển file rồi chạy lại.");
            return;
        }
        AutoSaver autoSaver = new AutoSaver(new SnapshotWriter(service), AUTOSAVE_FILE, AUTOSAVE_INTERVAL,
                System.out::println);
        autoSaver.start();
        try {
            new ConsoleMenu(repo, service).run();
        } finally {
            autoSaver.stop(STOP_TIMEOUT);
        }
    }

    private static void runCsvDebug(String file) {
        try {
            ImportResult result = CsvFiles.inspectProducts(Path.of(file), DEMO_TODAY);
            if (result.errors().isEmpty()) {
                System.out.println("Không có dòng lỗi trong " + file);
                return;
            }
            ImportError first = result.errors().get(0);
            System.out.println("Dòng " + first.line() + ": " + first.message());
            first.cause().printStackTrace();
        } catch (MiniMarketException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    static void loadInventory(ProductService service, Path file, LocalDate today) throws MiniMarketException {
        List<Product> items = Files.exists(file) ? CsvFiles.importProducts(file, today) : m2Collections();
        service.replaceAllValidated(items, today);
    }

    private static void runStoreDemo() {
        ProductStore store = new ProductStore();
        addAndReport(store, "F01", "Sữa tươi Vinamilk", 12, "32000");
        addAndReport(store, "C01", "Bát sứ Minh Long", 60, "45000");
        addAndReport(store, "f01", "Sữa chua", 5, "10000");
        printAll(store);
    }

    private static void runCollectionsDemo() {
        ProductStore store = new ProductStore();
        for (Product product : m2Collections()) {
            store.add(product);
        }
        System.out.println(store.remove("F02") ? "Đã xóa F02" : "Không tìm thấy F02");
        addAndReport(store, "E01", "Nồi cơm điện", 1, "1500000");
        printAll(store);
        Product found = store.findByCode("E99");
        System.out.println(found == null ? "Không tìm thấy E99" : found.display());
    }

    private static void runFilterDemo() {
        List<Product> all = m2Collections();
        printCodes("Sắp hết", CollectionUtils.filter(all, ProductFilters.LOW_STOCK));
        printCodes("Hết hạn", CollectionUtils.filter(all, ProductFilters.expired(DEMO_TODAY)));
        printCodes("Điện máy sắp hết",
                CollectionUtils.filter(all, ProductFilters.ELECTRONICS.and(ProductFilters.LOW_STOCK)));
        System.out.println("Số chẵn: " + CollectionUtils.filter(List.of(1, 2, 3, 4), n -> n % 2 == 0));
    }

    private static void runLambdaDemo() {
        List<Product> all = new ArrayList<>(m2Collections());
        all.sort(ProductComparators.BY_CODE);
        printCodes("Theo mã", all);
        all.sort(ProductComparators.BY_PRICE_DESC);
        printCodes("Theo giá giảm dần", all);
        all.sort(ProductComparators.BY_QUANTITY);
        printCodes("Theo số lượng", all);
        all.forEach(p -> System.out.println(p.getCode() + " " + p.getName()));
        for (Map.Entry<String, Integer> entry : InventoryReport.countByType(all).entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }

    private static void runGenericDemo() {
        List<Food> foods = List.of(
            new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                    LocalDate.of(2026, 9, 20), LocalDate.of(2026, 10, 20), "Vinamilk"),
            new Food("F02", "Bánh mì", 5, new BigDecimal("15000"),
                    LocalDate.of(2026, 9, 25), LocalDate.of(2026, 10, 1), "Kinh Đô"));
        Repository<Product> repo = new InMemoryRepository<>();
        System.out.println("addAll vào Repository<Product>: " + repo.addAll(foods));
        Repository<Food> foodRepo = new InMemoryRepository<>();
        System.out.println("addAll vào Repository<Food>: " + foodRepo.addAll(foods));
        printCodes("Thực phẩm sắp hết", foodRepo.findBy(ProductFilters.LOW_STOCK));
    }

    private static void runStatsDemo() {
        for (String line : InventoryStats.lines(m2Collections(), DEMO_TODAY)) {
            System.out.println(line);
        }
    }

    private static void printCodes(String title, List<? extends Product> products) {
        List<String> codes = new ArrayList<>();
        for (Product product : products) {
            codes.add(product.getCode());
        }
        System.out.println(title + ": " + codes);
    }

    private static void runSortDemo() {
        ProductStore store = new ProductStore();
        String[] codes = {"F03", "E02", "C02", "F01", "E01", "C03", "F02", "C01", "E03", "F04"};
        for (String code : codes) {
            addAndReport(store, code, "Hàng " + code, 1, "1000");
        }
        System.out.println("Số hàng: " + store.size());
        System.out.println(store.remove("C03") ? "Đã xóa C03" : "Không tìm thấy C03");
        printAll(store);
        List<Product> sorted = store.getAll();
        sorted.sort(Comparator.comparing(Product::getCode));
        System.out.println("Sau khi sắp xếp theo mã:");
        for (Product product : sorted) {
            System.out.println(product.display());
        }
    }

    private static void runReportDemo() {
        Clock fixed = Clock.fixed(Instant.parse("2026-10-12T00:00:00Z"), StockReport.ZONE);
        StockReport report = new StockReport(fixed);
        List<Product> items = List.of(
            new Crockery("C01", "Bát sứ Minh Long", 60, new BigDecimal("45000"), "Minh Long", LocalDate.of(2026, 9, 1)),
            new Food("F01", "Sữa tươi Vinamilk", 12, new BigDecimal("32000"),
                    LocalDate.of(2026, 9, 5), LocalDate.of(2026, 10, 5), "Vinamilk"),
            new Food("F02", "Bánh mì", 5, new BigDecimal("15000"),
                    LocalDate.of(2026, 10, 10), LocalDate.of(2026, 10, 20), "Kinh Đô"),
            new Electronics("E01", "Nồi cơm điện", 7, new BigDecimal("1500000"), 12, new BigDecimal("0.7"))
        );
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
        for (String line : InventoryReport.vatLines(store.getAll())) {
            System.out.println(line);
        }
        for (String line : InventoryReport.reportLines(store.getAll(), DEMO_TODAY)) {
            System.out.println(line);
        }
        for (Product product : store.getAll()) {
            System.out.println(product + " - " + InventoryReport.describe(product));
        }
        Product sameCode = sample("f01", "Sữa chua", 1, new BigDecimal("10000"));
        System.out.println(sameCode.equals(store.findByCode("F01")));
    }

    private static List<Product> m2Collections() {
        return List.of(
            new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                    LocalDate.of(2026, 9, 20), LocalDate.of(2026, 10, 20), "Vinamilk"),
            new Food("F02", "Bánh mì", 5, new BigDecimal("15000"),
                    LocalDate.of(2026, 9, 25), LocalDate.of(2026, 10, 1), "Kinh Đô"),
            new Crockery("C01", "Bộ chén sứ", 60, new BigDecimal("120000"), "Minh Long", LocalDate.of(2026, 9, 20)),
            new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1500000"), 12, new BigDecimal("0.7")),
            new Electronics("E02", "Quạt điện", 8, new BigDecimal("450000"), 12, new BigDecimal("0.05"))
        );
    }

    private static void runInterfaceDemo() {
        List<Product> products = m2Collections();
        for (String line : InventoryReport.vatLines(products)) {
            System.out.println(line);
        }
        printSaleReport(products, DEMO_TODAY);
        printSaleReport(products, LocalDate.of(2026, 10, 25));
    }

    private static void printSaleReport(List<Product> products, LocalDate today) {
        System.out.println("Mức bán ngày " + today + ":");
        for (Product product : products) {
            System.out.println(product.getCode() + " → " + product.evaluateSale(today));
        }
    }

    private static void runRepositoryDemo() {
        ConsoleMenu menu = new ConsoleMenu(new InMemoryRepository<>());
        String[] codes = {"F01", "F02", "F03", "F04", "C01", "C02", "C03", "C04", "E01", "E02", "E03", "E04"};
        for (String code : codes) {
            menu.addProduct(sample(code, "Hàng " + code, 1, new BigDecimal("1000")));
        }
        menu.printAll();
        menu.addProduct(sample("F01", "Sữa chua", 5, new BigDecimal("10000")));
    }

    private static void runComparatorDemo() {
        List<Product> products = new ArrayList<>(m2Collections());
        products.add(new Food("F03", "Bánh quy", 20, new BigDecimal("30000"),
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 3, 1), "Kinh Đô"));
        products.sort(ProductComparators.REPORT);
        for (Product product : products) {
            System.out.println(product.getType() + " | " + product.getCode() + " | "
                    + product.getUnitPrice().toPlainString());
        }
        System.out.println("TreeSet theo giá: " + treeSetSize(products, ProductComparators.BY_PRICE));
        System.out.println("TreeSet theo giá rồi mã: " + treeSetSize(products, ProductComparators.BY_PRICE_THEN_CODE));
    }

    private static int treeSetSize(List<Product> products, Comparator<Product> comparator) {
        Set<Product> set = new TreeSet<>(comparator);
        set.addAll(products);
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
        for (Product product : store.getAll()) {
            System.out.println(product.display());
        }
    }
}
