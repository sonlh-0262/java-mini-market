package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.TestProducts;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductType;
import com.minimarket.model.Taxable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class InventoryReportTest {
    private static final BigDecimal FOOD_VAT = new BigDecimal("0.05");

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "actual: " + actual);
    }

    private static List<Product> m1Fixture() {
        return List.of(
            TestProducts.of("F01", "Fresh milk", 20, "32000"),
            TestProducts.of("C01", "Ceramic bowl", 0, "45000"),
            TestProducts.of("E01", "Electric kettle", 7, "1500000")
        );
    }

    @Test
    void totalInventoryValueMatchesM1Fixture() {
        assertAmount("11140000", InventoryReport.totalInventoryValue(m1Fixture()));
    }

    @Test
    void totalInventoryValueOfEmptyArrayIsZero() {
        assertAmount("0", InventoryReport.totalInventoryValue(List.of()));
    }

    @Test
    void totalInventoryValueKeepsDecimalScale() {
        List<Product> items = List.of(TestProducts.of("F02", "Rice bag", 3, "12500.50"));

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
        List<Product> items = List.of(
            TestProducts.of("F01", "Fresh milk", 12, "32000"),
            TestProducts.of("C01", "Ceramic bowl", 60, "45000"),
            TestProducts.of("E01", "Electric kettle", 2, "1290000")
        );

        assertAmount("547200", InventoryReport.totalVat(items));
    }

    @Test
    void vatLinesShowCodeTypeRateAmountAndTotal() {
        List<Product> items = List.of(
            TestProducts.of("F01", "Fresh milk", 12, "32000"),
            TestProducts.of("C01", "Ceramic bowl", 60, "45000"),
            TestProducts.of("E01", "Electric kettle", 2, "1290000")
        );

        assertArrayEquals(new String[] {
            "F01 | FOOD | VAT 5% | 19,200",
            "C01 | CROCKERY | VAT 10% | 270,000",
            "E01 | ELECTRONICS | VAT 10% | 258,000",
            "Tổng VAT: 547,200"
        }, InventoryReport.vatLines(items));
    }

    @Test
    void vatLinesMatchM2CollectionsFixture() {
        assertArrayEquals(new String[] {
            "F01 | FOOD | VAT 5% | 15,000",
            "F02 | FOOD | VAT 5% | 3,750",
            "C01 | CROCKERY | VAT 10% | 720,000",
            "E01 | ELECTRONICS | VAT 10% | 300,000",
            "E02 | ELECTRONICS | VAT 10% | 360,000",
            "Tổng VAT: 1,398,750"
        }, InventoryReport.vatLines(TestProducts.m2Collections()));
    }

    @Test
    void reportLinesUseOneFormatForEveryType() {
        LocalDate today = LocalDate.of(2026, 10, 12);
        List<Product> items = List.of(
            new Food("F01", "Sữa tươi Vinamilk", 12, new BigDecimal("32000"),
                    LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 5), "Vinamilk"),
            new Crockery("C01", "Bát sứ Minh Long", 60, new BigDecimal("45000"), "Minh Long", LocalDate.of(2026, 9, 1)),
            new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1290000"), 12, new BigDecimal("0.7"))
        );
        String[] labels = {"khó bán", "bán chậm", "bán được"};
        String[] amounts = {"19,200", "270,000", "258,000"};

        String[] lines = InventoryReport.reportLines(items, today);

        assertEquals(3, lines.length);
        for (int i = 0; i < lines.length; i++) {
            assertTrue(lines[i].startsWith(items.get(i).getCode() + " "), lines[i]);
            assertEquals(lines[0].indexOf(labels[0]), lines[i].indexOf(labels[i]), lines[i]);
            assertEquals(lines[0].indexOf(amounts[0]) + amounts[0].length(),
                    lines[i].indexOf(amounts[i]) + amounts[i].length(), lines[i]);
        }
        assertTrue(lines[0].endsWith("HSD 2026-10-05"), lines[0]);
        assertTrue(lines[1].endsWith("Nhập kho 2026-09-01"), lines[1]);
        assertTrue(lines[2].endsWith("BH 12 tháng, 0.7 kW"), lines[2]);
    }

    @Test
    void describeUsesSwitchPatternWithWarrantyGuard() {
        BigDecimal price = new BigDecimal("1000");

        assertEquals("Thực phẩm, HSD 2026-10-05", InventoryReport.describe(new Food("F01", "Sữa", 1, price,
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 5), "Vinamilk")));
        assertEquals("Sành sứ của Minh Long", InventoryReport.describe(TestProducts.of("C01", "Bát", 1, "1000")));
        assertEquals("Điện máy, bảo hành dài", InventoryReport.describe(
                new Electronics("E01", "Tủ lạnh", 1, price, 24, BigDecimal.ONE)));
        assertEquals("Điện máy", InventoryReport.describe(
                new Electronics("E02", "Quạt", 1, price, 23, BigDecimal.ONE)));
    }

    @Test
    void countByTypeOfM2CollectionsIsSortedByTypeName() {
        Map<String, Integer> counts = InventoryReport.countByType(TestProducts.m2Collections());

        assertEquals(List.of("Crockery", "Electronics", "Food"), List.copyOf(counts.keySet()));
        assertEquals(Map.of("Crockery", 1, "Electronics", 2, "Food", 2), counts);
    }

    @Test
    void countByTypeOfEmptyListIsEmpty() {
        assertTrue(InventoryReport.countByType(List.of()).isEmpty());
    }

    @Test
    void totalQuantityMatchesM1Fixture() {
        assertEquals(27, InventoryReport.totalQuantity(m1Fixture()));
    }

    @Test
    void totalQuantityDoesNotOverflowInt() {
        List<Product> items = List.of(
            TestProducts.of("F01", "Fresh milk", Integer.MAX_VALUE, "1"),
            TestProducts.of("F02", "Bread", Integer.MAX_VALUE, "1")
        );

        assertEquals(2L * Integer.MAX_VALUE, InventoryReport.totalQuantity(items));
    }

    @Test
    void lowStockCountMatchesM1Fixture() {
        assertEquals(1, InventoryReport.lowStockCount(m1Fixture()));
    }

    @Test
    void lowStockCountExcludesBoundaries() {
        List<Product> items = List.of(
            TestProducts.of("F01", "Zero", 0, "1"),
            TestProducts.of("F02", "One", 1, "1"),
            TestProducts.of("F03", "Nine", 9, "1"),
            TestProducts.of("F04", "Ten", 10, "1")
        );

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
        List<Product> items = List.of(
            TestProducts.of("F03", "Candy", 1, "10"),
            TestProducts.of("F04", "Gum", 1, "10")
        );

        BigDecimal roundedTotal = InventoryReport.totalInventoryValue(items)
                .multiply(FOOD_VAT)
                .setScale(0, RoundingMode.HALF_UP);

        assertAmount("2", Taxable.totalVat(items));
        assertAmount("1", roundedTotal);
    }

    @Test
    void vatByTypeOfM2Collections() {
        Map<ProductType, BigDecimal> vat = InventoryReport.vatByType(TestProducts.m2Collections());

        assertEquals(List.of(ProductType.FOOD, ProductType.CROCKERY, ProductType.ELECTRONICS), List.copyOf(vat.keySet()));
        assertAmount("18750", vat.get(ProductType.FOOD));
        assertAmount("720000", vat.get(ProductType.CROCKERY));
        assertAmount("660000", vat.get(ProductType.ELECTRONICS));
    }

    @Test
    void vatByTypeSumsRoundedLinesAndKeepsEmptyTypes() {
        List<Product> items = List.of(
            TestProducts.of("F03", "Candy", 1, "10"),
            TestProducts.of("F04", "Gum", 1, "10")
        );

        Map<ProductType, BigDecimal> vat = InventoryReport.vatByType(items);

        assertAmount("2", vat.get(ProductType.FOOD));
        assertAmount("0", vat.get(ProductType.CROCKERY));
        assertAmount("0", vat.get(ProductType.ELECTRONICS));
    }
}
