package com.minimarket.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Product {
    private static int createdCount;

    private final String code;
    private String name;
    private int quantity;
    private BigDecimal unitPrice;

    public Product(String code, String name, int quantity, BigDecimal unitPrice) {
        this.code = ProductCodes.normalize(code);
        this.name = requireName(name);
        this.quantity = requireQuantity(quantity);
        this.unitPrice = requirePrice(unitPrice);
        createdCount++;
    }

    public Product(String code, String name, BigDecimal unitPrice) {
        this(code, name, 0, unitPrice);
    }

    public static int getCreatedCount() {
        return createdCount;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setQuantity(int quantity) {
        this.quantity = requireQuantity(quantity);
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = requirePrice(unitPrice);
    }

    public void restock(int amount) {
        restock(amount, unitPrice);
    }

    public void restock(int amount, BigDecimal newUnitPrice) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số lượng nhập thêm phải > 0: " + amount);
        }
        BigDecimal price = requirePrice(newUnitPrice);
        int newQuantity;
        try {
            newQuantity = Math.addExact(quantity, amount);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Tồn kho vượt giới hạn khi nhập thêm " + amount, e);
        }
        this.quantity = newQuantity;
        this.unitPrice = price;
    }

    public BigDecimal inventoryValue() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal vatAmount(BigDecimal rate) {
        return inventoryValue().multiply(rate).setScale(0, RoundingMode.HALF_UP);
    }

    public ProductSummary toSummary() {
        return new ProductSummary(code, name, inventoryValue());
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Product other && code.equals(other.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return code + " | " + name + " | Qty: " + quantity
                + " | Unit price: " + unitPrice.toPlainString()
                + " | Value: " + inventoryValue().toPlainString();
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Tên hàng không được để trống");
        }
        return name.strip();
    }

    private static int requireQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Số lượng phải >= 0: " + quantity);
        }
        return quantity;
    }

    private static BigDecimal requirePrice(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Đơn giá phải > 0: " + (price == null ? null : price.toPlainString()));
        }
        return price;
    }
}
