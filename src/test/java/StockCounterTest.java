import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StockCounterTest {

    @Test
    void twoThreadsAddingTenThousandEachGiveTwentyThousand() throws InterruptedException {
        StockCounter milk = new StockCounter(0);
        StockRaceDemo.runTwoCounters(() -> milk.addStock(1));
        assertEquals(20_000, milk.getQuantity());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void addStockRejectsNonPositiveAmountWithoutChange(int amount) {
        StockCounter milk = new StockCounter(5);
        assertThrows(IllegalArgumentException.class, () -> milk.addStock(amount));
        assertEquals(5, milk.getQuantity());
    }

    @Test
    void addStockOverflowThrowsWithoutChange() {
        StockCounter milk = new StockCounter(Integer.MAX_VALUE);
        assertThrows(ArithmeticException.class, () -> milk.addStock(1));
        assertEquals(Integer.MAX_VALUE, milk.getQuantity());
    }
}
