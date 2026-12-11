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
    void rejectsWhenFull() {
        ProductStore full = new ProductStore();
        for (int i = 0; i < ProductStore.CAPACITY; i++) {
            full.add(new Product(String.format(Locale.ROOT, "F%02d", i), "Hàng " + i, 1, new BigDecimal("1000")));
        }

        assertTrue(full.isFull());
        assertFalse(full.add(new Product("C01", "Bát sứ", 1, new BigDecimal("45000"))));
        assertEquals(ProductStore.CAPACITY, full.size());
        assertNull(full.findByCode("C01"));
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
