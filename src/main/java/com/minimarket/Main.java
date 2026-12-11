package com.minimarket;

import com.minimarket.model.Product;
import com.minimarket.repository.ProductStore;
import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("store-demo")) {
            runStoreDemo();
            return;
        }
        new MarketApp().run();
    }

    private static void runStoreDemo() {
        ProductStore store = new ProductStore();
        addAndReport(store, "F01", "Sữa tươi Vinamilk", 12, "32000");
        addAndReport(store, "C01", "Bát sứ Minh Long", 60, "45000");
        addAndReport(store, "f01", "Sữa chua", 5, "10000");
        printAll(store);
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
