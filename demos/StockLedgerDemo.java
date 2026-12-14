import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class StockLedgerDemo {
    static final String CODE = "F01";
    static final int INITIAL = 100;
    static final int TASKS = 5000;

    record LedgerResult(int importOk, int exportOk, int exportRejected, int finalQuantity) {
        boolean invariantHolds() {
            return finalQuantity == INITIAL + importOk - exportOk && finalQuantity >= 0;
        }
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        print("ConcurrentHashMap", run(new StockLedger(Map.of(CODE, INITIAL))));
        for (int i = 1; i <= 5; i++) {
            print("UNSAFE lần " + i, run(new UnsafeStockLedger(Map.of(CODE, INITIAL))));
        }
    }

    static LedgerResult run(Ledger ledger) throws InterruptedException, ExecutionException {
        List<Future<?>> imports = new ArrayList<>();
        List<Future<Boolean>> exports = new ArrayList<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < TASKS; i++) {
                imports.add(executor.submit(() -> ledger.add(CODE, 1)));
                exports.add(executor.submit(() -> ledger.remove(CODE, 1)));
            }
        }
        int importOk = 0;
        for (Future<?> f : imports) {
            f.get();
            importOk++;
        }
        int exportOk = 0;
        int exportRejected = 0;
        for (Future<Boolean> f : exports) {
            if (f.get()) {
                exportOk++;
            } else {
                exportRejected++;
            }
        }
        return new LedgerResult(importOk, exportOk, exportRejected, ledger.getQuantity(CODE));
    }

    static void print(String label, LedgerResult r) {
        System.out.println(label + ": nhập=" + r.importOk() + ", xuất=" + r.exportOk()
                + ", từ chối=" + r.exportRejected() + ", tồn cuối=" + r.finalQuantity()
                + ", invariant " + (r.invariantHolds() ? "đúng" : "SAI"));
    }
}
