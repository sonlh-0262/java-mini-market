import java.util.concurrent.atomic.AtomicInteger;

public class StockSaleDemo {
    public static void main(String[] args) throws InterruptedException {
        StockCounter milk = new StockCounter(100);
        StockCounters counters = new StockCounters();
        int successes = sellConcurrently(milk, counters, 60);
        System.out.println("Thành công: " + successes);
        System.out.println("Tồn cuối: " + milk.getQuantity());
        System.out.println("nhập=" + counters.getImportCount() + ", xuất=" + counters.getExportCount());
    }

    static int sellConcurrently(StockCounter stock, StockCounters counters, int amount) throws InterruptedException {
        AtomicInteger successes = new AtomicInteger();
        Runnable saleTask = () -> {
            if (stock.removeStock(amount)) {
                successes.incrementAndGet();
                counters.incExport();
            } else {
                System.out.println(Thread.currentThread().getName() + ": Không đủ hàng");
            }
        };
        Thread counter1 = new Thread(saleTask, "quay-1");
        Thread counter2 = new Thread(saleTask, "quay-2");
        counter1.start();
        counter2.start();
        counter1.join();
        counter2.join();
        return successes.get();
    }
}
