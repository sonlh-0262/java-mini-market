import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StockSaleTest {

    @Test
    void twoCountersSellingSixtyFromHundredGiveOneSuccess() throws InterruptedException {
        StockCounter milk = new StockCounter(100);
        StockCounters counters = new StockCounters();
        int successes = StockSaleDemo.sellConcurrently(milk, counters, 60);
        assertEquals(1, successes);
        assertEquals(40, milk.getQuantity());
        assertEquals(0, counters.getImportCount());
        assertEquals(1, counters.getExportCount());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void removeStockRejectsNonPositiveAmountWithoutChange(int amount) {
        StockCounter milk = new StockCounter(100);
        assertThrows(IllegalArgumentException.class, () -> milk.removeStock(amount));
        assertEquals(100, milk.getQuantity());
    }

    @Test
    void removeStockOverQuantityReturnsFalseWithoutChange() {
        StockCounter milk = new StockCounter(100);
        assertFalse(milk.removeStock(101));
        assertEquals(100, milk.getQuantity());
    }
}
