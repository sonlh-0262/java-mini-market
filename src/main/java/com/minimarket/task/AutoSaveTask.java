package com.minimarket.task;

import com.minimarket.exception.MiniMarketException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.function.Consumer;

public final class AutoSaveTask implements Runnable {
    private final SnapshotWriter writer;
    private final Path file;
    private final Duration interval;
    private final Consumer<String> report;

    public AutoSaveTask(SnapshotWriter writer, Path file, Duration interval, Consumer<String> report) {
        this.writer = writer;
        this.file = file;
        this.interval = interval;
        this.report = report;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(interval);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            try {
                int count = writer.saveSnapshot(file);
                report.accept("[auto-save] Đã lưu " + count + " mặt hàng");
            } catch (MiniMarketException e) {
                report.accept("[auto-save] Lưu thất bại: " + e.getMessage());
            }
        }
    }
}
