public class StockRaceDemo {
    public static void main(String[] args) throws InterruptedException {
        for (int run = 1; run <= 5; run++) {
            UnsafeStockCounter unsafe = new UnsafeStockCounter();
            runTwoCounters(() -> unsafe.addStock(1));
            System.out.println("UNSAFE lần " + run + ": " + unsafe.getQuantity());
        }
        StockCounter milk = new StockCounter(0);
        runTwoCounters(() -> milk.addStock(1));
        System.out.println("Tồn kho: " + milk.getQuantity());
    }

    static void runTwoCounters(Runnable addOne) throws InterruptedException {
        Runnable importTask = () -> {
            for (int i = 0; i < 10_000; i++) {
                addOne.run();
            }
        };
        Thread counter1 = new Thread(importTask, "quay-1");
        Thread counter2 = new Thread(importTask, "quay-2");
        counter1.start();
        counter2.start();
        counter1.join();
        counter2.join();
    }
}
