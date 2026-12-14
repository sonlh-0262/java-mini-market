package com.minimarket.task;

import com.minimarket.exception.DataStorageException;
import com.minimarket.io.CsvFiles;
import com.minimarket.model.Product;
import com.minimarket.service.ProductService;
import com.minimarket.service.ReportRow;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class ReportExporter {
    private final ProductService productService;

    public ReportExporter(ProductService productService) {
        this.productService = Objects.requireNonNull(productService);
    }

    public List<Future<Path>> exportAll(Path dir, LocalDate today) throws InterruptedException {
        List<ReportRow> rows = productService.reportSnapshot(today);
        List<Callable<Path>> jobs = List.of(
                () -> write(dir.resolve("ton-kho.csv"), inventoryLines(rows)),
                () -> write(dir.resolve("vat.csv"), vatLines(rows)),
                () -> write(dir.resolve("ban-cham.csv"), slowMovingLines(rows)));
        try (ExecutorService pool = Executors.newFixedThreadPool(jobs.size())) {
            return pool.invokeAll(jobs);
        }
    }

    private static Path write(Path target, List<String> lines) throws DataStorageException {
        CsvFiles.writeLines(target, lines);
        return target;
    }

    private static List<String> inventoryLines(List<ReportRow> rows) {
        List<String> lines = new ArrayList<>();
        lines.add("code,quantity,value");
        long totalQuantity = 0;
        BigDecimal totalValue = BigDecimal.ZERO;
        for (ReportRow row : rows) {
            lines.add(row.code() + "," + row.quantity() + "," + row.value().toPlainString());
            totalQuantity += row.quantity();
            totalValue = totalValue.add(row.value());
        }
        lines.add("TOTAL," + totalQuantity + "," + totalValue.toPlainString());
        return lines;
    }

    private static List<String> vatLines(List<ReportRow> rows) {
        List<String> lines = new ArrayList<>();
        lines.add("code,vat");
        BigDecimal totalVat = BigDecimal.ZERO;
        for (ReportRow row : rows) {
            lines.add(row.code() + "," + row.vat().toPlainString());
            totalVat = totalVat.add(row.vat());
        }
        lines.add("TOTAL," + totalVat.toPlainString());
        return lines;
    }

    private static List<String> slowMovingLines(List<ReportRow> rows) {
        List<String> lines = new ArrayList<>();
        lines.add("code,quantity");
        for (ReportRow row : rows) {
            if (row.sale().equals(Product.SLOW_SELLING)) {
                lines.add(row.code() + "," + row.quantity());
            }
        }
        return lines;
    }
}
