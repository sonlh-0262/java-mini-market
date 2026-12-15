package com.minimarket.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.TestProducts;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProductTest {
    private static final LocalDate TODAY = TestProducts.TODAY;

    private static Product milk() {
        return TestProducts.of("F01", "Fresh milk", 20, "32000");
    }

    private static Food food(LocalDate manufactureDate, LocalDate expiryDate) {
        return new Food("F01", "Sữa tươi", 1, new BigDecimal("32000"), manufactureDate, expiryDate, "Vinamilk");
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "actual: " + actual);
    }

    @Test
    void inventoryValueMatchesM1Fixture() {
        Product milk = milk();
        Product bowl = TestProducts.of("C01", "Ceramic bowl", 0, "45000");
        Product kettle = TestProducts.of("E01", "Electric kettle", 7, "1500000");

        assertAmount("640000", milk.inventoryValue());
        assertAmount("0", bowl.inventoryValue());
        assertAmount("10500000", kettle.inventoryValue());
        assertAmount("11140000", milk.inventoryValue().add(bowl.inventoryValue()).add(kettle.inventoryValue()));
        assertEquals(27, milk.getQuantity() + bowl.getQuantity() + kettle.getQuantity());
    }

    @Test
    void normalizesCode() {
        Product product = TestProducts.of(" f01 ", "Fresh milk", 1, "32000");

        assertEquals("F01", product.getCode());
        assertEquals(milk(), product);
    }

    @Test
    void subclassesSetTheirType() {
        assertEquals(ProductType.FOOD, TestProducts.of(" f01 ", "Fresh milk", 1, "1").getType());
        assertEquals(ProductType.CROCKERY, TestProducts.of("C01", "Ceramic bowl", 1, "1").getType());
        assertEquals(ProductType.ELECTRONICS, TestProducts.of("E01", "Kettle", 1, "1").getType());
    }

    @Test
    void subclassesKeepTheirOwnFields() {
        LocalDate manufactureDate = LocalDate.of(2026, 9, 1);
        LocalDate expiryDate = LocalDate.of(2026, 10, 5);

        Food food = new Food("F01", "Sữa tươi", 1, new BigDecimal("1"), manufactureDate, expiryDate, " Vinamilk ");
        Crockery crockery = new Crockery("C01", "Bát sứ", 1, new BigDecimal("1"), " Minh Long ", TODAY);
        Electronics electronics = new Electronics("E01", "Nồi cơm điện", 1, new BigDecimal("1"), 12,
                new BigDecimal("0.7"));

        assertEquals(manufactureDate, food.getManufactureDate());
        assertEquals(expiryDate, food.getExpiryDate());
        assertEquals("Vinamilk", food.getSupplier());
        assertEquals("Minh Long", crockery.getManufacturer());
        assertEquals(TODAY, crockery.getImportDate());
        assertEquals(12, electronics.getWarrantyMonths());
        assertAmount("0.7", electronics.getPowerKw());
    }

    @Test
    void subclassesRejectCodeOfOtherType() {
        int before = Product.getCreatedCount();
        BigDecimal price = new BigDecimal("1");

        assertThrows(IllegalArgumentException.class, () -> new Food("E01", "Kettle", 1, price, TODAY, TODAY, "NCC"));
        assertThrows(IllegalArgumentException.class, () -> new Crockery("F01", "Milk", 1, price, "NSX", TODAY));
        assertThrows(IllegalArgumentException.class,
                () -> new Electronics("C01", "Bowl", 1, price, 12, BigDecimal.ONE));
        assertEquals(before, Product.getCreatedCount());
    }

    @Test
    void toStringShowsClassAndCode() {
        assertEquals("Food[F01]", TestProducts.of(" f01 ", "Sữa", 1, "1").toString());
        assertEquals("Crockery[C01]", TestProducts.of("C01", "Bát", 1, "1").toString());
        assertEquals("Electronics[E01]", TestProducts.of("E01", "Nồi", 1, "1").toString());
    }

    @Test
    void equalProductsHaveSameHashCode() {
        Product existing = milk();
        Product sameCode = TestProducts.of("f01", "Sữa chua", 5, "10000");

        assertEquals(existing, sameCode);
        assertEquals(sameCode, existing);
        assertEquals(existing.hashCode(), sameCode.hashCode());
        assertNotEquals(existing, TestProducts.of("F02", "Fresh milk", 20, "32000"));
    }

    @Test
    void hashSetKeepsOneProductPerCode() {
        Set<Product> products = new HashSet<>();

        products.add(milk());
        products.add(TestProducts.of("f01", "Sữa chua", 5, "10000"));
        products.add(TestProducts.of("C01", "Bát sứ", 60, "45000"));
        products.add(TestProducts.of("E01", "Nồi cơm điện", 2, "1290000"));

        assertEquals(3, products.size());
    }

    @Test
    void collapsesWhitespaceInName() {
        Product product = TestProducts.of("F01", "  Sữa   tươi \t Vinamilk ", 1, "32000");

        assertEquals("Sữa tươi Vinamilk", product.getName());
    }

    @Test
    void foodRejectsExpiryBeforeManufacture() {
        assertThrows(IllegalArgumentException.class,
                () -> food(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 8, 1)));
    }

    @Test
    void foodRequiresDatesAndSupplier() {
        BigDecimal price = new BigDecimal("32000");

        assertThrows(IllegalArgumentException.class, () -> food(null, TODAY));
        assertThrows(IllegalArgumentException.class, () -> food(TODAY, null));
        assertThrows(IllegalArgumentException.class, () -> new Food("F01", "Sữa", 1, price, TODAY, TODAY, " "));
        assertThrows(IllegalArgumentException.class, () -> new Food("F01", "Sữa", 1, price, TODAY, TODAY, null));
    }

    @Test
    void crockeryRequiresManufacturerAndImportDate() {
        BigDecimal price = new BigDecimal("45000");

        assertThrows(IllegalArgumentException.class, () -> new Crockery("C01", "Bát", 1, price, " ", TODAY));
        assertThrows(IllegalArgumentException.class, () -> new Crockery("C01", "Bát", 1, price, "Minh Long", null));
    }

    @Test
    void crockeryImportDateMustNotBeAfterToday() {
        Crockery bowl = TestProducts.crockery("C01", "Bát", 1, new BigDecimal("45000"), TODAY.plusDays(1));

        assertThrows(IllegalArgumentException.class, () -> bowl.validateImportDate(TODAY));
        TestProducts.crockery("C01", "Bát", 1, new BigDecimal("45000"), TODAY).validateImportDate(TODAY);
    }

    @Test
    void electronicsRejectsNegativeWarrantyAndPower() {
        BigDecimal price = new BigDecimal("1290000");

        assertThrows(IllegalArgumentException.class,
                () -> new Electronics("E01", "Nồi", 1, price, -1, new BigDecimal("0.7")));
        assertThrows(IllegalArgumentException.class,
                () -> new Electronics("E01", "Nồi", 1, price, 12, new BigDecimal("-0.1")));
        assertThrows(IllegalArgumentException.class, () -> new Electronics("E01", "Nồi", 1, price, 12, null));
    }

    @Test
    void acceptsExpiryOnManufactureDate() {
        LocalDate date = LocalDate.of(2026, 9, 1);

        assertEquals(date, food(date, date).getExpiryDate());
    }

    @Test
    void acceptsAlreadyExpiredFood() {
        Food food = food(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 1));

        assertTrue(food.isExpired(TODAY));
    }

    @Test
    void expiryDayItselfIsNotExpired() {
        Food food = food(TODAY.minusDays(30), TODAY);

        assertFalse(food.isExpired(TODAY));
        assertTrue(food.isExpired(TODAY.plusDays(1)));
    }

    @Test
    void productWithoutExpiryIsNeverExpired() {
        Product kettle = TestProducts.of("E01", "Kettle", 1, "1");

        assertFalse(kettle.isExpired(TODAY));
        assertThrows(IllegalArgumentException.class, () -> kettle.isExpired(null));
        assertThrows(IllegalArgumentException.class, () -> milk().isExpired(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"F1", "X01", "F001", "", "   "})
    void rejectsInvalidCode(String code) {
        assertThrows(IllegalArgumentException.class, () -> foodWith(code));
    }

    @Test
    void rejectsInvalidFields() {
        assertThrows(IllegalArgumentException.class, () -> foodWith(null));
        assertThrows(IllegalArgumentException.class, () -> foodWith("F01", " ", 1, "32000"));
        assertThrows(IllegalArgumentException.class, () -> foodWith("F01", "Fresh milk", -1, "32000"));
        assertThrows(IllegalArgumentException.class, () -> foodWith("F01", "Fresh milk", 1, "0"));
        assertThrows(IllegalArgumentException.class, () -> foodWith("F01", "Fresh milk", 1, "-1"));
        assertThrows(IllegalArgumentException.class,
                () -> new Food("F01", "Fresh milk", 1, null, TODAY, TODAY, "Vinamilk"));
    }

    @Test
    void rejectedProductIsNotCounted() {
        int before = Product.getCreatedCount();

        assertThrows(IllegalArgumentException.class, () -> foodWith("F01", "Fresh milk", -1, "32000"));
        assertThrows(IllegalArgumentException.class, () -> foodWith("F01", "Fresh milk", 1, "0"));
        assertEquals(before, Product.getCreatedCount());

        milk();
        assertEquals(before + 1, Product.getCreatedCount());
    }

    @Test
    void settersKeepConstraints() {
        Product milk = milk();

        assertThrows(IllegalArgumentException.class, () -> milk.setQuantity(-1));
        assertThrows(IllegalArgumentException.class, () -> milk.setUnitPrice(BigDecimal.ZERO));
        assertEquals(20, milk.getQuantity());
        assertAmount("32000", milk.getUnitPrice());
    }

    @Test
    void vatRateBySubclass() {
        assertAmount("0.05", TestProducts.of("F01", "Sữa", 1, "1").vatRate());
        assertAmount("0.10", TestProducts.of("C01", "Bát", 1, "1").vatRate());
        assertAmount("0.10", TestProducts.of("E01", "Nồi", 1, "1").vatRate());
    }

    @Test
    void vatAmountUsesOwnRate() {
        assertAmount("32000", milk().vatAmount());
        assertAmount("1050000", TestProducts.of("E01", "Electric kettle", 7, "1500000").vatAmount());
        assertAmount("0", TestProducts.of("C01", "Ceramic bowl", 0, "45000").vatAmount());
    }

    @Test
    void vatAmountRoundsHalfUpPerLine() {
        assertAmount("1875", TestProducts.of("F02", "Rice bag", 3, "12500.50").vatAmount());
        assertAmount("1", TestProducts.of("F03", "Candy", 1, "10").vatAmount());
        assertAmount("32000", milk().vatAmount());
    }

    @Test
    void toSummaryCopiesCodeNameAndValue() {
        ProductSummary summary = milk().toSummary();

        assertEquals("F01", summary.code());
        assertEquals("Fresh milk", summary.name());
        assertAmount("640000", summary.value());
    }

    @ParameterizedTest
    @ValueSource(ints = {-5, 0})
    void restockRejectsNonPositiveAmount(int amount) {
        Product milk = milk();

        assertThrows(IllegalArgumentException.class, () -> milk.restock(amount));
        assertThrows(IllegalArgumentException.class, () -> milk.restock(amount, new BigDecimal("35000")));
        assertEquals(20, milk.getQuantity());
        assertAmount("32000", milk.getUnitPrice());
    }

    @Test
    void restockRejectsInvalidPriceWithoutChange() {
        Product milk = milk();

        assertThrows(IllegalArgumentException.class, () -> milk.restock(5, BigDecimal.ZERO));
        assertEquals(20, milk.getQuantity());
        assertAmount("32000", milk.getUnitPrice());
    }

    @Test
    void restockRejectsOverflow() {
        Product milk = TestProducts.of("F01", "Fresh milk", Integer.MAX_VALUE, "32000");

        assertThrows(IllegalArgumentException.class, () -> milk.restock(1));
        assertEquals(Integer.MAX_VALUE, milk.getQuantity());
    }

    @Test
    void restockUpdatesQuantityAndPrice() {
        Product milk = milk();

        milk.restock(5);
        assertEquals(25, milk.getQuantity());
        assertAmount("32000", milk.getUnitPrice());

        milk.restock(5, new BigDecimal("35000"));
        assertEquals(30, milk.getQuantity());
        assertAmount("1050000", milk.inventoryValue());
    }

    private static Product foodWith(String code) {
        return foodWith(code, "Fresh milk", 1, "32000");
    }

    @ParameterizedTest
    @ValueSource(strings = {"1e999999999", "1e-999999999", "-1e999999999", "0e-999999999", "-0e-999999999",
            "10000000000.01", "0.001", "1.005"})
    void priceOutOfRangeOrWithMoreThanTwoDecimalsIsRejected(String price) {
        Product milk = foodWith("F01", "Milk", 1, "32000");

        assertThrows(IllegalArgumentException.class, () -> foodWith("F02", "Bread", 1, price));
        assertThrows(IllegalArgumentException.class, () -> milk.setUnitPrice(new BigDecimal(price)));
        assertThrows(IllegalArgumentException.class, () -> milk.restock(1, new BigDecimal(price)));
        assertAmount("32000", milk.getUnitPrice());
        assertEquals(1, milk.getQuantity());
    }

    @ParameterizedTest
    @ValueSource(strings = {"10000000000", "0.01", "12500.50", "1E+3", "32000.000"})
    void priceWithinRangeIsAccepted(String price) {
        assertAmount(price, foodWith("F02", "Bread", 1, price).getUnitPrice());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1e999999999", "1e-999999999", "0e-999999999", "1000.01", "0.001"})
    void powerOutOfRangeOrWithMoreThanTwoDecimalsIsRejected(String power) {
        BigDecimal price = new BigDecimal("1290000");

        assertThrows(IllegalArgumentException.class,
                () -> new Electronics("E01", "Nồi", 1, price, 12, new BigDecimal(power)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.05", "0.7", "1000"})
    void powerWithinRangeIsAccepted(String power) {
        Electronics kettle = new Electronics("E01", "Nồi", 1, new BigDecimal("1290000"), 12, new BigDecimal(power));

        assertAmount(power, kettle.getPowerKw());
    }

    private static Product foodWith(String code, String name, int quantity, String unitPrice) {
        return new Food(code, name, quantity, new BigDecimal(unitPrice), TODAY, TODAY, "Vinamilk");
    }
}
