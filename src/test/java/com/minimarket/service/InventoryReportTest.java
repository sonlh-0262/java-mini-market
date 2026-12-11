package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.minimarket.model.Product;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;

class InventoryReportTest {
    private static final BigDecimal FOOD_VAT = new BigDecimal("0.05");

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "actual: " + actual);
    }

    private static Product[] m1Fixture() {
        return new Product[] {
            new Product("F01", "Fresh milk", 20, new BigDecimal("32000")),
            new Product("C01", "Ceramic bowl", new BigDecimal("45000")),
            new Product("E01", "Electric kettle", 7, new BigDecimal("1500000"))
        };
    }

    @Test
    void totalInventoryValueMatchesM1Fixture() {
        assertAmount("11140000", InventoryReport.totalInventoryValue(m1Fixture()));
    }

    @Test
    void totalInventoryValueOfEmptyArrayIsZero() {
        assertAmount("0", InventoryReport.totalInventoryValue(new Product[0]));
    }

    @Test
    void totalInventoryValueKeepsDecimalScale() {
        Product[] items = {new Product("F02", "Rice bag", 3, new BigDecimal("12500.50"))};

        BigDecimal total = InventoryReport.totalInventoryValue(items);

        assertEquals("37501.50", total.toPlainString());
        assertEquals(0, new BigDecimal("37501.5").compareTo(total));
        assertNotEquals(new BigDecimal("37501.5"), total);
    }

    @Test
    void totalVatByTypeMatchesM1Fixture() {
        assertAmount("1082000", InventoryReport.totalVat(m1Fixture()));
    }

    @Test
    void totalVatByTypeMatchesM2InheritanceFixture() {
        Product[] items = {
            new Product("F01", "Fresh milk", 12, new BigDecimal("32000")),
            new Product("C01", "Ceramic bowl", 60, new BigDecimal("45000")),
            new Product("E01", "Electric kettle", 2, new BigDecimal("1290000"))
        };

        assertAmount("547200", InventoryReport.totalVat(items));
    }

    @Test
    void totalQuantityMatchesM1Fixture() {
        assertEquals(27, InventoryReport.totalQuantity(m1Fixture()));
    }

    @Test
    void totalQuantityDoesNotOverflowInt() {
        Product[] items = {
            new Product("F01", "Fresh milk", Integer.MAX_VALUE, new BigDecimal("1")),
            new Product("F02", "Bread", Integer.MAX_VALUE, new BigDecimal("1"))
        };

        assertEquals(2L * Integer.MAX_VALUE, InventoryReport.totalQuantity(items));
    }

    @Test
    void lowStockCountMatchesM1Fixture() {
        assertEquals(1, InventoryReport.lowStockCount(m1Fixture()));
    }

    @Test
    void lowStockCountExcludesBoundaries() {
        Product[] items = {
            new Product("F01", "Zero", 0, new BigDecimal("1")),
            new Product("F02", "One", 1, new BigDecimal("1")),
            new Product("F03", "Nine", 9, new BigDecimal("1")),
            new Product("F04", "Ten", 10, new BigDecimal("1"))
        };

        assertEquals(2, InventoryReport.lowStockCount(items));
    }

    @Test
    void stockBarUsesOneStarPerFiveUnits() {
        assertEquals("****", InventoryReport.stockBar(20));
        assertEquals("*", InventoryReport.stockBar(7));
        assertEquals("", InventoryReport.stockBar(4));
        assertEquals("", InventoryReport.stockBar(0));
        assertEquals("*", InventoryReport.stockBar(5));
    }

    @Test
    void totalVatSumsRoundedLines() {
        Product[] items = {
            new Product("F03", "Candy", 1, new BigDecimal("10")),
            new Product("F04", "Gum", 1, new BigDecimal("10"))
        };

        BigDecimal roundedTotal = InventoryReport.totalInventoryValue(items)
                .multiply(FOOD_VAT)
                .setScale(0, RoundingMode.HALF_UP);

        assertAmount("2", InventoryReport.totalVat(items, FOOD_VAT));
        assertAmount("1", roundedTotal);
    }
}
