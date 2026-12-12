package com.minimarket.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class Food extends Product {
    private static final BigDecimal VAT_RATE = new BigDecimal("0.05");

    private final LocalDate manufactureDate;
    private final LocalDate expiryDate;
    private final String supplier;

    public Food(String code, String name, int quantity, BigDecimal unitPrice,
                LocalDate manufactureDate, LocalDate expiryDate, String supplier) {
        super(ProductType.FOOD, code, name, quantity, unitPrice);
        if (manufactureDate == null || expiryDate == null) {
            throw new IllegalArgumentException("Thực phẩm phải có ngày sản xuất và hạn dùng");
        }
        if (expiryDate.isBefore(manufactureDate)) {
            throw new IllegalArgumentException("Hạn dùng không được trước ngày sản xuất");
        }
        this.supplier = requireText(supplier, "Nhà cung cấp");
        this.manufactureDate = manufactureDate;
        this.expiryDate = expiryDate;
    }

    public LocalDate getManufactureDate() {
        return manufactureDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public String getSupplier() {
        return supplier;
    }

    @Override
    public BigDecimal vatRate() {
        return VAT_RATE;
    }

    @Override
    public boolean isExpired(LocalDate today) {
        return expiryDate.isBefore(requireToday(today));
    }

    @Override
    public String evaluateSale(LocalDate today) {
        return getQuantity() > 0 && isExpired(today) ? HARD_TO_SELL : NORMAL;
    }

    @Override
    protected String extraInfo() {
        return "HSD " + expiryDate;
    }
}
