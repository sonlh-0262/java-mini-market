package com.minimarket.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.TestProducts;
import com.minimarket.model.Food;
import com.minimarket.model.Identifiable;
import com.minimarket.model.Product;
import com.minimarket.service.ProductFilters;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class InMemoryRepositoryTest {
    private static final List<String> TWELVE_CODES =
            List.of("F01", "F02", "F03", "F04", "C01", "C02", "C03", "C04", "E01", "E02", "E03", "E04");

    private static Repository<Product> repoWithTwelve() {
        Repository<Product> repo = new InMemoryRepository<>();
        for (String code : TWELVE_CODES) {
            assertTrue(repo.add(TestProducts.of(code, "Hàng " + code, 1, "1000")));
        }
        return repo;
    }

    private static List<String> codes(List<? extends Product> products) {
        return products.stream().map(Product::getCode).toList();
    }

    private static List<Food> twoFoods() {
        return List.of(
                TestProducts.food("F01", "Sữa tươi", 10, new BigDecimal("30000"), LocalDate.of(2026, 10, 20)),
                TestProducts.food("F02", "Bánh mì", 5, new BigDecimal("15000"), LocalDate.of(2026, 10, 1)));
    }

    @Test
    void keepsInsertionOrder() {
        assertEquals(TWELVE_CODES, codes(repoWithTwelve().findAll()));
    }

    @Test
    void rejectsDuplicateCodeAfterNormalization() {
        Repository<Product> repo = repoWithTwelve();

        assertFalse(repo.add(TestProducts.of(" f01 ", "Sữa chua", 5, "10000")));
        assertEquals(12, repo.findAll().size());
        assertEquals("Hàng F01", repo.findByCode("F01").orElseThrow().getName());
    }

    @Test
    void rejectsNullItem() {
        Repository<Product> repo = new InMemoryRepository<>();

        assertThrows(IllegalArgumentException.class, () -> repo.add(null));
        assertThrows(IllegalArgumentException.class, () -> repo.update(null));
    }

    @Test
    void rejectsItemWithoutCanonicalCodeAndKeepsStore() {
        Repository<Identifiable> repo = new InMemoryRepository<>();
        Identifiable lowercase = () -> "e01";

        assertThrows(IllegalArgumentException.class, () -> repo.add(lowercase));
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void findByCodeNormalizesAndReturnsEmptyWhenMissing() {
        Repository<Product> repo = repoWithTwelve();

        assertEquals("E03", repo.findByCode(" e03 ").orElseThrow().getCode());
        assertEquals(Optional.empty(), repo.findByCode("F99"));
    }

    @Test
    void findByUsesPredicate() {
        Repository<Product> repo = new InMemoryRepository<>();
        repo.add(TestProducts.of("F01", "Sữa tươi", 1, "1000"));
        repo.add(TestProducts.of("F02", "Bánh mì", 1, "1000"));

        assertEquals(List.of("F01"), codes(repo.findBy(p -> p.getName().contains("Sữa"))));
        assertTrue(repo.findBy(p -> p.getName().contains("Quạt")).isEmpty());
    }

    @Test
    void updateReplacesExistingProductOnly() {
        Repository<Product> repo = repoWithTwelve();
        Product newMilk = TestProducts.of("f01", "Sữa chua", 5, "10000");

        assertTrue(repo.update(newMilk));
        assertSame(newMilk, repo.findByCode("F01").orElseThrow());
        assertFalse(repo.update(TestProducts.of("F99", "Không có", 1, "1000")));
        assertEquals(12, repo.findAll().size());
    }

    @Test
    void deleteByCodeKeepsOrder() {
        Repository<Product> repo = repoWithTwelve();

        assertTrue(repo.deleteByCode(" c02 "));
        assertFalse(repo.deleteByCode("C02"));
        assertEquals(List.of("F01", "F02", "F03", "F04", "C01", "C03", "C04", "E01", "E02", "E03", "E04"),
                codes(repo.findAll()));
    }

    @Test
    void findAllCannotChangeStore() {
        Repository<Product> repo = repoWithTwelve();

        assertThrows(UnsupportedOperationException.class, () -> repo.findAll().clear());
        assertEquals(TWELVE_CODES, codes(repo.findAll()));
    }

    @Test
    void replaceAllSwapsContentInGivenOrder() {
        Repository<Product> repo = repoWithTwelve();

        repo.replaceAll(twoFoods());

        assertEquals(List.of("F01", "F02"), codes(repo.findAll()));
        assertEquals("Sữa tươi", repo.findByCode("F01").orElseThrow().getName());
    }

    @Test
    void replaceAllWithDuplicateKeepsOldContent() {
        Repository<Product> repo = repoWithTwelve();
        List<Product> duplicate = List.of(TestProducts.of("F01", "Sữa", 1, "1000"),
                TestProducts.of(" f01 ", "Sữa chua", 1, "1000"));

        assertThrows(IllegalArgumentException.class, () -> repo.replaceAll(duplicate));
        assertEquals(TWELVE_CODES, codes(repo.findAll()));
    }

    @Test
    void addAllFoodsIntoProductRepositoryReturnsTwo() {
        Repository<Product> repo = new InMemoryRepository<>();

        assertEquals(2, repo.addAll(twoFoods()));
        assertEquals(List.of("F01", "F02"), codes(repo.findAll()));
    }

    @Test
    void addAllCountsOnlyNewItems() {
        Repository<Product> repo = new InMemoryRepository<>();
        repo.add(TestProducts.of("F01", "Sữa cũ", 1, "1000"));

        assertEquals(1, repo.addAll(twoFoods()));
        assertEquals("Sữa cũ", repo.findByCode("F01").orElseThrow().getName());
    }

    @Test
    void foodRepositoryAcceptsProductPredicate() {
        Repository<Food> foods = new InMemoryRepository<>();
        foods.addAll(twoFoods());

        assertEquals(List.of("F02"), codes(foods.findBy(ProductFilters.LOW_STOCK)));
    }
}
