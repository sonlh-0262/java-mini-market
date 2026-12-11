package com.minimarket;

import com.minimarket.model.Product;
import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        System.out.println("Java Mini Market v0.1 - JDK " + Runtime.version());

        Product milk = new Product("F01", "Fresh milk", 20, new BigDecimal("32000"));
        Product bowl = new Product("C01", "Ceramic bowl", new BigDecimal("45000"));
        Product kettle = new Product("E01", "Electric kettle", 7, new BigDecimal("1500000"));
        System.out.println(milk);
        System.out.println(bowl);
        System.out.println(kettle);
        System.out.println("Created " + Product.getCreatedCount() + " products");

        attempt("Quantity -1", () -> new Product("F02", "Bread", -1, new BigDecimal("15000")));
        attempt("Price 0", () -> new Product("F03", "Butter", 5, BigDecimal.ZERO));
        attempt("Code X01", () -> new Product("X01", "Unknown", 1, new BigDecimal("1000")));
        System.out.println("Created " + Product.getCreatedCount() + " products");

        attempt("Restock -5", () -> milk.restock(-5));
        attempt("Restock 0", () -> milk.restock(0));
        System.out.println(milk);

        int total = 20 + 10 + 5;
        double average = total / 3;
        double exactAverage = (double) total / 3;
        System.out.println("Average stock: " + average + " vs " + exactAverage);

        double price = 10;
        increase(price);
        System.out.println("Primitive price after increase: " + price);

        Product sample = new Product("F09", "Sample", 1, new BigDecimal("10"));
        increase(sample);
        System.out.println("Product price after increase: " + sample.getUnitPrice().toPlainString());
    }

    private static void increase(double price) {
        price += 5;
    }

    private static void increase(Product p) {
        p.setUnitPrice(p.getUnitPrice().add(BigDecimal.valueOf(5)));
    }

    private static void attempt(String label, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            System.out.println(label + " rejected: " + e.getMessage());
        }
    }
}
