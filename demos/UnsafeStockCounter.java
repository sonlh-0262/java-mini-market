public final class UnsafeStockCounter {
    private int quantity;

    public void addStock(int amount) {
        quantity += amount;
    }

    public int getQuantity() {
        return quantity;
    }
}
