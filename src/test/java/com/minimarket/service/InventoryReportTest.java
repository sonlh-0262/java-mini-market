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
