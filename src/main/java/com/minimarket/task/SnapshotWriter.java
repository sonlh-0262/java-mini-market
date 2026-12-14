package com.minimarket.task;

import com.minimarket.exception.MiniMarketException;
import com.minimarket.io.CsvFiles;
import com.minimarket.service.ProductService;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

public final class SnapshotWriter {
    private final ProductService productService;
    private final ReentrantLock saveLock = new ReentrantLock();

    public SnapshotWriter(ProductService productService) {
        this.productService = Objects.requireNonNull(productService);
    }

    public int saveSnapshot(Path file) throws MiniMarketException {
        saveLock.lock();
        try {
            List<String> rows = productService.snapshotCsv();
            CsvFiles.writeSnapshot(file, rows);
            return rows.size();
        } finally {
            saveLock.unlock();
        }
    }
}
