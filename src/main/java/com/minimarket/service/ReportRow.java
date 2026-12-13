package com.minimarket.service;

import com.minimarket.model.Product;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ReportRow(String code, int quantity, BigDecimal value, BigDecimal vat, String sale) {
    public static ReportRow of(Product product, LocalDate today) {
        return new ReportRow(product.getCode(), product.getQuantity(), product.inventoryValue(),
                product.vatAmount(), product.evaluateSale(today));
    }
}
