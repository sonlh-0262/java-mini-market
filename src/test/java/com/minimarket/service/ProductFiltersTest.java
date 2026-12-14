package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.TestProducts;
import com.minimarket.model.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProductFiltersTest {

    private static List<String> codes(List<Product> products) {
        return products.stream().map(Product::getCode).toList();
    }

    @Test
    void lowStockOfM2Collections() {
        List<Product> result = CollectionUtils.filter(TestProducts.m2Collections(), ProductFilters.LOW_STOCK);

        assertEquals(List.of("F02", "E01", "E02"), codes(result));
    }

    @Test
    void expiredOfM2CollectionsOnFixedDay() {
        List<Product> result = CollectionUtils.filter(TestProducts.m2Collections(),
                ProductFilters.expired(TestProducts.TODAY));

        assertEquals(List.of("F02"), codes(result));
    }

    @Test
    void lowStockElectronicsOfM2Collections() {
        List<Product> result = CollectionUtils.filter(TestProducts.m2Collections(),
                ProductFilters.ELECTRONICS.and(ProductFilters.LOW_STOCK));

        assertEquals(List.of("E01", "E02"), codes(result));
    }

    @Test
    void lowStockExcludesZeroAndTen() {
        assertFalse(ProductFilters.LOW_STOCK.test(TestProducts.of("F01", "Hết hàng", 0, "1000")));
        assertTrue(ProductFilters.LOW_STOCK.test(TestProducts.of("F02", "Một", 1, "1000")));
        assertTrue(ProductFilters.LOW_STOCK.test(TestProducts.of("F03", "Chín", 9, "1000")));
        assertFalse(ProductFilters.LOW_STOCK.test(TestProducts.of("F04", "Mười", 10, "1000")));
    }

    @Test
    void expiryDayItselfIsNotExpired() {
        Product milk = TestProducts.food("F01", "Sữa", 1, new BigDecimal("1000"), TestProducts.TODAY);

        assertFalse(ProductFilters.expired(TestProducts.TODAY).test(milk));
        assertTrue(ProductFilters.expired(TestProducts.TODAY.plusDays(1)).test(milk));
    }

    @Test
    void expiredNeverMatchesNonFood() {
        List<Product> result = CollectionUtils.filter(TestProducts.m2Collections(),
                ProductFilters.expired(LocalDate.of(2099, 1, 1)));

        assertEquals(List.of("F01", "F02"), codes(result));
    }
}
