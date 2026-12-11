package com.minimarket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MarketAppTest {

    @Test
    void consoleDateParsesAndFormatsDayMonthYear() {
        LocalDate date = LocalDate.parse("15/12/2026", MarketApp.CONSOLE_DATE);

        assertEquals(LocalDate.of(2026, 12, 15), date);
        assertEquals("15/12/2026", date.format(MarketApp.CONSOLE_DATE));
    }

    @Test
    void consoleDateAcceptsLeapDay() {
        assertEquals(LocalDate.of(2028, 2, 29), LocalDate.parse("29/02/2028", MarketApp.CONSOLE_DATE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"31/02/2026", "29/02/2026", "31/04/2026", "00/10/2026", "12/13/2026",
            "2026-10-12", "1/10/2026", "abc", ""})
    void consoleDateRejectsInvalidInput(String input) {
        assertThrows(DateTimeParseException.class, () -> LocalDate.parse(input, MarketApp.CONSOLE_DATE));
    }
}
