public interface Ledger {
    void add(String code, int amount);

    boolean remove(String code, int amount);

    int getQuantity(String code);
}
