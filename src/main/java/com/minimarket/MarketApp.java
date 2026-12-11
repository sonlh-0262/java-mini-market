package com.minimarket;

import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import com.minimarket.repository.ProductStore;
import com.minimarket.service.InventoryReport;
import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class MarketApp {
    private final ProductStore store = new ProductStore();
    private final Scanner sc = new Scanner(System.in);

    public MarketApp() {
        store.add(new Product("F01", "Sữa tươi", 20, new BigDecimal("32000")));
        store.add(new Product("C01", "Bát sứ", 0, new BigDecimal("45000")));
        store.add(new Product("E01", "Nồi cơm điện", 7, new BigDecimal("1500000")));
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
        store.add(new Product(code, name, quantity, unitPrice));
        System.out.println("Đã thêm " + code);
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
}
