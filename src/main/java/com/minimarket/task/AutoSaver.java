package com.minimarket.task;

import com.minimarket.exception.MiniMarketException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.function.Consumer;

public final class AutoSaver {
    private final SnapshotWriter writer;
    private final Path file;
    private final Consumer<String> report;
    private final Thread worker;

    public AutoSaver(SnapshotWriter writer, Path file, Duration interval, Consumer<String> report) {
        this.writer = writer;
        this.file = file;
        this.report = report;
        this.worker = new Thread(new AutoSaveTask(writer, file, interval, report), "auto-save");
    }

    public void start() {
        worker.start();
    }

    public boolean stop(Duration timeout) {
        worker.interrupt();
        try {
            worker.join(timeout);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            report.accept("Bị ngắt khi chờ luồng lưu tự động dừng, chưa lưu dữ liệu cuối");
            return false;
        }
        if (worker.isAlive()) {
            report.accept("Luồng lưu tự động chưa dừng sau " + timeout.toMillis() + " ms, chưa lưu dữ liệu cuối");
            return false;
        }
        return saveFinal();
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
