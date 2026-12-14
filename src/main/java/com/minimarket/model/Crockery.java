package com.minimarket.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class Crockery extends Product {
    private static final BigDecimal VAT_RATE = new BigDecimal("0.10");

    private final String manufacturer;
    private final LocalDate importDate;

    public Crockery(String code, String name, int quantity, BigDecimal unitPrice,
                    String manufacturer, LocalDate importDate) {
        super(ProductType.CROCKERY, code, name, quantity, unitPrice);
        if (importDate == null) {
            throw new IllegalArgumentException("Sành sứ phải có ngày nhập kho");
        }
        this.manufacturer = requireText(manufacturer, "Nhà sản xuất");
        this.importDate = importDate;
    }

    public void validateImportDate(LocalDate today) {
        if (importDate.isAfter(requireToday(today))) {
            throw new IllegalArgumentException("Ngày nhập kho không được sau hôm nay");
        }
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public LocalDate getImportDate() {
        return importDate;
    }

    @Override
    public BigDecimal vatRate() {
        return VAT_RATE;
    }

    @Override
    public String evaluateSale(LocalDate today) {
        long days = ChronoUnit.DAYS.between(importDate, requireToday(today));
        return getQuantity() > 50 && days > 10 ? SLOW_SELLING : NORMAL;
    }

    @Override
    protected String extraInfo() {
        return "Nhập kho " + importDate;
    }
}
