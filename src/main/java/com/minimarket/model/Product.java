package com.minimarket.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Product {
    private static int createdCount;

    private final String code;
    private final ProductType type;
    private final LocalDate manufactureDate;
    private final LocalDate expiryDate;
    private final LocalDate importDate;
    private String name;
    private int quantity;
    private BigDecimal unitPrice;

    public Product(String code, String name, int quantity, BigDecimal unitPrice) {
        this(ProductCodes.typeOf(code), code, name, quantity, unitPrice, null, null, null);
    }

    public Product(String code, String name, BigDecimal unitPrice) {
        this(code, name, 0, unitPrice);
    }

    private Product(ProductType type, String code, String name, int quantity, BigDecimal unitPrice,
                    LocalDate manufactureDate, LocalDate expiryDate, LocalDate importDate) {
        this.code = ProductCodes.normalize(code);
        this.type = requireMatchingType(type, this.code);
        this.name = ProductCodes.normalizeName(name);
        this.quantity = requireQuantity(quantity);
        this.unitPrice = requirePrice(unitPrice);
        requireExpiryNotBeforeManufacture(manufactureDate, expiryDate);
        this.manufactureDate = manufactureDate;
        this.expiryDate = expiryDate;
        this.importDate = importDate;
        createdCount++;
    }

    public static Product food(String code, String name, int quantity, BigDecimal unitPrice,
                               LocalDate manufactureDate, LocalDate expiryDate) {
        return new Product(ProductType.FOOD, code, name, quantity, unitPrice, manufactureDate, expiryDate, null);
    }

    public static Product crockery(String code, String name, int quantity, BigDecimal unitPrice, LocalDate importDate) {
        return new Product(ProductType.CROCKERY, code, name, quantity, unitPrice, null, null, importDate);
    }

    public static Product electronics(String code, String name, int quantity, BigDecimal unitPrice) {
        return new Product(ProductType.ELECTRONICS, code, name, quantity, unitPrice, null, null, null);
    }

    public static int getCreatedCount() {
        return createdCount;
    }

    public String getCode() {
        return code;
    }

    public ProductType getType() {
        return type;
    }

    public LocalDate getManufactureDate() {
        return manufactureDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public LocalDate getImportDate() {
        return importDate;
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
        if (today == null) {
            throw new IllegalArgumentException("Ngày kiểm tra không được để trống");
        }
        return expiryDate != null && expiryDate.isBefore(today);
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

    private static ProductType requireMatchingType(ProductType type, String code) {
        if (type != ProductCodes.typeOf(code)) {
            throw new IllegalArgumentException("Mã " + code + " không khớp loại " + type);
        }
        return type;
    }

    private static void requireExpiryNotBeforeManufacture(LocalDate manufactureDate, LocalDate expiryDate) {
        if (manufactureDate != null && expiryDate != null && expiryDate.isBefore(manufactureDate)) {
            throw new IllegalArgumentException("Hạn dùng không được trước ngày sản xuất");
        }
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
