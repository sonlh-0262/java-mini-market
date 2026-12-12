package com.minimarket;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class TestProducts {
    public static final LocalDate TODAY = LocalDate.of(2026, 10, 12);

    private TestProducts() {
    }

    public static Product of(String code, String name, int quantity, String unitPrice) {
        BigDecimal price = new BigDecimal(unitPrice);
        return switch (ProductCodes.typeOf(code)) {
            case FOOD -> food(code, name, quantity, price, TODAY.plusMonths(3));
            case CROCKERY -> crockery(code, name, quantity, price, TODAY);
            case ELECTRONICS -> electronics(code, name, quantity, price);
        };
    }

    public static Food food(String code, String name, int quantity, BigDecimal unitPrice, LocalDate expiryDate) {
        return new Food(code, name, quantity, unitPrice, expiryDate.minusMonths(1), expiryDate, "Vinamilk");
    }

    public static Crockery crockery(String code, String name, int quantity, BigDecimal unitPrice, LocalDate importDate) {
        return new Crockery(code, name, quantity, unitPrice, "Minh Long", importDate);
    }

    public static Electronics electronics(String code, String name, int quantity, BigDecimal unitPrice) {
        return new Electronics(code, name, quantity, unitPrice, 12, new BigDecimal("0.7"));
    }
}
