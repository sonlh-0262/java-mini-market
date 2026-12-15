package com.minimarket.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class Electronics extends Product {
    private static final BigDecimal VAT_RATE = new BigDecimal("0.10");
    public static final BigDecimal MAX_POWER_KW = new BigDecimal("1000");

    private final int warrantyMonths;
    private final BigDecimal powerKw;

    public Electronics(String code, String name, int quantity, BigDecimal unitPrice,
                       int warrantyMonths, BigDecimal powerKw) {
        super(ProductType.ELECTRONICS, code, name, quantity, unitPrice);
        if (warrantyMonths < 0) {
            throw new IllegalArgumentException("Thời gian bảo hành phải >= 0: " + warrantyMonths);
        }
        if (powerKw == null || powerKw.signum() < 0) {
            throw new IllegalArgumentException("Công suất phải >= 0");
        }
        requireBounded(powerKw, MAX_POWER_KW, "Công suất (kW)");
        this.warrantyMonths = warrantyMonths;
        this.powerKw = powerKw;
    }

    public int getWarrantyMonths() {
        return warrantyMonths;
    }

    public BigDecimal getPowerKw() {
        return powerKw;
    }

    @Override
    public BigDecimal vatRate() {
        return VAT_RATE;
    }

    @Override
    public String evaluateSale(LocalDate today) {
        requireToday(today);
        return getQuantity() < 3 ? SELLS_WELL : NORMAL;
    }

    @Override
    protected String extraInfo() {
        return "BH " + warrantyMonths + " tháng, " + powerKw.toPlainString() + " kW";
    }
}
