package com.minimarket;

import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import com.minimarket.model.ProductType;
import com.minimarket.repository.ProductStore;
import com.minimarket.service.InventoryReport;
import com.minimarket.service.ProductRules;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class MarketApp {
    private final ProductStore store = new ProductStore();
    private final Scanner sc = new Scanner(System.in);

    public MarketApp() {
        store.add(Product.food("F01", "Sữa tươi", 20, new BigDecimal("32000"), LocalDate.of(2027, 1, 15)));
        store.add(Product.crockery("C01", "Bát sứ", 0, new BigDecimal("45000"), LocalDate.of(2026, 10, 1)));
        store.add(Product.electronics("E01", "Nồi cơm điện", 7, new BigDecimal("1500000")));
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
                6. Đánh giá mức bán
                0. Thoát""");
    }

    private void handle(int choice) {
        switch (choice) {
            case 1:
                listProducts();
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
            case 0:
                System.out.println("Tạm biệt!");
                break;
            default:
                System.out.println("Lựa chọn không hợp lệ");
        }
    }

    private void listProducts() {
        Product[] items = store.getAll();
        if (items.length == 0) {
            System.out.println("Kho chưa có hàng");
            return;
        }
        for (int i = 0; i < items.length; i++) {
            System.out.println((i + 1) + ". " + items[i]);
        }
    }

    private void addProduct() {
        if (store.isFull()) {
            System.out.println("Kho đã đầy, không thể thêm hàng");
            return;
        }
        String code = ProductCodes.normalize(readLine("Mã hàng: "));
        if (store.findByCode(code) != null) {
            System.out.println("Mã " + code + " đã tồn tại");
            return;
        }
        String name = readLine("Tên hàng: ");
        int quantity = readInt("Số lượng: ", 0, Integer.MAX_VALUE);
        BigDecimal unitPrice = readPrice("Đơn giá: ");
        store.add(createProduct(code, name, quantity, unitPrice));
        System.out.println("Đã thêm " + code);
    }

    private Product createProduct(String code, String name, int quantity, BigDecimal unitPrice) {
        ProductType type = ProductCodes.typeOf(code);
        return switch (type) {
            case FOOD -> Product.food(code, name, quantity, unitPrice, readDate("Hạn dùng (yyyy-MM-dd): "));
            case CROCKERY -> Product.crockery(code, name, quantity, unitPrice, readDate("Ngày nhập (yyyy-MM-dd): "));
            case ELECTRONICS -> Product.electronics(code, name, quantity, unitPrice);
        };
    }

    private void findProduct() {
        String code = ProductCodes.normalize(readLine("Mã cần tìm: "));
        Product product = store.findByCode(code);
        if (product == null) {
            System.out.println("Không tìm thấy hàng " + code);
            return;
        }
        System.out.println(product);
    }

    private void printReport() {
        Product[] items = store.getAll();
        System.out.println("Hàng còn tồn:");
        for (Product item : items) {
            if (item.getQuantity() == 0) {
                continue;
            }
            System.out.println("- " + item);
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
        Product[] items = store.getAll();
        for (Product item : items) {
            System.out.println(item.getCode() + " | " + item.getName() + " | " + item.getType()
                    + " | Thành tiền: " + item.inventoryValue().toPlainString()
                    + " | VAT: " + ProductRules.vatAmount(item).toPlainString());
        }
        System.out.println("Tổng VAT: " + InventoryReport.totalVat(items).toPlainString());
    }

    private void printSalesRatings() {
        LocalDate today = LocalDate.now();
        System.out.println("Mức bán ngày " + today + ":");
        for (Product item : store.getAll()) {
            System.out.println(item.getCode() + " | " + item.getName() + " | "
                    + ProductRules.evaluateSales(item, today));
        }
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

    private BigDecimal readPrice(String prompt) {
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
            String input = readLine(prompt);
            try {
                return LocalDate.parse(input.strip());
            } catch (DateTimeParseException e) {
                System.out.println("'" + input + "' không phải ngày hợp lệ");
            }
        }
    }
}
