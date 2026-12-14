package com.minimarket.ui;

import com.minimarket.exception.DuplicateCodeException;
import com.minimarket.exception.InvalidProductException;
import com.minimarket.exception.MiniMarketException;
import com.minimarket.io.CsvFiles;
import com.minimarket.io.ImportError;
import com.minimarket.io.ImportResult;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import com.minimarket.model.ProductType;
import com.minimarket.repository.Repository;
import com.minimarket.service.CollectionUtils;
import com.minimarket.service.InventoryReport;
import com.minimarket.service.InventoryStats;
import com.minimarket.service.ProductFilters;
import com.minimarket.service.ProductService;
import com.minimarket.service.StockReport;
import com.minimarket.task.ReportExporter;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.Predicate;

public class ConsoleMenu {
    static final DateTimeFormatter CONSOLE_DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final String DEFAULT_CSV = "data/products.csv";
    private static final Path REPORT_DIR = Path.of("out");
    private static final String TABLE_ROW = "%-4s %-25s %10s %12s%n";

    private final Repository<Product> repo;
    private final ProductService productService;
    private final ReportExporter reportExporter;
    private final Scanner sc = new Scanner(System.in);
    private final StockReport stockReport = new StockReport(Clock.systemUTC());

    public ConsoleMenu(Repository<Product> repo) {
        this(repo, new ProductService(repo));
    }

    public ConsoleMenu(Repository<Product> repo, ProductService productService) {
        if (repo == null || productService == null) {
            throw new IllegalArgumentException("Kho lưu trữ không được để trống");
        }
        this.repo = repo;
        this.productService = productService;
        this.reportExporter = new ReportExporter(productService);
    }

    public void run() {
        int choice = -1;
        do {
            printMenu();
            try {
                choice = readInt("Chọn: ");
                handle(choice);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Lỗi: " + e.getMessage());
            } catch (NoSuchElementException e) {
                System.out.println("Tạm biệt!");
                return;
            }
        } while (choice != 0);
    }

    private void printMenu() {
        System.out.println("""

                ===== JAVA MINI MARKET =====
                1. Xem danh sách
                2. Thêm hàng
                3. Tìm theo mã
                4. Báo cáo tồn kho
                5. Báo cáo VAT
                6. Báo cáo mức bán
                7. Tìm theo tên
                8. Báo cáo hạn dùng và lưu kho
                9. Lọc hàng
                10. Thống kê
                11. Cập nhật tồn kho
                12. Xuất CSV
                13. Nhập CSV (thay thế toàn bộ kho)
                14. Xuất 3 báo cáo song song
                0. Thoát""");
    }

    private void handle(int choice) {
        switch (choice) {
            case 1:
                printAll();
                break;
            case 2:
                addProduct();
                break;
            case 3:
                findProduct();
                break;
            case 4:
                printReport();
                break;
            case 5:
                printVatReport();
                break;
            case 6:
                printSalesRatings();
                break;
            case 7:
                findByName();
                break;
            case 8:
                printStockReport();
                break;
            case 9:
                filterProducts();
                break;
            case 10:
                printStats();
                break;
            case 11:
                updateQuantity();
                break;
            case 12:
                exportCsv();
                break;
            case 13:
                importCsv();
                break;
            case 14:
                exportReports();
                break;
            case 0:
                System.out.println("Tạm biệt!");
                break;
            default:
                System.out.println("Lựa chọn không hợp lệ");
        }
    }

