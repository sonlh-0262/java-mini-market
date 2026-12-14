package com.minimarket.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.TestProducts;
import com.minimarket.model.Product;
import java.util.Comparator;
import java.util.List;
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
        store.add(TestProducts.of("F01", "Sữa tươi Vinamilk", 20, "32000"));
        store.add(TestProducts.of("C01", "Bát sứ Minh Long", 0, "45000"));
        store.add(TestProducts.of("E01", "Nồi cơm điện", 7, "1500000"));
    }

    private static List<String> codes(List<Product> products) {
        return products.stream().map(Product::getCode).toList();
    }

    private static ProductStore m2CollectionsStore() {
        ProductStore fresh = new ProductStore();
        for (Product product : TestProducts.m2Collections()) {
            assertTrue(fresh.add(product));
        }
        return fresh;
    }

    @Test
    void keepsInsertionOrder() {
        assertEquals(List.of("F01", "C01", "E01"), codes(store.getAll()));
    }

    @Test
    void addsNewProduct() {
        assertTrue(store.add(TestProducts.of("F02", "Bánh mì", 5, "15000")));

        assertEquals(4, store.size());
        assertEquals("F02", store.findByCode("F02").getCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {"F01", "f01", " f01 "})
    void rejectsDuplicateCodeAfterNormalization(String code) {
        Product duplicate = TestProducts.of(code, "Sữa chua", 1, "10000");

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
    void keepsOrderOfManyProducts() {
        ProductStore growing = new ProductStore();

        for (int i = 1; i <= 10; i++) {
            assertTrue(growing.add(TestProducts.of(String.format(Locale.ROOT, "F%02d", i), "Hàng " + i, 1, "1000")));
        }

        assertEquals(10, growing.size());
        assertEquals("F01", growing.getAll().get(0).getCode());
        assertEquals("F10", growing.getAll().get(9).getCode());
    }

    @Test
    void removesMiddleAndKeepsOrder() {
        assertTrue(store.remove(" c01 "));

        assertEquals(List.of("F01", "E01"), codes(store.getAll()));
        assertNull(store.findByCode("C01"));
    }

    @Test
    void removesFirstAndLast() {
        assertTrue(store.remove("F01"));
        assertEquals(List.of("C01", "E01"), codes(store.getAll()));

        assertTrue(store.remove("E01"));
        assertEquals(List.of("C01"), codes(store.getAll()));
    }

    @Test
    void removeThenAddPutsProductAtEnd() {
        store.remove("C01");

        assertTrue(store.add(TestProducts.of("C01", "Bát mới", 1, "1000")));
        assertEquals(List.of("F01", "E01", "C01"), codes(store.getAll()));
    }

    @Test
    void removeMissingCodeKeepsStore() {
        assertFalse(store.remove("F99"));

        assertEquals(List.of("F01", "C01", "E01"), codes(store.getAll()));
    }

    @Test
    void removeInvalidCodeThrowsAndKeepsStore() {
        assertThrows(IllegalArgumentException.class, () -> store.remove("X1"));

        assertEquals(List.of("F01", "C01", "E01"), codes(store.getAll()));
    }

    @Test
    void tenProductsRemoveMiddleThenSortCopyByCode() {
        ProductStore fresh = new ProductStore();
        String[] codes = {"F03", "E02", "C02", "F01", "E01", "C03", "F02", "C01", "E03", "F04"};
        for (String code : codes) {
            assertTrue(fresh.add(TestProducts.of(code, "Hàng " + code, 1, "1000")));
        }

        assertTrue(fresh.remove("C03"));
        assertEquals(List.of("F03", "E02", "C02", "F01", "E01", "F02", "C01", "E03", "F04"), codes(fresh.getAll()));

        List<Product> sorted = fresh.getAll();
        sorted.sort(Comparator.comparing(Product::getCode));

        assertEquals(List.of("C01", "C02", "E01", "E02", "E03", "F01", "F02", "F03", "F04"), codes(sorted));
        assertEquals("F03", fresh.getAll().get(0).getCode());
    }

    @Test
    void m2CollectionsRemoveF02AddDuplicateE01FindE99() {
        ProductStore fresh = m2CollectionsStore();

        assertTrue(fresh.remove("F02"));
        assertFalse(fresh.add(TestProducts.of("E01", "Nồi cơm điện", 1, "1500000")));

        assertEquals(List.of("F01", "C01", "E01", "E02"), codes(fresh.getAll()));
        assertNull(fresh.findByCode("E99"));
    }

    @Test
    void removingF02DoesNotAffectFreshFixture() {
        m2CollectionsStore().remove("F02");

        assertEquals("F02", m2CollectionsStore().findByCode("F02").getCode());
    }

    @Test
    void findsByNormalizedCode() {
        Product bowl = store.findByCode(" c01 ");

        assertEquals("C01", bowl.getCode());
        assertEquals("Bát sứ Minh Long", bowl.getName());
        assertSame(bowl, store.findByCode("C01"));
    }

    @Test
    void newStoreKeepsTwoProductsAfterLowercaseDuplicate() {
        ProductStore fresh = new ProductStore();

        assertTrue(fresh.add(TestProducts.of("F01", "Sữa tươi Vinamilk", 12, "32000")));
        assertTrue(fresh.add(TestProducts.of("C01", "Bát sứ Minh Long", 60, "45000")));
        assertFalse(fresh.add(TestProducts.of("f01", "Sữa chua", 5, "10000")));

        assertEquals(List.of("F01", "C01"), codes(fresh.getAll()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"SỮA", "sữa", "  sữa   TƯƠI ", "vinamilk"})
    void findsByNameIgnoringCaseAndSpaces(String keyword) {
        assertEquals(List.of("F01"), codes(store.findByName(keyword)));
    }

    @Test
    void findByNameReturnsAllMatchesInOrder() {
        store.add(TestProducts.of("F02", "Sữa chua", 5, "10000"));

        assertEquals(List.of("F01", "F02"), codes(store.findByName("sữa")));
    }

    @Test
    void findByNameReturnsEmptyListWhenNothingMatches() {
        assertTrue(store.findByName("bánh").isEmpty());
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
    void getAllReturnsCopy() {
        store.getAll().clear();

        assertEquals(List.of("F01", "C01", "E01"), codes(store.getAll()));
        assertEquals(3, store.size());
    }
}
