package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.minimarket.TestProducts;
import com.minimarket.exception.DuplicateCodeException;
import com.minimarket.exception.InvalidProductException;
import com.minimarket.exception.MiniMarketException;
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
    void expiredFoodIsStillAccepted() throws MiniMarketException {
        Product expired = TestProducts.food("F03", "Sữa chua", 3, new BigDecimal("10000"), LocalDate.of(2026, 10, 5));

        service.add(expired, TestProducts.TODAY);

        assertEquals(List.of("F01", "F02", "C01", "E01", "E02", "F03"),
                repo.findAll().stream().map(Product::getCode).toList());
    }
}
