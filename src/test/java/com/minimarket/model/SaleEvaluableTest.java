package com.minimarket.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.minimarket.TestProducts;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class SaleEvaluableTest {

    private static String[] evaluate(LocalDate today) {
        SaleEvaluable[] items = TestProducts.m2Collections();
        String[] labels = new String[items.length];
        for (int i = 0; i < items.length; i++) {
            labels[i] = items[i].evaluateSale(today);
        }
        return labels;
    }

    @Test
    void saleReportOfM2CollectionsFixture() {
        String[] labels = evaluate(TestProducts.TODAY);

        assertEquals(Product.NORMAL, labels[0]);
        assertEquals(Product.HARD_TO_SELL, labels[1]);
        assertEquals(Product.SLOW_SELLING, labels[2]);
        assertEquals(Product.SELLS_WELL, labels[3]);
        assertEquals(Product.NORMAL, labels[4]);
    }

    @Test
    void freshMilkBecomesHardToSellAfterExpiry() {
        String[] labels = evaluate(LocalDate.of(2026, 10, 25));

        assertEquals(Product.HARD_TO_SELL, labels[0]);
    }
}
