package com.minimarket.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.TestProducts;
import com.minimarket.exception.CsvFormatException;
import com.minimarket.exception.DataStorageException;
import com.minimarket.exception.DuplicateCodeException;
import com.minimarket.exception.MiniMarketException;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;
import com.minimarket.service.ProductService;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CsvFilesTest {
    private static final String FOOD_ROW = "FOOD,F01,Sữa tươi 1L,20,32000,2026-09-01,2026-10-05,Vinamilk";
    private static final String CROCKERY_ROW = "CROCKERY,C01,Bát sứ trắng,60,45000,Minh Long,2026-09-20,";
    private static final String ELECTRONICS_ROW = "ELECTRONICS,E01,Nồi cơm điện,2,1500000,12,0.7,";
    private static final List<String> CSV_3 = List.of(CsvFiles.HEADER, FOOD_ROW, CROCKERY_ROW, ELECTRONICS_ROW);

    @TempDir
    Path dir;

    private static List<Product> csv3Products() {
        return List.of(
                new Food("F01", "Sữa tươi 1L", 20, new BigDecimal("32000"),
                        LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 5), "Vinamilk"),
                new Crockery("C01", "Bát sứ trắng", 60, new BigDecimal("45000"), "Minh Long", LocalDate.of(2026, 9, 20)),
                new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1500000"), 12, new BigDecimal("0.7")));
    }

    private Path write(List<String> lines) throws IOException {
        return Files.write(dir.resolve("input.csv"), lines, StandardCharsets.UTF_8);
    }

    private static List<String> codes(List<Product> products) {
        return products.stream().map(Product::getCode).toList();
    }

    @Test
    void exportWritesEightColumnsForAllThreeTypes() throws Exception {
        Path target = dir.resolve("data").resolve("products.csv");

        CsvFiles.exportProducts(target, csv3Products());

        assertEquals(CSV_3, Files.readAllLines(target, StandardCharsets.UTF_8));
    }

    @Test
    void roundTripIntoNewRepositoryKeepsEveryAttribute() throws Exception {
        Path target = dir.resolve("products.csv");
        List<Product> source = csv3Products();
        CsvFiles.exportProducts(target, source);
        Repository<Product> fresh = new InMemoryRepository<>();

        new ProductService(fresh).replaceAllValidated(CsvFiles.importProducts(target, TestProducts.TODAY),
                TestProducts.TODAY);

        List<Product> loaded = fresh.findAll();
        assertEquals(source.size(), loaded.size());
        for (int i = 0; i < source.size(); i++) {
            assertSameProduct(source.get(i), loaded.get(i));
        }
        assertEquals("khó bán", loaded.get(0).evaluateSale(TestProducts.TODAY));
        assertEquals("bán chậm", loaded.get(1).evaluateSale(TestProducts.TODAY));
        assertEquals("bán được", loaded.get(2).evaluateSale(TestProducts.TODAY));
    }

    private static void assertSameProduct(Product expected, Product actual) {
        assertEquals(expected.getType(), actual.getType());
        assertEquals(expected.getCode(), actual.getCode());
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getQuantity(), actual.getQuantity());
        assertEquals(0, expected.getUnitPrice().compareTo(actual.getUnitPrice()));
        switch (expected) {
            case Food f -> {
                Food a = (Food) actual;
                assertEquals(f.getManufactureDate(), a.getManufactureDate());
                assertEquals(f.getExpiryDate(), a.getExpiryDate());
                assertEquals(f.getSupplier(), a.getSupplier());
            }
            case Crockery c -> {
                Crockery a = (Crockery) actual;
                assertEquals(c.getManufacturer(), a.getManufacturer());
                assertEquals(c.getImportDate(), a.getImportDate());
            }
            case Electronics e -> {
                Electronics a = (Electronics) actual;
                assertEquals(e.getWarrantyMonths(), a.getWarrantyMonths());
                assertEquals(0, e.getPowerKw().compareTo(a.getPowerKw()));
            }
        }
    }

    static Stream<Arguments> invalidFiles() {
        return Stream.of(
                Arguments.of(List.of("type,code,name,quantity,unitPrice", FOOD_ROW), 1),
                Arguments.of(List.of(CsvFiles.HEADER, FOOD_ROW, CROCKERY_ROW, "ELECTRONICS,E01,Nồi cơm điện,2,1500000,12,0.7"), 4),
                Arguments.of(List.of(CsvFiles.HEADER, FOOD_ROW, "FOOD, f01 ,Sữa chua,5,10000,2026-09-01,2026-10-05,Vinamilk"), 3),
                Arguments.of(List.of(CsvFiles.HEADER, FOOD_ROW, CROCKERY_ROW.replace("2026-09-20", "2026-13-01")), 3),
                Arguments.of(List.of(CsvFiles.HEADER, FOOD_ROW.replace(",32000,", ",-32000,")), 2),
                Arguments.of(List.of(CsvFiles.HEADER, FOOD_ROW.replace("Sữa tươi 1L", "Sữa, tươi")), 2),
                Arguments.of(List.of(CsvFiles.HEADER, FOOD_ROW.replace("Sữa tươi 1L", "\"Sữa tươi\"")), 2),
                Arguments.of(List.of(CsvFiles.HEADER, CROCKERY_ROW.replace("2026-09-20", "2026-10-13")), 2),
                Arguments.of(List.of(CsvFiles.HEADER, ELECTRONICS_ROW + "x"), 2),
                Arguments.of(List.of(CsvFiles.HEADER, FOOD_ROW.replace("FOOD", "TOY")), 2),
                Arguments.of(List.of(), 1));
    }

    @ParameterizedTest
    @MethodSource("invalidFiles")
    void invalidFileIsRejectedWithLineNumberAndStoreUnchanged(List<String> lines, int line) throws Exception {
        Path file = write(lines);
        Repository<Product> repo = new InMemoryRepository<>();
        repo.addAll(TestProducts.m2Collections());
        ProductService service = new ProductService(repo);

        CsvFormatException e = assertThrows(CsvFormatException.class,
                () -> service.replaceAllValidated(CsvFiles.importProducts(file, TestProducts.TODAY), TestProducts.TODAY));

        assertTrue(e.getMessage().startsWith("Dòng " + line + ":"), e.getMessage());
        assertEquals(List.of("F01", "F02", "C01", "E01", "E02"), codes(repo.findAll()));
        assertEquals("Sữa tươi", repo.findByCode("F01").orElseThrow().getName());
    }

    @Test
    void invalidDateKeepsParseErrorAsCause() throws Exception {
        Path file = write(List.of(CsvFiles.HEADER, FOOD_ROW.replace("2026-10-05", "2026-13-01")));

        CsvFormatException e = assertThrows(CsvFormatException.class,
                () -> CsvFiles.importProducts(file, TestProducts.TODAY));

        assertInstanceOf(DateTimeParseException.class, e.getCause().getCause());
    }

    @Test
    void parseProductLineKeepsCauseOfParseAndConstructorErrors() {
        CsvFormatException badDate = assertThrows(CsvFormatException.class,
                () -> CsvFiles.parseProductLine(FOOD_ROW.replace("2026-10-05", "2026-13-01"), TestProducts.TODAY));
        CsvFormatException badInvariant = assertThrows(CsvFormatException.class,
                () -> CsvFiles.parseProductLine(FOOD_ROW.replace("2026-10-05", "2026-08-01"), TestProducts.TODAY));

        assertInstanceOf(DateTimeParseException.class, badDate.getCause());
        assertInstanceOf(IllegalArgumentException.class, badInvariant.getCause());
        assertEquals("Hạn dùng không được trước ngày sản xuất", badInvariant.getCause().getMessage());
    }

    @Test
    void hugePriceOrPowerInCsvIsRejected() {
        assertThrows(CsvFormatException.class,
                () -> CsvFiles.parseProductLine(FOOD_ROW.replace(",32000,", ",1e999999999,"), TestProducts.TODAY));
        assertThrows(CsvFormatException.class,
                () -> CsvFiles.parseProductLine(ELECTRONICS_ROW.replace(",0.7,", ",1e999999999,"), TestProducts.TODAY));
    }

    @Test
    void missingFileIsReportedAsDataStorageError() {
        DataStorageException e = assertThrows(DataStorageException.class,
                () -> CsvFiles.importProducts(dir.resolve("missing.csv"), TestProducts.TODAY));

        assertInstanceOf(NoSuchFileException.class, e.getCause());
    }

    @Test
    void exportRejectsFieldWithCommaAndKeepsOldFile() throws Exception {
        Path target = dir.resolve("products.csv");
        CsvFiles.exportProducts(target, csv3Products());
        Product withComma = TestProducts.of("C02", "Bát, đĩa", 1, "1000");

        assertThrows(CsvFormatException.class, () -> CsvFiles.exportProducts(target, List.of(withComma)));

        assertEquals(CSV_3, Files.readAllLines(target, StandardCharsets.UTF_8));
    }

    @Test
    void failedMoveKeepsOldTargetAndRemovesTempFile() throws Exception {
        Path target = Files.createDirectory(dir.resolve("products.csv"));
        Path old = Files.writeString(target.resolve("old.txt"), "dữ liệu cũ", StandardCharsets.UTF_8);

        DataStorageException e = assertThrows(DataStorageException.class,
                () -> CsvFiles.exportProducts(target, csv3Products()));

        assertInstanceOf(IOException.class, e.getCause());
        assertEquals("dữ liệu cũ", Files.readString(old, StandardCharsets.UTF_8));
        try (Stream<Path> files = Files.list(dir)) {
            assertEquals(List.of(target), files.toList());
        }
    }

    @Test
    void inspectKeepsValidRowsAndReportsEveryErrorLine() throws Exception {
        Path file = write(List.of(CsvFiles.HEADER,
                FOOD_ROW,
                CROCKERY_ROW,
                ELECTRONICS_ROW,
                "FOOD,F02,Bánh mì,5,15000,2026-10-01,2026-13-01,Kinh Đô",
                "FOOD,F03,Bánh quy,20,30000,2026-09-01,2027-03-01,Kinh Đô",
                "ELECTRONICS,E02,Quạt điện,8,abc,12,0.05,",
                "CROCKERY,C02,Đĩa sứ,10,50000,Minh Long,2026-10-01,",
                "ELECTRONICS,E03,Ấm siêu tốc,4,350000,6,1.5,",
                "FOOD,f01,Sữa chua,5,10000,2026-09-01,2026-10-20,Vinamilk",
                "CROCKERY,C03,Ly thủy tinh,30,20000,Luminarc,2026-10-10,"));

        ImportResult result = CsvFiles.inspectProducts(file, TestProducts.TODAY);

        assertEquals(List.of("F01", "C01", "E01", "F03", "C02", "E03", "C03"), codes(result.accepted()));
        assertEquals(List.of(5, 7, 10), result.errors().stream().map(ImportError::line).toList());
        assertInstanceOf(DateTimeParseException.class, result.errors().get(0).cause().getCause());
        assertInstanceOf(NumberFormatException.class, result.errors().get(1).cause().getCause());
        assertInstanceOf(DuplicateCodeException.class, result.errors().get(2).cause());
    }

    @Test
    void partialImportReplacesStoreOnlyWithValidRows() throws MiniMarketException, IOException {
        Path file = write(List.of(CsvFiles.HEADER, FOOD_ROW, "ELECTRONICS,E02,Quạt điện,8,abc,12,0.05,", CROCKERY_ROW));
        Repository<Product> repo = new InMemoryRepository<>();
        repo.addAll(TestProducts.m2Collections());

        ImportResult result = CsvFiles.inspectProducts(file, TestProducts.TODAY);
        new ProductService(repo).replaceAllValidated(result.accepted(), TestProducts.TODAY);

        assertEquals(List.of("F01", "C01"), codes(repo.findAll()));
        assertEquals("Sữa tươi 1L", repo.findByCode("F01").orElseThrow().getName());
    }
}
