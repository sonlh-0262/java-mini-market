package com.minimarket.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.model.Product;
import java.math.BigDecimal;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProductStoreTest {
    private ProductStore store;

    @BeforeEach
    void loadM1MenuFixture() {
        store = new ProductStore();
        store.add(new Product("F01", "Sữa tươi Vinamilk", 20, new BigDecimal("32000")));
        store.add(new Product("C01", "Bát sứ Minh Long", 0, new BigDecimal("45000")));
        store.add(new Product("E01", "Nồi cơm điện", 7, new BigDecimal("1500000")));
    }

    @Test
    void keepsInsertionOrder() {
        Product[] items = store.toArray();

        assertEquals(3, items.length);
        assertEquals("F01", items[0].getCode());
        assertEquals("C01", items[1].getCode());
        assertEquals("E01", items[2].getCode());
    }

    @Test
    void addsNewProduct() {
        assertTrue(store.add(new Product("F02", "Bánh mì", 5, new BigDecimal("15000"))));

        assertEquals(4, store.size());
        assertEquals("F02", store.findByCode("F02").getCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {"F01", "f01", " f01 "})
    void rejectsDuplicateCodeAfterNormalization(String code) {
        Product duplicate = new Product(code, "Sữa chua", 1, new BigDecimal("10000"));

        assertFalse(store.add(duplicate));
        assertEquals(3, store.size());
        assertEquals("Sữa tươi Vinamilk", store.findByCode("F01").getName());
    }

    @Test
    void rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> store.add(null));
        assertEquals(3, store.size());
    }

    @Test
    void growsByDoublingWhenFull() {
        ProductStore growing = new ProductStore();
        assertEquals(ProductStore.INITIAL_CAPACITY, growing.capacity());

        for (int i = 1; i <= 10; i++) {
            assertTrue(growing.add(new Product(String.format(Locale.ROOT, "F%02d", i), "Hàng " + i, 1,
                    new BigDecimal("1000"))));
        }

        assertEquals(10, growing.size());
        assertEquals(16, growing.capacity());
        assertEquals("F01", growing.toArray()[0].getCode());
        assertEquals("F10", growing.toArray()[9].getCode());
    }

    @Test
    void duplicateDoesNotGrowStore() {
        ProductStore fresh = new ProductStore();
        for (int i = 1; i <= ProductStore.INITIAL_CAPACITY; i++) {
            fresh.add(new Product(String.format(Locale.ROOT, "F%02d", i), "Hàng " + i, 1, new BigDecimal("1000")));
        }

        assertFalse(fresh.add(new Product("f01", "Trùng", 1, new BigDecimal("1000"))));
        assertEquals(ProductStore.INITIAL_CAPACITY, fresh.size());
        assertEquals(ProductStore.INITIAL_CAPACITY, fresh.capacity());
    }

    @Test
    void removesMiddleAndKeepsOrderWithoutNull() {
        assertTrue(store.remove(" c01 "));

        assertCodes(store.toArray(), "F01", "E01");
        assertNull(store.findByCode("C01"));
    }

    @Test
    void removesFirstAndLast() {
        assertTrue(store.remove("F01"));
        assertCodes(store.toArray(), "C01", "E01");

        assertTrue(store.remove("E01"));
        assertCodes(store.toArray(), "C01");
    }

    @Test
    void removeThenAddReusesFreedSlot() {
        store.remove("C01");

        assertTrue(store.add(new Product("C01", "Bát mới", 1, new BigDecimal("1000"))));
        assertCodes(store.toArray(), "F01", "E01", "C01");
    }

    @Test
    void removeMissingCodeKeepsStore() {
        assertFalse(store.remove("F99"));

        assertCodes(store.toArray(), "F01", "C01", "E01");
    }

    @Test
    void removeInvalidCodeThrowsAndKeepsStore() {
        assertThrows(IllegalArgumentException.class, () -> store.remove("X1"));

        assertCodes(store.toArray(), "F01", "C01", "E01");
    }

    @Test
    void tenProductsRemoveMiddleThenSortByCode() {
        ProductStore fresh = new ProductStore();
        String[] codes = {"F03", "E02", "C02", "F01", "E01", "C03", "F02", "C01", "E03", "F04"};
        for (String code : codes) {
            assertTrue(fresh.add(new Product(code, "Hàng " + code, 1, new BigDecimal("1000"))));
        }

        assertTrue(fresh.remove("C03"));
        assertCodes(fresh.toArray(), "F03", "E02", "C02", "F01", "E01", "F02", "C01", "E03", "F04");

        fresh.sortByCode();
        assertCodes(fresh.toArray(), "C01", "C02", "E01", "E02", "E03", "F01", "F02", "F03", "F04");
    }

    @Test
    void sortByCodeOnEmptyStoreDoesNothing() {
        ProductStore empty = new ProductStore();

        empty.sortByCode();

        assertEquals(0, empty.toArray().length);
    }

    private static void assertCodes(Product[] items, String... expected) {
        assertEquals(expected.length, items.length);
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], items[i].getCode());
        }
    }

    @Test
    void findsByNormalizedCode() {
        Product bowl = store.findByCode(" c01 ");

        assertEquals("C01", bowl.getCode());
        assertEquals("Bát sứ Minh Long", bowl.getName());
        assertSame(bowl, store.findByCode("C01"));
    }

    @Test
    void indexOfUsesNormalizedCode() {
        assertEquals(0, store.indexOf(" f01 "));
        assertEquals(2, store.indexOf("e01"));
        assertEquals(-1, store.indexOf("F02"));
    }

    @Test
    void newStoreKeepsTwoProductsAfterLowercaseDuplicate() {
        ProductStore fresh = new ProductStore();

        assertTrue(fresh.add(new Product("F01", "Sữa tươi Vinamilk", 12, new BigDecimal("32000"))));
        assertTrue(fresh.add(new Product("C01", "Bát sứ Minh Long", 60, new BigDecimal("45000"))));
        assertFalse(fresh.add(new Product("f01", "Sữa chua", 5, new BigDecimal("10000"))));

        Product[] items = fresh.toArray();
        assertEquals(2, items.length);
        assertEquals("F01", items[0].getCode());
        assertEquals("C01", items[1].getCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {"SỮA", "sữa", "  sữa   TƯƠI ", "vinamilk"})
    void findsByNameIgnoringCaseAndSpaces(String keyword) {
        Product[] matches = store.findByName(keyword);

        assertEquals(1, matches.length);
        assertEquals("F01", matches[0].getCode());
    }

    @Test
    void findByNameReturnsAllMatchesInOrder() {
        store.add(new Product("F02", "Sữa chua", 5, new BigDecimal("10000")));

        Product[] matches = store.findByName("sữa");

        assertEquals(2, matches.length);
        assertEquals("F01", matches[0].getCode());
        assertEquals("F02", matches[1].getCode());
    }

    @Test
    void findByNameReturnsEmptyArrayWhenNothingMatches() {
        assertEquals(0, store.findByName("bánh").length);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void findByNameRejectsBlankKeyword(String keyword) {
        assertThrows(IllegalArgumentException.class, () -> store.findByName(keyword));
    }

    @Test
    void findByNameRejectsNullKeyword() {
        assertThrows(IllegalArgumentException.class, () -> store.findByName(null));
    }

    @Test
    void returnsNullForValidMissingCode() {
        assertNull(store.findByCode("E99"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"X01", "F1", "", "   "})
    void rejectsInvalidCodeOnFind(String code) {
        assertThrows(IllegalArgumentException.class, () -> store.findByCode(code));
    }

    @Test
    void rejectsNullCodeOnFind() {
        assertThrows(IllegalArgumentException.class, () -> store.findByCode(null));
    }

    @Test
    void toArrayReturnsCopy() {
        Product[] items = store.toArray();
        items[0] = null;

        assertEquals("F01", store.toArray()[0].getCode());
        assertEquals(3, store.size());
    }
}
