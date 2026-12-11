package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.minimarket.model.Product;
import com.minimarket.model.ProductType;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ProductRulesTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 12);

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "actual: " + actual);
    }

    private static Product food(int quantity, LocalDate expiryDate) {
        return Product.food("F01", "Sữa tươi", quantity, new BigDecimal("32000"), null, expiryDate);
    }

    private static Product crockery(int quantity, LocalDate importDate) {
        return Product.crockery("C01", "Bát sứ", quantity, new BigDecimal("45000"), importDate);
    }

    private static Product electronics(int quantity) {
        return Product.electronics("E01", "Nồi cơm điện", quantity, new BigDecimal("1500000"));
    }

    @Test
    void vatRateByType() {
        assertAmount("0.05", ProductRules.vatRate(ProductType.FOOD));
        assertAmount("0.10", ProductRules.vatRate(ProductType.CROCKERY));
        assertAmount("0.10", ProductRules.vatRate(ProductType.ELECTRONICS));
    }

    @Test
    void vatRateRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> ProductRules.vatRate(null));
    }

    @Test
    void vatAmountMatchesExercise() {
        assertAmount("32000", ProductRules.vatAmount(food(20, LocalDate.of(2027, 1, 15))));
        assertAmount("1050000", ProductRules.vatAmount(electronics(7)));
        assertAmount("0", ProductRules.vatAmount(crockery(0, TODAY)));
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
    void missingDatesAreNormal() {
        assertEquals(ProductRules.NORMAL, ProductRules.evaluateSales(food(5, null), TODAY));
        assertEquals(ProductRules.NORMAL, ProductRules.evaluateSales(crockery(60, null), TODAY));
    }

    @Test
    void evaluateSalesRejectsNullArguments() {
        assertThrows(IllegalArgumentException.class, () -> ProductRules.evaluateSales(null, TODAY));
        assertThrows(IllegalArgumentException.class, () -> ProductRules.evaluateSales(electronics(2), null));
    }
}
