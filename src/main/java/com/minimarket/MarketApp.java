package com.minimarket;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import com.minimarket.model.ProductType;
import com.minimarket.model.SaleEvaluable;
import com.minimarket.repository.ProductStore;
import com.minimarket.service.InventoryReport;
import com.minimarket.service.StockReport;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class MarketApp {
    static final DateTimeFormatter CONSOLE_DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final String TABLE_ROW = "%-4s %-25s %10s %12s%n";

    private final ProductStore store = new ProductStore();
    private final Scanner sc = new Scanner(System.in);
    private final StockReport stockReport = new StockReport(Clock.systemUTC());

    public MarketApp() {
        store.add(new Food("F01", "Sữa tươi Vinamilk", 20, new BigDecimal("32000"),
                LocalDate.of(2026, 7, 15), LocalDate.of(2027, 1, 15), "Vinamilk"));
        store.add(new Crockery("C01", "Bát sứ Minh Long", 0, new BigDecimal("45000"),
                "Minh Long", LocalDate.of(2026, 10, 1)));
        store.add(new Electronics("E01", "Nồi cơm điện", 7, new BigDecimal("1500000"), 12, new BigDecimal("0.7")));
    }

    public void run() {
        int choice = -1;
        do {
            printMenu();
            try {
                choice = readInt("Chọn: ", Integer.MIN_VALUE, Integer.MAX_VALUE);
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
            case 0:
                System.out.println("Tạm biệt!");
                break;
            default:
                System.out.println("Lựa chọn không hợp lệ");
        }
    }

    private void printAll() {
        Product[] items = store.toArray();
        if (items.length == 0) {
            System.out.println("Kho chưa có hàng");
            return;
        }
        LocalDate today = today();
        for (int i = 0; i < items.length; i++) {
            System.out.println((i + 1) + ". " + describe(items[i], today));
        }
    }

    private void addProduct() {
        String rawCode = readLine("Mã hàng: ");
        String code = ProductCodes.normalize(rawCode);
        if (store.indexOf(code) >= 0) {
            System.out.println("Mã đã tồn tại: " + rawCode.strip());
            return;
        }
        String name = readLine("Tên hàng: ");
        int quantity = readInt("Số lượng: ", 0, Integer.MAX_VALUE);
        BigDecimal unitPrice = readDecimal("Đơn giá: ");
        Product product = createProduct(code, name, quantity, unitPrice);
        if (product instanceof Crockery crockery) {
            crockery.validateImportDate(today());
        }
        if (store.add(product)) {
            System.out.println("Đã thêm " + code);
        } else {
            System.out.println("Mã đã tồn tại: " + code);
        }
    }

    private Product createProduct(String code, String name, int quantity, BigDecimal unitPrice) {
        ProductType type = ProductCodes.typeOf(code);
        return switch (type) {
            case FOOD -> new Food(code, name, quantity, unitPrice,
                    readDate("Ngày sản xuất (dd/MM/yyyy): "), readDate("Hạn dùng (dd/MM/yyyy): "),
                    readLine("Nhà cung cấp: "));
            case CROCKERY -> new Crockery(code, name, quantity, unitPrice,
                    readLine("Nhà sản xuất: "), readDate("Ngày nhập kho (dd/MM/yyyy): "));
            case ELECTRONICS -> new Electronics(code, name, quantity, unitPrice,
                    readInt("Bảo hành (tháng): ", 0, Integer.MAX_VALUE), readDecimal("Công suất (kW): "));
        };
    }

    private void findProduct() {
        String code = ProductCodes.normalize(readLine("Mã cần tìm: "));
        Product product = store.findByCode(code);
        if (product == null) {
            System.out.println("Không tìm thấy hàng " + code);
            return;
        }
        System.out.println(describe(product, today()));
    }

    private void findByName() {
        String keyword = readLine("Tên cần tìm: ");
        Product[] matches = store.findByName(keyword);
        if (matches.length == 0) {
            System.out.println("Không tìm thấy hàng có tên chứa '" + keyword.strip() + "'");
            return;
        }
        System.out.print(productTable(matches));
    }

    private String productTable(Product[] items) {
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
        Product[] items = store.toArray();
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
        for (String line : InventoryReport.vatLines(store.toArray())) {
            System.out.println(line);
        }
    }

    private void printSalesRatings() {
        LocalDate today = today();
        Product[] products = store.toArray();
        SaleEvaluable[] items = products;
        System.out.println("Mức bán ngày " + today.format(CONSOLE_DATE) + ":");
        for (int i = 0; i < items.length; i++) {
            System.out.println(products[i].getCode() + " | " + products[i].getName() + " | "
                    + items[i].evaluateSale(today));
        }
    }

    private void printStockReport() {
        System.out.println(stockReport.title());
        for (String line : stockReport.lines(store.toArray())) {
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

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (sc.hasNextInt()) {
                int value = sc.nextInt();
                sc.nextLine();
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Vui lòng nhập số từ " + min + " đến " + max);
            } else {
                String wrong = sc.nextLine();
                System.out.println("'" + wrong + "' không phải số nguyên");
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
