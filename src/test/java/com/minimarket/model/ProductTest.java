package com.minimarket.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProductTest {

    private static Product milk() {
        return new Product("F01", "Fresh milk", 20, new BigDecimal("32000"));
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "actual: " + actual);
    }

    @Test
    void inventoryValueMatchesM1Fixture() {
        Product milk = milk();
        Product bowl = new Product("C01", "Ceramic bowl", new BigDecimal("45000"));
        Product kettle = new Product("E01", "Electric kettle", 7, new BigDecimal("1500000"));

        assertAmount("640000", milk.inventoryValue());
        assertAmount("0", bowl.inventoryValue());
        assertAmount("10500000", kettle.inventoryValue());
        assertAmount("11140000", milk.inventoryValue().add(bowl.inventoryValue()).add(kettle.inventoryValue()));
        assertEquals(27, milk.getQuantity() + bowl.getQuantity() + kettle.getQuantity());
    }

    @Test
    void normalizesCode() {
        Product product = new Product(" f01 ", "Fresh milk", 1, new BigDecimal("32000"));

        assertEquals("F01", product.getCode());
        assertEquals(milk(), product);
    }

    @Test
    void typeFollowsCodePrefix() {
        assertEquals(ProductType.FOOD, new Product(" f01 ", "Fresh milk", 1, new BigDecimal("1")).getType());
        assertEquals(ProductType.CROCKERY, new Product("C01", "Ceramic bowl", 1, new BigDecimal("1")).getType());
        assertEquals(ProductType.ELECTRONICS, new Product("E01", "Kettle", 1, new BigDecimal("1")).getType());
    }

    @Test
    void factoriesSetTypeAndOnlyTheirOwnDate() {
        LocalDate date = LocalDate.of(2026, 10, 12);

        Product food = Product.food("F01", "Fresh milk", 1, new BigDecimal("1"), date, date);
        Product crockery = Product.crockery("C01", "Ceramic bowl", 1, new BigDecimal("1"), date);
        Product electronics = Product.electronics("E01", "Kettle", 1, new BigDecimal("1"));

        assertEquals(ProductType.FOOD, food.getType());
        assertEquals(date, food.getManufactureDate());
        assertEquals(date, food.getExpiryDate());
        assertNull(food.getImportDate());
        assertEquals(ProductType.CROCKERY, crockery.getType());
        assertEquals(date, crockery.getImportDate());
        assertNull(crockery.getManufactureDate());
        assertNull(crockery.getExpiryDate());
        assertEquals(ProductType.ELECTRONICS, electronics.getType());
        assertNull(electronics.getManufactureDate());
        assertNull(electronics.getExpiryDate());
        assertNull(electronics.getImportDate());
    }

    @Test
    void factoriesRejectCodeOfOtherType() {
        int before = Product.getCreatedCount();
        BigDecimal price = new BigDecimal("1");
        LocalDate date = LocalDate.of(2026, 10, 12);

        assertThrows(IllegalArgumentException.class, () -> Product.food("E01", "Kettle", 1, price, date, date));
        assertThrows(IllegalArgumentException.class, () -> Product.crockery("F01", "Milk", 1, price, date));
        assertThrows(IllegalArgumentException.class, () -> Product.electronics("C01", "Bowl", 1, price));
        assertEquals(before, Product.getCreatedCount());
    }

    @Test
    void collapsesWhitespaceInName() {
        Product product = new Product("F01", "  Sữa   tươi \t Vinamilk ", 1, new BigDecimal("32000"));

        assertEquals("Sữa tươi Vinamilk", product.getName());
    }

    @Test
    void rejectsExpiryBeforeManufactureWithoutCounting() {
        int before = Product.getCreatedCount();
        BigDecimal price = new BigDecimal("32000");

        assertThrows(IllegalArgumentException.class, () -> Product.food("F01", "Sữa tươi", 1, price,
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 8, 1)));
        assertEquals(before, Product.getCreatedCount());
    }

    @Test
    void acceptsExpiryOnManufactureDate() {
        LocalDate date = LocalDate.of(2026, 9, 1);

        Product food = Product.food("F01", "Sữa tươi", 1, new BigDecimal("32000"), date, date);

        assertEquals(date, food.getExpiryDate());
    }

    @Test
    void acceptsAlreadyExpiredFood() {
        Product food = Product.food("F01", "Sữa tươi", 1, new BigDecimal("32000"),
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 1));

        assertTrue(food.isExpired(LocalDate.of(2026, 10, 12)));
    }

    @Test
    void expiryDayItselfIsNotExpired() {
        LocalDate today = LocalDate.of(2026, 10, 12);
        Product food = Product.food("F01", "Sữa tươi", 1, new BigDecimal("32000"), today.minusDays(30), today);

        assertFalse(food.isExpired(today));
        assertTrue(food.isExpired(today.plusDays(1)));
    }

    @Test
    void productWithoutExpiryIsNeverExpired() {
        Product kettle = Product.electronics("E01", "Kettle", 1, new BigDecimal("1"));

        assertFalse(kettle.isExpired(LocalDate.of(2026, 10, 12)));
        assertThrows(IllegalArgumentException.class, () -> kettle.isExpired(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"F1", "X01", "F001", "", "   "})
    void rejectsInvalidCode(String code) {
        assertThrows(IllegalArgumentException.class,
                () -> new Product(code, "Fresh milk", 1, new BigDecimal("32000")));
    }

    @Test
    void rejectsInvalidFields() {
        BigDecimal price = new BigDecimal("32000");

        assertThrows(IllegalArgumentException.class, () -> new Product(null, "Fresh milk", 1, price));
        assertThrows(IllegalArgumentException.class, () -> new Product("F01", " ", 1, price));
        assertThrows(IllegalArgumentException.class, () -> new Product("F01", "Fresh milk", -1, price));
        assertThrows(IllegalArgumentException.class, () -> new Product("F01", "Fresh milk", 1, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new Product("F01", "Fresh milk", 1, new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class, () -> new Product("F01", "Fresh milk", 1, null));
        assertThrows(IllegalArgumentException.class, () -> new Product("F01", "Fresh milk", BigDecimal.ZERO));
    }

    @Test
    void rejectedProductIsNotCounted() {
        int before = Product.getCreatedCount();

        assertThrows(IllegalArgumentException.class, () -> new Product("F01", "Fresh milk", -1, new BigDecimal("32000")));
        assertThrows(IllegalArgumentException.class, () -> new Product("F01", "Fresh milk", 1, BigDecimal.ZERO));
        assertEquals(before, Product.getCreatedCount());

        milk();
        assertEquals(before + 1, Product.getCreatedCount());
    }

    @Test
    void settersKeepConstraints() {
        Product milk = milk();

        assertThrows(IllegalArgumentException.class, () -> milk.setQuantity(-1));
        assertThrows(IllegalArgumentException.class, () -> milk.setUnitPrice(BigDecimal.ZERO));
        assertEquals(20, milk.getQuantity());
        assertAmount("32000", milk.getUnitPrice());
    }

    @Test
    void vatAmountRoundsHalfUpPerLine() {
        BigDecimal rate = new BigDecimal("0.05");

        assertAmount("1875", new Product("F02", "Rice bag", 3, new BigDecimal("12500.50")).vatAmount(rate));
        assertAmount("1", new Product("F03", "Candy", 1, new BigDecimal("10")).vatAmount(rate));
        assertAmount("32000", milk().vatAmount(rate));
    }

    @Test
    void toSummaryCopiesCodeNameAndValue() {
        ProductSummary summary = milk().toSummary();

        assertEquals("F01", summary.code());
        assertEquals("Fresh milk", summary.name());
        assertAmount("640000", summary.value());
    }

    @ParameterizedTest
    @ValueSource(ints = {-5, 0})
    void restockRejectsNonPositiveAmount(int amount) {
        Product milk = milk();

        assertThrows(IllegalArgumentException.class, () -> milk.restock(amount));
        assertThrows(IllegalArgumentException.class, () -> milk.restock(amount, new BigDecimal("35000")));
        assertEquals(20, milk.getQuantity());
        assertAmount("32000", milk.getUnitPrice());
    }

    @Test
    void restockRejectsInvalidPriceWithoutChange() {
        Product milk = milk();

        assertThrows(IllegalArgumentException.class, () -> milk.restock(5, BigDecimal.ZERO));
        assertEquals(20, milk.getQuantity());
        assertAmount("32000", milk.getUnitPrice());
    }

    @Test
    void restockRejectsOverflow() {
        Product milk = new Product("F01", "Fresh milk", Integer.MAX_VALUE, new BigDecimal("32000"));

        assertThrows(IllegalArgumentException.class, () -> milk.restock(1));
        assertEquals(Integer.MAX_VALUE, milk.getQuantity());
    }

    @Test
    void restockUpdatesQuantityAndPrice() {
        Product milk = milk();

        milk.restock(5);
        assertEquals(25, milk.getQuantity());
        assertAmount("32000", milk.getUnitPrice());

        milk.restock(5, new BigDecimal("35000"));
        assertEquals(30, milk.getQuantity());
        assertAmount("1050000", milk.inventoryValue());
    }
}
