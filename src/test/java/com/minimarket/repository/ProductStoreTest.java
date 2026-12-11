package com.minimarket.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        store.add(new Product("F01", "Sữa tươi", 20, new BigDecimal("32000")));
        store.add(new Product("C01", "Bát sứ", 0, new BigDecimal("45000")));
        store.add(new Product("E01", "Nồi cơm điện", 7, new BigDecimal("1500000")));
    }

    @Test
    void keepsInsertionOrder() {
        Product[] items = store.getAll();

        assertEquals(3, items.length);
        assertEquals("F01", items[0].getCode());
        assertEquals("C01", items[1].getCode());
        assertEquals("E01", items[2].getCode());
    }

    @Test
    void addsNewProduct() {
        store.add(new Product("F02", "Bánh mì", 5, new BigDecimal("15000")));

        assertEquals(4, store.size());
        assertEquals("F02", store.findByCode("F02").getCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {"F01", "f01", " f01 "})
    void rejectsDuplicateCodeAfterNormalization(String code) {
        Product duplicate = new Product(code, "Sữa chua", 1, new BigDecimal("10000"));

        assertThrows(IllegalArgumentException.class, () -> store.add(duplicate));
        assertEquals(3, store.size());
        assertEquals("Sữa tươi", store.findByCode("F01").getName());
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
        assertThrows(IllegalStateException.class,
                () -> full.add(new Product("C01", "Bát sứ", 1, new BigDecimal("45000"))));
        assertEquals(ProductStore.CAPACITY, full.size());
        assertNull(full.findByCode("C01"));
    }

    @Test
    void findsByNormalizedCode() {
        Product bowl = store.findByCode(" c01 ");

        assertEquals("C01", bowl.getCode());
        assertEquals("Bát sứ", bowl.getName());
        assertSame(bowl, store.findByCode("C01"));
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
        Product[] items = store.getAll();
        items[0] = null;

        assertEquals("F01", store.getAll()[0].getCode());
        assertEquals(3, store.size());
    }
}
