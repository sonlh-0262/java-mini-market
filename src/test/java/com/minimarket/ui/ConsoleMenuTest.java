package com.minimarket.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.minimarket.TestProducts;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ConsoleMenuTest {

    @Test
    void consoleDateParsesAndFormatsDayMonthYear() {
        LocalDate date = LocalDate.parse("15/12/2026", ConsoleMenu.CONSOLE_DATE);

        assertEquals(LocalDate.of(2026, 12, 15), date);
        assertEquals("15/12/2026", date.format(ConsoleMenu.CONSOLE_DATE));
    }

    @Test
    void consoleDateAcceptsLeapDay() {
        assertEquals(LocalDate.of(2028, 2, 29), LocalDate.parse("29/02/2028", ConsoleMenu.CONSOLE_DATE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"31/02/2026", "29/02/2026", "31/04/2026", "00/10/2026", "12/13/2026",
            "2026-10-12", "1/10/2026", "abc", ""})
    void consoleDateRejectsInvalidInput(String input) {
        assertThrows(DateTimeParseException.class, () -> LocalDate.parse(input, ConsoleMenu.CONSOLE_DATE));
    }

    @Test
    void menuWorksOnGenericRepository() {
        Repository<Product> repo = new InMemoryRepository<>();
        repo.addAll(TestProducts.m2Collections());
        String input = String.join("\n", "1", "", "", "abc", "7", "sữa", "9", "3", "10", "99",
                "2", "F03", "Bánh quy", "20", "30000", "01/09/2026", "01/03/2027", "Kinh Đô",
                "2", "e01", "Quạt", "1", "1000", "12", "0.5", "0") + "\n";

        runMenu(repo, input);

        assertEquals(List.of("F01", "F02", "C01", "E01", "E02", "F03"),
                repo.findAll().stream().map(Product::getCode).toList());
        assertEquals("Bánh quy", repo.findByCode("F03").orElseThrow().getName());
        assertEquals("Nồi cơm điện", repo.findByCode("E01").orElseThrow().getName());
    }

    @Test
    void addProductAsksAgainAfterInvalidNumberAndDate() {
        Repository<Product> repo = new InMemoryRepository<>();
        String input = String.join("\n", "2", "F03", "Bánh quy", "abc", "-", "2026-13-01", "20", "30000",
                "31/02/2026", "01/09/2026", "15/12/2026", "Kinh Đô", "0") + "\n";

        runMenu(repo, input);

        Food food = (Food) repo.findByCode("F03").orElseThrow();
        assertEquals(20, food.getQuantity());
        assertEquals(LocalDate.of(2026, 9, 1), food.getManufactureDate());
        assertEquals(LocalDate.of(2026, 12, 15), food.getExpiryDate());
    }

    @Test
    void menuSurvivesInvalidChoicesUntilInputEnds() {
        Repository<Product> repo = new InMemoryRepository<>();
        repo.addAll(TestProducts.m2Collections());

        runMenu(repo, String.join("\n", "abc", "-", "99", "9", "x", "7") + "\n");

        assertEquals(5, repo.findAll().size());
    }

    @Test
    void addingSameCodeTwiceKeepsFirstProduct() {
        Repository<Product> repo = new InMemoryRepository<>();
        String input = String.join("\n",
                "2", "F01", "Sữa tươi", "10", "30000", "01/09/2026", "20/10/2026", "Vinamilk",
                "2", " f01 ", "Sữa chua", "5", "10000", "01/09/2026", "20/10/2026", "Vinamilk", "0") + "\n";

        runMenu(repo, input);

        assertEquals(1, repo.findAll().size());
        assertEquals("Sữa tươi", repo.findByCode("F01").orElseThrow().getName());
    }

    @Test
    void foodExpiringBeforeManufactureIsNotAdded() {
        Repository<Product> repo = new InMemoryRepository<>();
        String input = String.join("\n",
                "2", "F01", "Sữa tươi", "10", "30000", "01/02/2026", "01/01/2026", "Vinamilk",
                "2", "F02", "Bánh mì", "-5", "15000", "01/09/2026", "20/10/2026", "Kinh Đô", "0") + "\n";

        runMenu(repo, input);

        assertEquals(0, repo.findAll().size());
    }

    @Test
    void rejectedStockUpdateKeepsQuantity() {
        Repository<Product> repo = new InMemoryRepository<>();
        repo.addAll(TestProducts.m2Collections());

        runMenu(repo, String.join("\n", "11", "E01", "-5", "11", "e01", "-1", "11", "F09", "1", "0") + "\n");

        assertEquals(1, repo.findByCode("E01").orElseThrow().getQuantity());
    }

    @Test
    void menuEditsAndDeletesProducts() {
        Repository<Product> repo = new InMemoryRepository<>();
        repo.addAll(TestProducts.m2Collections());
        String input = String.join("\n",
                "15", " f01 ", "Sữa chua", "35000", "", "", "",
                "15", "C01", "Bát, đĩa", "", "", "",
                "15", "F09",
                "16", "F02", "k",
                "16", "F02", "c",
                "16", "F99",
                "0") + "\n";

        runMenu(repo, input);

        Food milk = (Food) repo.findByCode("F01").orElseThrow();
        assertEquals("Sữa chua", milk.getName());
        assertEquals(0, new BigDecimal("35000").compareTo(milk.getUnitPrice()));
        assertEquals(10, milk.getQuantity());
        assertEquals(LocalDate.of(2026, 10, 20), milk.getExpiryDate());
        assertEquals("Bộ chén sứ", repo.findByCode("C01").orElseThrow().getName());
        assertEquals(List.of("F01", "C01", "E01", "E02"), repo.findAll().stream().map(Product::getCode).toList());
    }

    @Test
    void menuRejectsValuesThatBreakReportsOrCsvAndKeepsRunning() {
        Repository<Product> repo = new InMemoryRepository<>();
        repo.addAll(TestProducts.m2Collections());
        String input = String.join("\n",
                "2", "C02", "Bát, đĩa", "1", "25000", "Minh Long", "01/10/2026",
                "2", "E03", "Quạt", "1", "1e999999999", "12", "0.5",
                "5", "11", "F01", "0", "1", "2", "3", "8", "0") + "\n";

        runMenu(repo, input);

        assertEquals(List.of("F01", "F02", "C01", "E01", "E02"), repo.findAll().stream().map(Product::getCode).toList());
        assertEquals(10, repo.findByCode("F01").orElseThrow().getQuantity());
    }

    private static void runMenu(Repository<Product> repo, String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
            new ConsoleMenu(repo).run();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }
}
