package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.minimarket.TestProducts;
import com.minimarket.model.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

class ProductComparatorsTest {

    private static Product[] sixProducts() {
        Product[] products = Arrays.copyOf(TestProducts.m2Collections(), 6);
        products[5] = TestProducts.food("F03", "Bánh quy", 20, new BigDecimal("30000"), LocalDate.of(2027, 3, 1));
        return products;
    }

    private static int treeSetSize(Comparator<Product> comparator) {
        Set<Product> set = new TreeSet<>(comparator);
        set.addAll(Arrays.asList(sixProducts()));
        return set.size();
    }

    @Test
    void reportSortsByTypeThenPriceDescendingThenCode() {
        Product[] products = sixProducts();

        Arrays.sort(products, ProductComparators.REPORT);

        String[] codes = new String[products.length];
        for (int i = 0; i < products.length; i++) {
            codes[i] = products[i].getCode();
        }
        assertArrayEquals(new String[] {"C01", "E01", "E02", "F01", "F03", "F02"}, codes);
    }

    @Test
    void treeSetByPriceOnlyDropsProductWithSamePrice() {
        assertEquals(5, treeSetSize(ProductComparators.BY_PRICE));
    }

    @Test
    void treeSetByPriceThenCodeKeepsAllProducts() {
        assertEquals(6, treeSetSize(ProductComparators.BY_PRICE_THEN_CODE));
    }
}
