package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.minimarket.TestProducts;
import com.minimarket.model.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

class ProductComparatorsTest {

    private static List<Product> sixProducts() {
        List<Product> products = new ArrayList<>(TestProducts.m2Collections());
        products.add(TestProducts.food("F03", "Bánh quy", 20, new BigDecimal("30000"), LocalDate.of(2027, 3, 1)));
        return products;
    }

    private static int treeSetSize(Comparator<Product> comparator) {
        Set<Product> set = new TreeSet<>(comparator);
        set.addAll(sixProducts());
        return set.size();
    }

    @Test
    void reportSortsByTypeThenPriceDescendingThenCode() {
        List<Product> products = sixProducts();

        products.sort(ProductComparators.REPORT);

        assertEquals(List.of("C01", "E01", "E02", "F01", "F03", "F02"),
                products.stream().map(Product::getCode).toList());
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
