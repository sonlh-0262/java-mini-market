package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.TestProducts;
import com.minimarket.model.Product;
import com.minimarket.model.ProductType;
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

    @Test
    void expiringWithinSevenDaysIncludesTodayAndDaySevenOnly() {
        List<Product> items = List.of(
            TestProducts.food("F01", "Hạn hôm nay", 1, BigDecimal.ONE, LocalDate.of(2026, 10, 12)),
            TestProducts.food("F02", "Hạn ngày thứ 7", 1, BigDecimal.ONE, LocalDate.of(2026, 10, 19)),
            TestProducts.food("F03", "Hạn ngày thứ 8", 1, BigDecimal.ONE, LocalDate.of(2026, 10, 20)),
            TestProducts.food("F04", "Đã hết hạn", 1, BigDecimal.ONE, LocalDate.of(2026, 10, 11)),
            TestProducts.crockery("C01", "Bát", 1, BigDecimal.ONE, LocalDate.of(2026, 10, 12)),
            TestProducts.electronics("E01", "Quạt", 1, BigDecimal.ONE)
        );

        List<Product> result = CollectionUtils.filter(items, ProductFilters.expiringWithinSevenDays(TestProducts.TODAY));

        assertEquals(List.of("F01", "F02"), codes(result));
    }

    @Test
    void ofTypeKeepsOnlyThatType() {
        List<Product> items = TestProducts.m2Collections();

        assertEquals(List.of("F01", "F02"), codes(CollectionUtils.filter(items, ProductFilters.ofType(ProductType.FOOD))));
        assertEquals(List.of("C01"), codes(CollectionUtils.filter(items, ProductFilters.ofType(ProductType.CROCKERY))));
        assertEquals(List.of("E01", "E02"),
                codes(CollectionUtils.filter(items, ProductFilters.ofType(ProductType.ELECTRONICS))));
    }
}
