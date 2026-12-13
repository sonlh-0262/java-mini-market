package com.minimarket.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.TestProducts;
import com.minimarket.exception.MiniMarketException;
import com.minimarket.io.CsvFiles;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;
import com.minimarket.service.ProductService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

@Timeout(30)
class SnapshotWriterTest {
    @TempDir
    Path dir;

    private static ProductService m2Service() {
        Repository<Product> repo = new InMemoryRepository<>();
        repo.addAll(TestProducts.m2Collections());
        return new ProductService(repo);
    }

    @Test
    void snapshotHasHeaderAndOneRowPerProduct() throws MiniMarketException, IOException {
        Path file = dir.resolve("autosave.csv");

        int count = new SnapshotWriter(m2Service()).saveSnapshot(file);

        List<String> lines = Files.readAllLines(file);
        assertEquals(5, count);
        assertEquals(6, lines.size());
        assertEquals(CsvFiles.HEADER, lines.get(0));
        assertEquals(5, CsvFiles.importProducts(file, TestProducts.TODAY).size());
    }

    @Test
    void snapshotsStayCompleteWhileStockChanges() throws Exception {
        ProductService service = m2Service();
        SnapshotWriter writer = new SnapshotWriter(service);
        Path file = dir.resolve("autosave.csv");
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<?> updates = executor.submit(() -> {
                for (int i = 0; i < 1000; i++) {
                    service.updateQuantity("F01", 1);
                }
                return null;
            });
            int previous = 10;
            for (int i = 0; i < 50; i++) {
                writer.saveSnapshot(file);
                List<Product> saved = CsvFiles.importProducts(file, TestProducts.TODAY);
                int f01 = saved.get(0).getQuantity();
                assertEquals(5, saved.size());
                assertTrue(f01 >= previous && f01 <= 1010);
                previous = f01;
            }
            updates.get();
        }
        writer.saveSnapshot(file);
        assertEquals(1010, CsvFiles.importProducts(file, TestProducts.TODAY).get(0).getQuantity());
    }
}
