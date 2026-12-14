public final class StockCounter {
    private int quantity;

    public StockCounter(int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Tồn ban đầu phải >= 0");
        this.quantity = quantity;
    }

    public synchronized void addStock(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Lượng nhập phải > 0");
        quantity = Math.addExact(quantity, amount);
    }

    public synchronized boolean removeStock(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Lượng xuất phải > 0");
        if (amount > quantity) return false;
        quantity -= amount;
        return true;
    }

    public synchronized int getQuantity() {
        return quantity;
    }
}
