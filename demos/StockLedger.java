import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class StockLedger implements Ledger {
    private final ConcurrentHashMap<String, Integer> stock;

    public StockLedger(Map<String, Integer> initial) {
        stock = new ConcurrentHashMap<>(initial);
    }

    @Override
    public void add(String code, int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Lượng nhập phải > 0");
        stock.merge(code, amount, Math::addExact);
    }

    @Override
    public boolean remove(String code, int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Lượng xuất phải > 0");
        boolean[] removed = {false};
        stock.computeIfPresent(code, (key, quantity) -> {
            if (quantity < amount) return quantity;
            removed[0] = true;
            return quantity - amount;
        });
        return removed[0];
    }

    @Override
    public int getQuantity(String code) {
        return stock.getOrDefault(code, 0);
    }
}
