package com.minimarket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.exception.MiniMarketException;
import com.minimarket.io.CsvFiles;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;
import com.minimarket.service.ProductService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainTest {
    @TempDir
    Path dir;

    private final Repository<Product> repo = new InMemoryRepository<>();
    private final ProductService service = new ProductService(repo);

    private static List<String> codes(Repository<Product> repo) {
        return repo.findAll().stream().map(Product::getCode).toList();
    }

    @Test
    void missingFileStartsWithFixture() throws MiniMarketException {
        Path file = dir.resolve("autosave.csv");

        Main.loadInventory(service, file, TestProducts.TODAY);

        assertEquals(List.of("F01", "F02", "C01", "E01", "E02"), codes(repo));
        assertTrue(Files.notExists(file));
    }

    @Test
    void savedFileIsLoadedInsteadOfFixture() throws MiniMarketException {
        Path file = dir.resolve("autosave.csv");
        List<Product> saved = new ArrayList<>(TestProducts.m2Collections());
        saved.add(TestProducts.of("C02", "Đĩa sứ", 30, "25000"));
        CsvFiles.exportProducts(file, saved);

        Main.loadInventory(service, file, TestProducts.TODAY);

        assertEquals(List.of("F01", "F02", "C01", "E01", "E02", "C02"), codes(repo));
        assertEquals("Đĩa sứ", repo.findByCode("C02").orElseThrow().getName());
    }

    @Test
    void brokenFileIsRejectedAndKeptUnchanged() throws IOException {
        Path file = dir.resolve("autosave.csv");
        List<String> lines = List.of(CsvFiles.HEADER,
                "FOOD,F01,Sữa tươi 1L,20,32000,2026-09-01,2026-13-05,Vinamilk");
        Files.write(file, lines, StandardCharsets.UTF_8);

        assertThrows(MiniMarketException.class, () -> Main.loadInventory(service, file, TestProducts.TODAY));

        assertTrue(repo.findAll().isEmpty());
        assertEquals(lines, Files.readAllLines(file, StandardCharsets.UTF_8));
    }
}
