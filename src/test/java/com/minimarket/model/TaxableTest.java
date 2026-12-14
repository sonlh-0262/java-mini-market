package com.minimarket.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.minimarket.TestProducts;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class TaxableTest {

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "actual: " + actual);
    }

    @Test
    void totalVatOfM2CollectionsFixture() {
        List<Product> items = TestProducts.m2Collections();

        assertAmount("1398750", Taxable.totalVat(items));
    }

    @Test
    void vatAmountPerProductOfM2CollectionsFixture() {
        List<Product> items = TestProducts.m2Collections();
        String[] expected = {"15000", "3750", "720000", "300000", "360000"};

        for (int i = 0; i < items.size(); i++) {
            assertAmount(expected[i], items.get(i).vatAmount());
        }
    }

    @Test
    void foodWithDecimalPriceRoundsVatHalfUp() {
        Taxable food = TestProducts.of("F01", "Sữa tươi", 1, "12500.50");

        assertAmount("625", food.vatAmount());
    }

    @Test
    void taxableValueIsInventoryValue() {
        Product kettle = TestProducts.of("E01", "Nồi cơm điện", 2, "1500000");

        assertAmount("3000000", kettle.taxableValue());
    }

    @Test
    void vatAmountComesFromTaxableDefaultMethod() throws NoSuchMethodException {
        assertEquals(Taxable.class, Product.class.getMethod("vatAmount").getDeclaringClass());
    }
}
