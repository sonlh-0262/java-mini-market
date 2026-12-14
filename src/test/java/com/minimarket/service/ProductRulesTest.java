package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.minimarket.TestProducts;
import com.minimarket.model.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ProductRulesTest {
    private static final LocalDate TODAY = TestProducts.TODAY;

    private static Product food(int quantity, LocalDate expiryDate) {
        return TestProducts.food("F01", "Sữa tươi", quantity, new BigDecimal("32000"), expiryDate);
    }

    private static Product crockery(int quantity, LocalDate importDate) {
        return TestProducts.crockery("C01", "Bát sứ", quantity, new BigDecimal("45000"), importDate);
    }

    private static Product electronics(int quantity) {
        return TestProducts.electronics("E01", "Nồi cơm điện", quantity, new BigDecimal("1500000"));
    }

    @Test
    void electronicsWithTwoUnitsSellsWell() {
        assertEquals(ProductRules.SELLS_WELL, ProductRules.evaluateSales(electronics(2), TODAY));
    }

    @Test
    void expiredFoodInStockIsHardToSell() {
        assertEquals(ProductRules.HARD_TO_SELL,
                ProductRules.evaluateSales(food(5, LocalDate.of(2026, 10, 1)), TODAY));
    }

    @Test
    void expiredFoodOutOfStockIsNormal() {
        assertEquals(ProductRules.NORMAL,
                ProductRules.evaluateSales(food(0, LocalDate.of(2026, 10, 1)), TODAY));
    }

    @Test
    void crockeryOverFiftyStoredSeventeenDaysIsSlowSelling() {
        assertEquals(ProductRules.SLOW_SELLING,
                ProductRules.evaluateSales(crockery(60, LocalDate.of(2026, 9, 25)), TODAY));
    }

    @Test
    void crockeryStoredSevenDaysIsNormal() {
        assertEquals(ProductRules.NORMAL,
                ProductRules.evaluateSales(crockery(60, LocalDate.of(2026, 10, 5)), TODAY));
    }

    @Test
    void foodExpiringTodayIsNotExpired() {
        assertEquals(ProductRules.NORMAL, ProductRules.evaluateSales(food(5, TODAY), TODAY));
        assertEquals(ProductRules.HARD_TO_SELL, ProductRules.evaluateSales(food(5, TODAY.minusDays(1)), TODAY));
    }

    @Test
    void crockeryBoundariesAreExclusive() {
        assertEquals(ProductRules.NORMAL,
                ProductRules.evaluateSales(crockery(60, LocalDate.of(2026, 10, 2)), TODAY));
        assertEquals(ProductRules.SLOW_SELLING,
                ProductRules.evaluateSales(crockery(60, LocalDate.of(2026, 10, 1)), TODAY));
        assertEquals(ProductRules.NORMAL,
                ProductRules.evaluateSales(crockery(50, LocalDate.of(2026, 9, 25)), TODAY));
        assertEquals(ProductRules.SLOW_SELLING,
                ProductRules.evaluateSales(crockery(51, LocalDate.of(2026, 9, 25)), TODAY));
    }

    @Test
    void electronicsWithThreeUnitsIsNormal() {
        assertEquals(ProductRules.NORMAL, ProductRules.evaluateSales(electronics(3), TODAY));
        assertEquals(ProductRules.SELLS_WELL, ProductRules.evaluateSales(electronics(0), TODAY));
    }

    @Test
    void evaluateSalesRejectsNullArguments() {
        assertThrows(IllegalArgumentException.class, () -> ProductRules.evaluateSales(null, TODAY));
        assertThrows(IllegalArgumentException.class, () -> ProductRules.evaluateSales(electronics(2), null));
    }
}
