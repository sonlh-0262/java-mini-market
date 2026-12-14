package com.minimarket.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.minimarket.TestProducts;
import com.minimarket.exception.DataStorageException;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;
import com.minimarket.service.ProductService;
import com.minimarket.service.ReportRow;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

@Timeout(30)
class ReportExporterTest {
    @TempDir
    Path dir;

    private final ProductService service = m2Service();

    private static ProductService m2Service() {
        Repository<Product> repo = new InMemoryRepository<>();
        repo.addAll(TestProducts.m2Collections());
        return new ProductService(repo);
    }

    @Test
    void threeReportsComeFromTheSameSnapshot() throws Exception {
        List<Future<Path>> reports = new ReportExporter(service).exportAll(dir, TestProducts.TODAY);

        assertEquals(dir.resolve("ton-kho.csv"), reports.get(0).get());
        assertEquals(dir.resolve("vat.csv"), reports.get(1).get());
        assertEquals(dir.resolve("ban-cham.csv"), reports.get(2).get());
        assertEquals(List.of("code,quantity,value", "F01,10,300000", "F02,5,75000", "C01,60,7200000",
                "E01,2,3000000", "E02,8,3600000", "TOTAL,85,14175000"), read("ton-kho.csv"));
        assertEquals(List.of("code,vat", "F01,15000", "F02,3750", "C01,720000", "E01,300000", "E02,360000",
                "TOTAL,1398750"), read("vat.csv"));
        assertEquals(List.of("code,quantity", "C01,60"), read("ban-cham.csv"));
    }

    @Test
    void failingReportDoesNotHideTheOthers() throws Exception {
        Files.createDirectories(dir.resolve("vat.csv").resolve("busy"));

        List<Future<Path>> reports = new ReportExporter(service).exportAll(dir, TestProducts.TODAY);

        assertEquals(dir.resolve("ton-kho.csv"), reports.get(0).get());
        ExecutionException e = assertThrows(ExecutionException.class, () -> reports.get(1).get());
        DataStorageException cause = assertInstanceOf(DataStorageException.class, e.getCause());
        assertInstanceOf(IOException.class, cause.getCause());
        assertEquals(dir.resolve("ban-cham.csv"), reports.get(2).get());
        assertEquals("TOTAL,85,14175000", read("ton-kho.csv").get(6));
        assertEquals(List.of("code,quantity", "C01,60"), read("ban-cham.csv"));
    }

    @Test
    void reportSnapshotIsNotChangedByLaterUpdates() throws Exception {
        List<ReportRow> rows = service.reportSnapshot(TestProducts.TODAY);

        service.updateQuantity("F01", 5);

        assertEquals(10, rows.get(0).quantity());
        assertEquals(15, service.reportSnapshot(TestProducts.TODAY).get(0).quantity());
    }

    private List<String> read(String name) throws IOException {
        return Files.readAllLines(dir.resolve(name));
    }
}
