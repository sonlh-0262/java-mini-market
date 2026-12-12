package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.minimarket.TestProducts;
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
            TestProducts.of("F01", "Fresh milk", 20, "32000"),
            TestProducts.of("C01", "Ceramic bowl", 0, "45000"),
            TestProducts.of("E01", "Electric kettle", 7, "1500000")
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
        Product[] items = {TestProducts.of("F02", "Rice bag", 3, "12500.50")};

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
            TestProducts.of("F01", "Fresh milk", 12, "32000"),
            TestProducts.of("C01", "Ceramic bowl", 60, "45000"),
            TestProducts.of("E01", "Electric kettle", 2, "1290000")
        };

        assertAmount("547200", InventoryReport.totalVat(items));
    }

    @Test
    void vatLinesShowCodeTypeRateAmountAndTotal() {
        Product[] items = {
            TestProducts.of("F01", "Fresh milk", 12, "32000"),
            TestProducts.of("C01", "Ceramic bowl", 60, "45000"),
            TestProducts.of("E01", "Electric kettle", 2, "1290000")
        };

        assertArrayEquals(new String[] {
            "F01 | FOOD | VAT 5% | 19,200",
            "C01 | CROCKERY | VAT 10% | 270,000",
            "E01 | ELECTRONICS | VAT 10% | 258,000",
            "Tổng VAT: 547,200"
        }, InventoryReport.vatLines(items));
    }

    @Test
    void totalQuantityMatchesM1Fixture() {
        assertEquals(27, InventoryReport.totalQuantity(m1Fixture()));
    }

    @Test
    void totalQuantityDoesNotOverflowInt() {
        Product[] items = {
            TestProducts.of("F01", "Fresh milk", Integer.MAX_VALUE, "1"),
            TestProducts.of("F02", "Bread", Integer.MAX_VALUE, "1")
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
            TestProducts.of("F01", "Zero", 0, "1"),
            TestProducts.of("F02", "One", 1, "1"),
            TestProducts.of("F03", "Nine", 9, "1"),
            TestProducts.of("F04", "Ten", 10, "1")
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
            TestProducts.of("F03", "Candy", 1, "10"),
            TestProducts.of("F04", "Gum", 1, "10")
        };

        BigDecimal roundedTotal = InventoryReport.totalInventoryValue(items)
                .multiply(FOOD_VAT)
                .setScale(0, RoundingMode.HALF_UP);

        assertAmount("2", InventoryReport.totalVat(items, FOOD_VAT));
        assertAmount("1", roundedTotal);
    }
}
