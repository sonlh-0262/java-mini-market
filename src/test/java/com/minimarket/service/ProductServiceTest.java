package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.minimarket.TestProducts;
import com.minimarket.exception.CsvFormatException;
import com.minimarket.exception.DuplicateCodeException;
import com.minimarket.exception.InvalidProductException;
import com.minimarket.exception.MiniMarketException;
import com.minimarket.exception.ProductNotFoundException;
import com.minimarket.model.Crockery;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductServiceTest {
    private Repository<Product> repo;
    private ProductService service;

    @BeforeEach
    void setUp() {
        repo = new InMemoryRepository<>();
        repo.addAll(TestProducts.m2Collections());
        service = new ProductService(repo);
    }

    @Test
    void addsValidProduct() throws MiniMarketException {
        service.add(TestProducts.of("F03", "Bánh quy", 20, "30000"), TestProducts.TODAY);

        assertEquals(6, repo.findAll().size());
        assertEquals("Bánh quy", repo.findByCode("F03").orElseThrow().getName());
    }

    @Test
    void duplicateCodeAfterNormalizationIsRejected() {
        Product duplicate = TestProducts.of(" f01 ", "Sữa chua", 5, "10000");

        DuplicateCodeException e = assertThrows(DuplicateCodeException.class,
                () -> service.add(duplicate, TestProducts.TODAY));

        assertEquals("F01", e.getCode());
        assertEquals("Mã hàng đã tồn tại: F01", e.getMessage());
        assertEquals(5, repo.findAll().size());
        assertEquals("Sữa tươi", repo.findByCode("F01").orElseThrow().getName());
    }

    @Test
    void nullProductIsRejected() {
        assertThrows(InvalidProductException.class, () -> service.add(null, TestProducts.TODAY));
        assertEquals(5, repo.findAll().size());
    }

    @Test
    void crockeryImportedAfterTodayIsRejectedWithCause() {
        Product future = TestProducts.crockery("C02", "Đĩa sứ", 10, new BigDecimal("50000"),
                TestProducts.TODAY.plusDays(1));

        InvalidProductException e = assertThrows(InvalidProductException.class,
                () -> service.add(future, TestProducts.TODAY));

        assertInstanceOf(IllegalArgumentException.class, e.getCause());
        assertEquals(5, repo.findAll().size());
    }

    @Test
    void updateQuantityAddsAndSubtractsUsingCanonicalCode() throws MiniMarketException {
        service.updateQuantity(" f01 ", 5);
        Product product = service.updateQuantity("F01", -15);

        assertEquals("F01", product.getCode());
        assertEquals(0, repo.findByCode("F01").orElseThrow().getQuantity());
    }

    @Test
    void exportingMoreThanStockIsRejected() throws MiniMarketException {
        service.updateQuantity("E01", 1);

        assertThrows(InvalidProductException.class, () -> service.updateQuantity("E01", -5));
        assertEquals(3, repo.findByCode("E01").orElseThrow().getQuantity());
    }

    @Test
    void overflowIsWrappedWithCause() throws MiniMarketException {
        service.add(TestProducts.of("F03", "Bánh quy", Integer.MAX_VALUE, "30000"), TestProducts.TODAY);

        InvalidProductException e = assertThrows(InvalidProductException.class,
                () -> service.updateQuantity("F03", 1));

        assertInstanceOf(ArithmeticException.class, e.getCause());
        assertEquals(Integer.MAX_VALUE, repo.findByCode("F03").orElseThrow().getQuantity());
    }

    @Test
    void updatingUnknownOrInvalidCodeIsRejected() {
        assertThrows(ProductNotFoundException.class, () -> service.updateQuantity("F09", 1));
        assertThrows(InvalidProductException.class, () -> service.updateQuantity("X1", 1));
        assertThrows(InvalidProductException.class, () -> service.updateQuantity(null, 1));
    }

    @Test
    void replaceAllValidatedSwapsWholeStore() throws MiniMarketException {
        service.replaceAllValidated(List.of(TestProducts.of("E09", "Quạt", 1, "1000"),
                TestProducts.of("C09", "Bát", 2, "2000")), TestProducts.TODAY);

        assertEquals(List.of("E09", "C09"), repo.findAll().stream().map(Product::getCode).toList());
    }

    @Test
    void replaceAllValidatedRejectsInvalidSnapshotAndKeepsStore() {
        List<Product> duplicate = List.of(TestProducts.of("F09", "Sữa", 1, "1000"),
                TestProducts.of(" f09 ", "Sữa chua", 1, "1000"));
        List<Product> future = List.of(TestProducts.crockery("C09", "Đĩa", 1, new BigDecimal("1000"),
                TestProducts.TODAY.plusDays(1)));

        assertThrows(DuplicateCodeException.class, () -> service.replaceAllValidated(duplicate, TestProducts.TODAY));
        assertThrows(InvalidProductException.class, () -> service.replaceAllValidated(future, TestProducts.TODAY));

        assertEquals(List.of("F01", "F02", "C01", "E01", "E02"),
                repo.findAll().stream().map(Product::getCode).toList());
    }

    @Test
    void expiredFoodIsStillAccepted() throws MiniMarketException {
        Product expired = TestProducts.food("F03", "Sữa chua", 3, new BigDecimal("10000"), LocalDate.of(2026, 10, 5));

        service.add(expired, TestProducts.TODAY);

        assertEquals(List.of("F01", "F02", "C01", "E01", "E02", "F03"),
                repo.findAll().stream().map(Product::getCode).toList());
    }

    @Test
    void fieldsThatBreakCsvAreRejectedWhenAdding() {
        BigDecimal price = new BigDecimal("25000");
        List<Product> invalid = List.of(
            TestProducts.of("C02", "Bát, đĩa", 1, "25000"),
            TestProducts.of("E03", "Tivi 55\"", 1, "25000"),
            new Food("F03", "Bánh quy", 1, price, TestProducts.TODAY, TestProducts.TODAY, "Kinh Đô, Hà Nội"),
            new Crockery("C03", "Bát", 1, price, "Minh, Long", TestProducts.TODAY)
        );

        for (Product product : invalid) {
            InvalidProductException e = assertThrows(InvalidProductException.class,
                    () -> service.add(product, TestProducts.TODAY));
            assertInstanceOf(CsvFormatException.class, e.getCause());
        }
        assertEquals(5, repo.findAll().size());
    }

    @Test
    void snapshotWithFieldThatBreaksCsvIsRejectedAndStoreKept() {
        List<Product> snapshot = List.of(TestProducts.of("C02", "Bát, đĩa", 1, "25000"));

        assertThrows(InvalidProductException.class, () -> service.replaceAllValidated(snapshot, TestProducts.TODAY));

        assertEquals(5, repo.findAll().size());
    }

    @Test
    void zeroQuantityChangeIsRejected() {
        assertThrows(InvalidProductException.class, () -> service.updateQuantity("F01", 0));

        assertEquals(10, repo.findByCode("F01").orElseThrow().getQuantity());
    }

    @Test
    void updateReplacesProductWithSameCode() throws MiniMarketException {
        Product edited = new Food("f01", "Sữa chua", 10, new BigDecimal("35000"),
                LocalDate.of(2026, 9, 20), LocalDate.of(2026, 11, 1), "TH");

        service.update(edited, TestProducts.TODAY);

        Food stored = (Food) repo.findByCode("F01").orElseThrow();
        assertEquals("Sữa chua", stored.getName());
        assertEquals(0, new BigDecimal("35000").compareTo(stored.getUnitPrice()));
        assertEquals("TH", stored.getSupplier());
        assertEquals(List.of("F01", "F02", "C01", "E01", "E02"),
                repo.findAll().stream().map(Product::getCode).toList());
    }

    @Test
    void rejectedUpdateKeepsOldProduct() {
        Product unknown = TestProducts.of("F09", "Không có", 1, "1000");
        Product badName = TestProducts.of("C01", "Bát, đĩa", 60, "120000");
        Product futureImport = TestProducts.crockery("C01", "Bộ chén", 60, new BigDecimal("120000"),
                TestProducts.TODAY.plusDays(1));

        assertThrows(ProductNotFoundException.class, () -> service.update(unknown, TestProducts.TODAY));
        assertThrows(InvalidProductException.class, () -> service.update(badName, TestProducts.TODAY));
        assertThrows(InvalidProductException.class, () -> service.update(futureImport, TestProducts.TODAY));

        assertEquals("Bộ chén sứ", repo.findByCode("C01").orElseThrow().getName());
        assertEquals(5, repo.findAll().size());
    }

    @Test
    void deleteRemovesProductByCanonicalCode() throws MiniMarketException {
        service.delete(" f02 ");

        assertEquals(List.of("F01", "C01", "E01", "E02"),
                repo.findAll().stream().map(Product::getCode).toList());
    }

    @Test
    void rejectedDeleteKeepsStore() {
        assertThrows(ProductNotFoundException.class, () -> service.delete("F09"));
        assertThrows(InvalidProductException.class, () -> service.delete("X1"));

        assertEquals(5, repo.findAll().size());
    }
}
