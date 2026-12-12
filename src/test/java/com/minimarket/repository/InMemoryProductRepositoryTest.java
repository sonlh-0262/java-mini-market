package com.minimarket.repository;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.TestProducts;
import com.minimarket.model.Product;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class InMemoryProductRepositoryTest {
    private static final String[] TWELVE_CODES =
            {"F01", "F02", "F03", "F04", "C01", "C02", "C03", "C04", "E01", "E02", "E03", "E04"};

    private static ProductRepository repoWithTwelve() {
        ProductRepository repo = new InMemoryProductRepository();
        for (String code : TWELVE_CODES) {
            assertTrue(repo.add(TestProducts.of(code, "Hàng " + code, 1, "1000")));
        }
        return repo;
    }

    private static String[] codes(Product[] products) {
        String[] result = new String[products.length];
        for (int i = 0; i < products.length; i++) {
            result[i] = products[i].getCode();
        }
        return result;
    }

    @Test
    void growsBeyondInitialCapacityAndKeepsOrder() {
        assertArrayEquals(TWELVE_CODES, codes(repoWithTwelve().findAll()));
    }

    @Test
    void rejectsDuplicateCodeAfterNormalization() {
        ProductRepository repo = repoWithTwelve();

        assertFalse(repo.add(TestProducts.of(" f01 ", "Sữa chua", 5, "10000")));
        assertEquals(12, repo.findAll().length);
        assertEquals("Hàng F01", repo.findByCode("F01").orElseThrow().getName());
    }

    @Test
    void rejectsNullProduct() {
        ProductRepository repo = new InMemoryProductRepository();

        assertThrows(IllegalArgumentException.class, () -> repo.add(null));
        assertThrows(IllegalArgumentException.class, () -> repo.update(null));
    }

    @Test
    void findByCodeNormalizesAndReturnsEmptyWhenMissing() {
        ProductRepository repo = repoWithTwelve();

        assertEquals("E03", repo.findByCode(" e03 ").orElseThrow().getCode());
        assertEquals(Optional.empty(), repo.findByCode("F99"));
    }

    @Test
    void findByNameIgnoresCase() {
        ProductRepository repo = new InMemoryProductRepository();
        repo.add(TestProducts.of("F01", "Sữa tươi", 1, "1000"));
        repo.add(TestProducts.of("F02", "Bánh mì", 1, "1000"));

        assertArrayEquals(new String[] {"F01"}, codes(repo.findByName("SỮA")));
        assertEquals(0, repo.findByName("quạt").length);
    }

    @Test
    void updateReplacesExistingProductOnly() {
        ProductRepository repo = repoWithTwelve();
        Product newMilk = TestProducts.of("f01", "Sữa chua", 5, "10000");

        assertTrue(repo.update(newMilk));
        assertSame(newMilk, repo.findByCode("F01").orElseThrow());
        assertFalse(repo.update(TestProducts.of("F99", "Không có", 1, "1000")));
        assertEquals(12, repo.findAll().length);
    }

    @Test
    void deleteByCodeKeepsOrderWithoutNull() {
        ProductRepository repo = repoWithTwelve();

        assertTrue(repo.deleteByCode(" c02 "));
        assertFalse(repo.deleteByCode("C02"));
        assertArrayEquals(new String[] {"F01", "F02", "F03", "F04", "C01", "C03", "C04", "E01", "E02", "E03", "E04"},
                codes(repo.findAll()));
    }

    @Test
    void findAllReturnsCopy() {
        ProductRepository repo = repoWithTwelve();

        repo.findAll()[0] = null;

        assertEquals("F01", repo.findAll()[0].getCode());
    }
}
