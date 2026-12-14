import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class UnsafeStockLedger implements Ledger {
    private final ConcurrentHashMap<String, Integer> stock;
    private final Runnable afterRead;

    public UnsafeStockLedger(Map<String, Integer> initial) {
        this(initial, () -> { });
    }

    public UnsafeStockLedger(Map<String, Integer> initial, Runnable afterRead) {
        stock = new ConcurrentHashMap<>(initial);
        this.afterRead = afterRead;
    }

    @Override
    public void add(String code, int amount) {
        int quantity = stock.get(code);
        afterRead.run();
        stock.put(code, quantity + amount);
    }

    @Override
    public boolean remove(String code, int amount) {
        int quantity = stock.get(code);
        afterRead.run();
        if (quantity < amount) return false;
        stock.put(code, quantity - amount);
        return true;
    }

    @Override
    public int getQuantity(String code) {
        return stock.get(code);
    }
}
