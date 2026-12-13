package com.minimarket.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.TestProducts;
import com.minimarket.io.CsvFiles;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;
import com.minimarket.service.ProductService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

@Timeout(30)
class AutoSaverTest {
    private static final Duration INTERVAL = Duration.ofMillis(20);
    private static final Duration TIMEOUT = Duration.ofSeconds(2);

    @TempDir
    Path dir;

    private final List<String> messages = new CopyOnWriteArrayList<>();
    private final ProductService service = m2Service();

    private static ProductService m2Service() {
        Repository<Product> repo = new InMemoryRepository<>();
        repo.addAll(TestProducts.m2Collections());
        return new ProductService(repo);
    }

    @Test
    void savesPeriodicallyAndSavesFinalSnapshotAfterStop() throws Exception {
        Path file = dir.resolve("autosave.csv");
        CountDownLatch twoSaves = new CountDownLatch(2);
        AutoSaver saver = new AutoSaver(new SnapshotWriter(service), file, INTERVAL, message -> {
            messages.add(message);
            if (message.startsWith("[auto-save] Đã lưu")) {
                twoSaves.countDown();
            }
        });

        saver.start();
        assertTrue(twoSaves.await(10, TimeUnit.SECONDS));
        service.updateQuantity("F01", 5);

        assertTrue(saver.stop(TIMEOUT));
        assertTrue(saver.isTerminated());
        assertEquals("Đã lưu 5 mặt hàng vào " + file, messages.get(messages.size() - 1));
        assertEquals(15, CsvFiles.importProducts(file, TestProducts.TODAY).get(0).getQuantity());
    }

    @Test
    void failedSaveIsReportedScheduleKeepsRunningAndExitDoesNotClaimSaved() throws Exception {
        Path target = dir.resolve("autosave.csv");
        Files.createDirectories(target.resolve("busy"));
        CountDownLatch failed = new CountDownLatch(2);
        AutoSaver saver = new AutoSaver(new SnapshotWriter(service), target, INTERVAL, message -> {
            messages.add(message);
            if (message.startsWith("[auto-save] Lưu thất bại")) {
                failed.countDown();
            }
        });

        saver.start();
        assertTrue(failed.await(10, TimeUnit.SECONDS));

        assertFalse(saver.stop(TIMEOUT));
        assertTrue(saver.isTerminated());
        assertTrue(messages.get(messages.size() - 1).startsWith("Chưa lưu được dữ liệu cuối"));
        assertTrue(Files.isDirectory(target.resolve("busy")));
    }

    @Test
    void workerThatDoesNotStopInTimeIsReportedWithoutFinalSave() throws Exception {
        Path file = dir.resolve("autosave.csv");
        Object gate = new Object();
        CountDownLatch reporting = new CountDownLatch(1);
        AutoSaver saver = new AutoSaver(new SnapshotWriter(service), file, INTERVAL, message -> {
            messages.add(message);
            reporting.countDown();
            synchronized (gate) {
                reporting.countDown();
            }
        });

        boolean stopped;
        synchronized (gate) {
            saver.start();
            assertTrue(reporting.await(10, TimeUnit.SECONDS));
            stopped = saver.stop(Duration.ofMillis(200));
        }

        assertFalse(stopped);
        assertTrue(messages.stream().anyMatch(m -> m.startsWith("Luồng lưu tự động chưa dừng")));
        assertFalse(messages.stream().anyMatch(m -> m.startsWith("Đã lưu 5 mặt hàng vào")));
    }
}
