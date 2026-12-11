package com.minimarket.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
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
}
