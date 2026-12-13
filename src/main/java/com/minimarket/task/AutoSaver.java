package com.minimarket.task;

import com.minimarket.exception.MiniMarketException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class AutoSaver {
    private final SnapshotWriter writer;
    private final Path file;
    private final Duration interval;
    private final Consumer<String> report;
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(task -> new Thread(task, "auto-save"));
    private ScheduledFuture<?> periodic;

    public AutoSaver(SnapshotWriter writer, Path file, Duration interval, Consumer<String> report) {
        this.writer = writer;
        this.file = file;
        this.interval = interval;
        this.report = report;
    }

    public void start() {
        periodic = scheduler.scheduleWithFixedDelay(this::saveOnce, interval.toMillis(), interval.toMillis(),
                TimeUnit.MILLISECONDS);
    }

    public boolean stop(Duration timeout) {
        periodic.cancel(false);
        if (!stopScheduler(timeout)) {
            report.accept("Luồng lưu tự động chưa dừng sau " + timeout.toMillis() + " ms, chưa lưu dữ liệu cuối");
            return false;
        }
        return saveFinal();
    }

    public boolean isTerminated() {
        return scheduler.isTerminated();
    }

    private void saveOnce() {
        try {
            int count = writer.saveSnapshot(file);
            report.accept("[auto-save] Đã lưu " + count + " mặt hàng");
        } catch (MiniMarketException | RuntimeException e) {
            report.accept("[auto-save] Lưu thất bại: " + e.getMessage());
        }
    }

    private boolean stopScheduler(Duration timeout) {
        scheduler.shutdown();
        try {
            if (scheduler.awaitTermination(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                return true;
            }
            scheduler.shutdownNow();
            return scheduler.awaitTermination(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private boolean saveFinal() {
        try {
            int count = writer.saveSnapshot(file);
            report.accept("Đã lưu " + count + " mặt hàng vào " + file);
            return true;
        } catch (MiniMarketException e) {
            report.accept("Chưa lưu được dữ liệu cuối: " + e.getMessage());
            return false;
        }
    }
}
