package com.minimarket.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public abstract class Product {
    private static int createdCount;

    private final String code;
    private final ProductType type;
    private String name;
    private int quantity;
    private BigDecimal unitPrice;

    protected Product(ProductType type, String code, String name, int quantity, BigDecimal unitPrice) {
        this.code = ProductCodes.normalize(code);
        this.type = requireMatchingType(type, this.code);
        this.name = ProductCodes.normalizeName(name);
        this.quantity = requireQuantity(quantity);
        this.unitPrice = requirePrice(unitPrice);
        createdCount++;
    }

    public static int getCreatedCount() {
        return createdCount;
    }

    public abstract BigDecimal vatRate();

    public final String getCode() {
        return code;
    }

    public final ProductType getType() {
        return type;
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

    public boolean isExpired(LocalDate today) {
        requireToday(today);
        return false;
    }

    public BigDecimal inventoryValue() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal vatAmount() {
        return vatAmount(vatRate());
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

    protected static LocalDate requireToday(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Ngày kiểm tra không được để trống");
        }
        return today;
    }

    protected static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " không được để trống");
        }
        return value.strip();
    }

    private static ProductType requireMatchingType(ProductType type, String code) {
        if (type != ProductCodes.typeOf(code)) {
            throw new IllegalArgumentException("Mã " + code + " không khớp loại " + type);
        }
        return type;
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
