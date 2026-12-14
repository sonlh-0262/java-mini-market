import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.ReentrantLock;

public class LockOrderDemo {
    static final Duration TIMEOUT = Duration.ofSeconds(1);

    public static void main(String[] args) throws InterruptedException {
        System.out.println("A→B và B→A: " + run(false));
        System.out.println("Cùng thứ tự A→B: " + run(true));
    }

    static List<String> run(boolean sameOrder) throws InterruptedException {
        ReentrantLock lockA = new ReentrantLock();
        ReentrantLock lockB = new ReentrantLock();
        CountDownLatch holdingFirst = new CountDownLatch(sameOrder ? 1 : 2);
        Thread worker1 = new Thread(() -> lockBoth(lockA, lockB, holdingFirst), "worker-1");
        Thread worker2 = sameOrder
                ? new Thread(() -> lockBoth(lockA, lockB, holdingFirst), "worker-2")
                : new Thread(() -> lockBoth(lockB, lockA, holdingFirst), "worker-2");
        worker1.start();
        worker2.start();
        worker1.join(TIMEOUT);
        worker2.join(TIMEOUT);
        List<String> waitFor = deadlockedThreads();
        worker1.interrupt();
        worker2.interrupt();
        worker1.join();
        worker2.join();
        return waitFor;
    }

    static void lockBoth(ReentrantLock first, ReentrantLock second, CountDownLatch holdingFirst) {
        try {
            first.lockInterruptibly();
            try {
                holdingFirst.countDown();
                holdingFirst.await();
                second.lockInterruptibly();
                second.unlock();
            } finally {
                first.unlock();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static List<String> deadlockedThreads() {
        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        long[] ids = bean.findDeadlockedThreads();
        List<String> lines = new ArrayList<>();
        if (ids == null) return lines;
        for (ThreadInfo info : bean.getThreadInfo(ids)) {
            lines.add(info.getThreadName() + " chờ " + info.getLockName() + " do " + info.getLockOwnerName() + " giữ");
        }
        return lines;
    }
}
