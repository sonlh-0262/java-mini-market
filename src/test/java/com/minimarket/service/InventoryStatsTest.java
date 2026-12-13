package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.TestProducts;
import com.minimarket.model.Product;
import com.minimarket.model.Taxable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class InventoryStatsTest {
    private static final List<Product> ITEMS = TestProducts.m2Collections();

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "actual: " + actual);
    }

    @Test
    void valueByTypeOfM2Collections() {
        Map<String, BigDecimal> values = InventoryStats.valueByType(ITEMS);

        assertEquals(List.of("Crockery", "Electronics", "Food"), List.copyOf(values.keySet()));
        assertAmount("7200000", values.get("Crockery"));
        assertAmount("6600000", values.get("Electronics"));
        assertAmount("375000", values.get("Food"));
    }

    @Test
    void valueByTypeMatchesLoop() {
        Map<String, BigDecimal> expected = new TreeMap<>();
        for (Product item : ITEMS) {
            String type = item.getClass().getSimpleName();
            expected.put(type, expected.getOrDefault(type, BigDecimal.ZERO).add(item.taxableValue()));
        }

        Map<String, BigDecimal> actual = InventoryStats.valueByType(ITEMS);

        assertEquals(expected.keySet(), actual.keySet());
        for (String type : expected.keySet()) {
            assertEquals(0, expected.get(type).compareTo(actual.get(type)), type);
        }
    }

    @Test
    void countBySaleOfM2CollectionsOnFixedDay() {
        Map<String, Long> counts = InventoryStats.countBySale(ITEMS, TestProducts.TODAY);

        assertEquals(List.of("bán chậm", "bán được", "bình thường", "khó bán"), List.copyOf(counts.keySet()));
        assertEquals(Map.of("bán chậm", 1L, "bán được", 1L, "bình thường", 2L, "khó bán", 1L), counts);
    }

    @Test
    void top3ByValueOfM2Collections() {
        List<String> codes = InventoryStats.top3ByValue(ITEMS).stream().map(Product::getCode).toList();

        assertEquals(List.of("C01", "E02", "E01"), codes);
    }

    @Test
    void top3ByValueMatchesLoop() {
        List<Product> sorted = new ArrayList<>(ITEMS);
        sorted.sort((a, b) -> b.taxableValue().compareTo(a.taxableValue()));

        assertEquals(sorted.subList(0, 3), InventoryStats.top3ByValue(ITEMS));
    }

    @Test
    void top3ByValueOfShortListReturnsAll() {
        List<Product> two = ITEMS.subList(0, 2);

        assertEquals(two, InventoryStats.top3ByValue(two));
    }

    @Test
    void totalVatStreamMatchesTaxableLoop() {
        BigDecimal stream = ITEMS.stream().map(Product::vatAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        assertAmount("1398750", Taxable.totalVat(ITEMS));
        assertEquals(0, stream.compareTo(Taxable.totalVat(ITEMS)));
    }

    @Test
    void emptyListGivesEmptyStats() {
        assertTrue(InventoryStats.valueByType(List.of()).isEmpty());
        assertTrue(InventoryStats.countBySale(List.of(), TestProducts.TODAY).isEmpty());
        assertTrue(InventoryStats.top3ByValue(List.of()).isEmpty());
    }
}
