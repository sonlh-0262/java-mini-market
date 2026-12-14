import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Timeout(10)
class StockLedgerTest {

    @Test
    void fiveThousandImportsAndExportsOnVirtualThreadsKeepInvariant() throws Exception {
        StockLedgerDemo.LedgerResult r = StockLedgerDemo.run(new StockLedger(Map.of("F01", 100)));
        assertEquals(5000, r.importOk());
        assertEquals(5000, r.exportOk() + r.exportRejected());
        assertEquals(100 + 5000 - r.exportOk(), r.finalQuantity());
        assertTrue(r.finalQuantity() >= 0);
    }

    @Test
    void removeReturnsTrueOnlyWhenEnoughStock() {
        StockLedger ledger = new StockLedger(Map.of("F01", 1));
        assertFalse(ledger.remove("F01", 2));
        assertEquals(1, ledger.getQuantity("F01"));
        assertTrue(ledger.remove("F01", 1));
        assertEquals(0, ledger.getQuantity("F01"));
        assertFalse(ledger.remove("F01", 1));
        assertEquals(0, ledger.getQuantity("F01"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void nonPositiveAmountIsRejectedWithoutChange(int amount) {
        StockLedger ledger = new StockLedger(Map.of("F01", 100));
        assertThrows(IllegalArgumentException.class, () -> ledger.add("F01", amount));
        assertThrows(IllegalArgumentException.class, () -> ledger.remove("F01", amount));
        assertEquals(100, ledger.getQuantity("F01"));
    }

    @Test
    void addOverflowThrowsWithoutChange() {
        StockLedger ledger = new StockLedger(Map.of("F01", Integer.MAX_VALUE));
        assertThrows(ArithmeticException.class, () -> ledger.add("F01", 1));
        assertEquals(Integer.MAX_VALUE, ledger.getQuantity("F01"));
    }

    @Test
    void unsafeGetPutLosesUpdateWhenBothWorkersReadBeforeWriting() throws Exception {
        UnsafeStockLedger ledger = new UnsafeStockLedger(Map.of("F01", 100), awaitBoth(new CyclicBarrier(2)));
        runTwice(() -> {
            ledger.add("F01", 1);
            return true;
        });
        assertEquals(101, ledger.getQuantity("F01"));
    }

    @Test
    void unsafeGetPutSellsLastItemTwice() throws Exception {
        UnsafeStockLedger ledger = new UnsafeStockLedger(Map.of("F01", 1), awaitBoth(new CyclicBarrier(2)));
        int sold = runTwice(() -> ledger.remove("F01", 1));
        assertEquals(2, sold);
        assertEquals(0, ledger.getQuantity("F01"));
    }

    @Test
    void ledgerKeepsBothImportsWhenWorkersStartTogether() throws Exception {
        StockLedger ledger = new StockLedger(Map.of("F01", 100));
        runTwice(() -> {
            ledger.add("F01", 1);
            return true;
        });
        assertEquals(102, ledger.getQuantity("F01"));
    }

    @Test
    void ledgerSellsLastItemOnceWhenWorkersStartTogether() throws Exception {
        StockLedger ledger = new StockLedger(Map.of("F01", 1));
        int sold = runTwice(() -> ledger.remove("F01", 1));
        assertEquals(1, sold);
        assertEquals(0, ledger.getQuantity("F01"));
    }

    private static Runnable awaitBoth(CyclicBarrier barrier) {
        return () -> {
            try {
                barrier.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException | BrokenBarrierException | TimeoutException e) {
                throw new IllegalStateException(e);
            }
        };
    }

    private static int runTwice(Callable<Boolean> task) throws InterruptedException, ExecutionException {
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<Boolean> first = executor.submit(() -> {
                start.await();
                return task.call();
            });
            Future<Boolean> second = executor.submit(() -> {
                start.await();
                return task.call();
            });
            start.countDown();
            return (first.get() ? 1 : 0) + (second.get() ? 1 : 0);
        }
    }
}
