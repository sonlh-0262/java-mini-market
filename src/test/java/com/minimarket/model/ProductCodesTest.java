package com.minimarket.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProductCodesTest {

    @ParameterizedTest
    @ValueSource(strings = {"F02", "f02", " f02 ", "\tF02\n"})
    void normalizesToCanonicalCode(String raw) {
        assertEquals("F02", ProductCodes.normalize(raw));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "F1", "F2", "F001", "X01", "FA1", "F 01"})
    void rejectsInvalidCode(String raw) {
        assertThrows(IllegalArgumentException.class, () -> ProductCodes.normalize(raw));
    }

    @Test
    void rejectsNullCode() {
        assertThrows(IllegalArgumentException.class, () -> ProductCodes.normalize(null));
    }

    @Test
    void collapsesWhitespaceInName() {
        assertEquals("Sữa tươi Vinamilk", ProductCodes.normalizeName("  Sữa   tươi  Vinamilk "));
        assertEquals("Bát sứ", ProductCodes.normalizeName("Bát\t\tsứ"));
        assertEquals("Nồi", ProductCodes.normalizeName("Nồi"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n"})
    void rejectsBlankName(String raw) {
        assertThrows(IllegalArgumentException.class, () -> ProductCodes.normalizeName(raw));
    }

    @Test
    void rejectsNullName() {
        assertThrows(IllegalArgumentException.class, () -> ProductCodes.normalizeName(null));
    }
}