    public void printAll() {
        List<Product> items = repo.findAll();
        if (items.isEmpty()) {
            System.out.println("Kho chưa có hàng");
            return;
        }
        LocalDate today = today();
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + describe(items.get(i), today));
        }
    }

    private void addProduct() {
        try {
            addProduct(readProduct());
        } catch (MiniMarketException | IllegalArgumentException e) {
            System.out.println("Dữ liệu không hợp lệ: " + e.getMessage());
        }
    }

    public void addProduct(Product product) {
        try {
            productService.add(product, today());
            System.out.println("Đã thêm " + product.getCode());
        } catch (DuplicateCodeException e) {
            System.out.println("Lỗi: " + e.getMessage() + ". Vui lòng nhập mã khác.");
        } catch (MiniMarketException e) {
            System.out.println("Dữ liệu không hợp lệ: " + e.getMessage());
        }
    }

    private Product readProduct() throws InvalidProductException {
        String code = ProductCodes.normalize(readLine("Mã hàng: "));
        String name = readLine("Tên hàng: ");
        int quantity = readInt("Số lượng: ");
        BigDecimal unitPrice = readDecimal("Đơn giá: ");
        return createProduct(code, name, quantity, unitPrice);
    }

    private Product createProduct(String code, String name, int quantity, BigDecimal unitPrice)
            throws InvalidProductException {
        ProductType type = ProductCodes.typeOf(code);
        try {
            return switch (type) {
                case FOOD -> new Food(code, name, quantity, unitPrice,
                        readDate("Ngày sản xuất (dd/MM/yyyy): "), readDate("Hạn dùng (dd/MM/yyyy): "),
                        readLine("Nhà cung cấp: "));
                case CROCKERY -> new Crockery(code, name, quantity, unitPrice,
                        readLine("Nhà sản xuất: "), readDate("Ngày nhập kho (dd/MM/yyyy): "));
                case ELECTRONICS -> new Electronics(code, name, quantity, unitPrice,
                        readInt("Bảo hành (tháng): "), readDecimal("Công suất (kW): "));
            };
        } catch (IllegalArgumentException e) {
            throw new InvalidProductException("Dữ liệu " + typeName(type) + " không hợp lệ: " + e.getMessage(), e);
        }
    }

    private static String typeName(ProductType type) {
        return switch (type) {
            case FOOD -> "thực phẩm";
            case CROCKERY -> "sành sứ";
            case ELECTRONICS -> "điện máy";
        };
    }

    private void updateQuantity() {
        try {
            String code = readLine("Mã hàng: ");
            int delta = readInt("Số lượng thay đổi (+ nhập, - xuất): ");
            Product product = productService.updateQuantity(code, delta);
            System.out.println("Đã cập nhật " + product.getCode() + ": tồn " + product.getQuantity());
        } catch (MiniMarketException e) {
            System.out.println("Lỗi: " + e.getMessage());
        } finally {
            System.out.println("[menu] hoàn tất thao tác cập nhật");
        }
    }

    private void exportCsv() {
        Path file = readCsvPath();
        try {
            List<Product> items = repo.findAll();
            CsvFiles.exportProducts(file, items);
            System.out.println("Đã xuất " + items.size() + " hàng ra " + file);
        } catch (MiniMarketException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void importCsv() {
        System.out.println("Nhập CSV sẽ THAY THẾ toàn bộ kho hiện tại");
        Path file = readCsvPath();
        try {
            ImportResult result = CsvFiles.inspectProducts(file, today());
            for (ImportError error : result.errors()) {
                System.out.println("Dòng " + error.line() + ": " + error.message());
            }
            int count = result.accepted().size();
            String answer = readLine("Thay toàn bộ kho bằng " + count + " hàng hợp lệ? (c/k): ");
            if (!answer.strip().equalsIgnoreCase("c")) {
                System.out.println("Đã hủy, kho giữ nguyên");
                return;
            }
            productService.replaceAllValidated(result.accepted(), today());
            System.out.println("Đã nhập " + count + " hàng");
        } catch (MiniMarketException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void exportReports() {
        try {
            for (Future<Path> report : reportExporter.exportAll(REPORT_DIR, today())) {
                try {
                    System.out.println("Đã xuất: " + report.get());
                } catch (ExecutionException e) {
                    System.out.println("Lỗi xuất báo cáo: " + e.getCause().getMessage());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Bị ngắt khi xuất báo cáo");
        }
    }

    private Path readCsvPath() {
        String input = readLine("File CSV (Enter = " + DEFAULT_CSV + "): ").strip();
        return Path.of(input.isEmpty() ? DEFAULT_CSV : input);
    }

    private void findProduct() {
        String code = ProductCodes.normalize(readLine("Mã cần tìm: "));
        repo.findByCode(code).ifPresentOrElse(
                product -> System.out.println(describe(product, today())),
                () -> System.out.println("Không tìm thấy hàng " + code));
    }

    private void findByName() {
        String keyword = readLine("Tên cần tìm: ");
        String needle = ProductCodes.normalizeName(keyword).toLowerCase(Locale.ROOT);
        List<Product> matches = repo.findBy(p -> p.getName().toLowerCase(Locale.ROOT).contains(needle));
        if (matches.isEmpty()) {
            System.out.println("Không tìm thấy hàng có tên chứa '" + keyword.strip() + "'");
            return;
        }
        System.out.print(productTable(matches));
    }

    private String productTable(List<Product> items) {
        StringBuilder table = new StringBuilder();
        table.append(String.format(Locale.ROOT, TABLE_ROW, "MÃ", "TÊN HÀNG", "SỐ LƯỢNG", "ĐƠN GIÁ"));
        for (Product item : items) {
            table.append(String.format(Locale.ROOT, TABLE_ROW, item.getCode(), item.getName(),
                    item.getQuantity(), item.getUnitPrice().toPlainString()));
        }
        return table.toString();
    }

    private String describe(Product product, LocalDate today) {
        StringBuilder line = new StringBuilder(product.display());
        if (product instanceof Food food) {
            appendDate(line, "NSX", food.getManufactureDate());
            appendDate(line, "HSD", food.getExpiryDate());
        }
        if (product instanceof Crockery crockery) {
            appendDate(line, "Nhập kho", crockery.getImportDate());
        }
        if (product.isExpired(today)) {
            line.append(" [HẾT HẠN]");
        }
        return line.toString();
    }

    private void appendDate(StringBuilder line, String label, LocalDate date) {
        line.append(" | ").append(label).append(": ").append(date.format(CONSOLE_DATE));
    }

    private void printReport() {
        List<Product> items = repo.findAll();
        System.out.println("Hàng còn tồn:");
        for (Product item : items) {
            if (item.getQuantity() == 0) {
                continue;
            }
            System.out.println("- " + item.display());
        }
        System.out.println("Tổng số lượng: " + InventoryReport.totalQuantity(items));
        System.out.println("Tổng giá trị: " + InventoryReport.totalInventoryValue(items).toPlainString());
        System.out.println("Sắp hết hàng: " + InventoryReport.lowStockCount(items));
        System.out.println("Biểu đồ tồn kho (* = " + InventoryReport.UNITS_PER_STAR + " đơn vị):");
        for (Product item : items) {
            if (item.getQuantity() == 0) {
                continue;
            }
            System.out.println(item.getCode() + " " + InventoryReport.stockBar(item.getQuantity()));
        }
    }

    private void printVatReport() {
        for (String line : InventoryReport.vatLines(repo.findAll())) {
            System.out.println(line);
        }
    }

    private void printSalesRatings() {
        LocalDate today = today();
        System.out.println("Mức bán ngày " + today.format(CONSOLE_DATE) + ":");
        for (Product product : repo.findAll()) {
            System.out.println(product.getCode() + " | " + product.getName() + " | "
                    + product.evaluateSale(today));
        }
    }

    private void filterProducts() {
        System.out.println("""
                1. Sắp hết
                2. Hết hạn
                3. Điện máy sắp hết""");
        Predicate<Product> condition = switch (readInt("Chọn bộ lọc: ")) {
            case 1 -> ProductFilters.LOW_STOCK;
            case 2 -> ProductFilters.expired(today());
            case 3 -> ProductFilters.ELECTRONICS.and(ProductFilters.LOW_STOCK);
            default -> throw new IllegalArgumentException("Bộ lọc không hợp lệ");
        };
        List<Product> matches = CollectionUtils.filter(repo.findAll(), condition);
        if (matches.isEmpty()) {
            System.out.println("Không có hàng phù hợp");
            return;
        }
        System.out.print(productTable(matches));
    }

    private void printStats() {
        for (String line : InventoryStats.lines(repo.findAll(), today())) {
            System.out.println(line);
        }
    }

    private void printStockReport() {
        System.out.println(stockReport.title());
        for (String line : stockReport.lines(repo.findAll())) {
            System.out.println(line);
        }
    }

    private LocalDate today() {
        return stockReport.today();
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }

    private int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt).strip();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("'" + input + "' không phải số nguyên");
            }
        }
    }

    private BigDecimal readDecimal(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return new BigDecimal(input.strip());
            } catch (NumberFormatException e) {
                System.out.println("'" + input + "' không phải số hợp lệ");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            String input = readLine(prompt).strip();
            try {
                return LocalDate.parse(input, CONSOLE_DATE);
            } catch (DateTimeParseException e) {
                System.out.println("Ngày không hợp lệ: " + input);
            }
        }
    }
}
