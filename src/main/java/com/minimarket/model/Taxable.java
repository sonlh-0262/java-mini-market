package com.minimarket.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

public interface Taxable {
    BigDecimal vatRate();

    BigDecimal taxableValue();

    default BigDecimal vatAmount() {
        return taxableValue().multiply(vatRate()).setScale(0, RoundingMode.HALF_UP);
    }

    static BigDecimal totalVat(Collection<? extends Taxable> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (Taxable item : items) {
            total = total.add(item.vatAmount());
        }
        return total;
    }
}
