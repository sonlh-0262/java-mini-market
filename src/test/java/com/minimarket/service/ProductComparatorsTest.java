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

    private static List<String> sortedCodes(Comparator<Product> comparator) {
        List<Product> products = new ArrayList<>(TestProducts.m2Collections());
        products.sort(comparator);
        return products.stream().map(Product::getCode).toList();
    }

    @Test
    void byCodeMatchesBai5Output() {
        assertEquals(List.of("C01", "E01", "E02", "F01", "F02"), sortedCodes(ProductComparators.BY_CODE));
    }

    @Test
    void byPriceDescMatchesBai5Output() {
        assertEquals(List.of("E01", "E02", "C01", "F01", "F02"), sortedCodes(ProductComparators.BY_PRICE_DESC));
    }

    @Test
    void byQuantityMatchesBai5Output() {
        assertEquals(List.of("E01", "F02", "E02", "F01", "C01"), sortedCodes(ProductComparators.BY_QUANTITY));
    }

    @Test
    void treeSetByPriceOnlyDropsProductWithSamePrice() {
        assertEquals(5, treeSetSize(ProductComparators.BY_PRICE));
    }

    @Test
    void treeSetByPriceThenCodeKeepsAllProducts() {
        assertEquals(6, treeSetSize(ProductComparators.BY_PRICE_THEN_CODE));
    }

    @Test
    void byNameIgnoresCase() {
        List<Product> products = new ArrayList<>(List.of(
            TestProducts.of("F01", "sữa tươi", 1, "1000"),
            TestProducts.of("F02", "Bánh mì", 1, "1000"),
            TestProducts.of("C01", "Đĩa sứ", 1, "1000"),
            TestProducts.of("E01", "Quạt", 1, "1000")
        ));

        products.sort(ProductComparators.BY_NAME);

        assertEquals(List.of("F02", "E01", "F01", "C01"), products.stream().map(Product::getCode).toList());
    }
}
