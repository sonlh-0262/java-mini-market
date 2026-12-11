package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.minimarket.model.Product;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StockReportTest {
    private static final Instant TODAY_7AM_VN = Instant.parse("2026-10-12T00:00:00Z");

    private StockReport report;

    @BeforeEach
    void useFixedClock() {
        report = new StockReport(Clock.fixed(TODAY_7AM_VN, StockReport.ZONE));
    }

    private static Product bowl(LocalDate importDate) {
        return Product.crockery("C01", "Bát sứ Minh Long", 60, new BigDecimal("45000"), importDate);
    }

    private static Product milk(LocalDate expiryDate) {
        return Product.food("F01", "Sữa tươi Vinamilk", 12, new BigDecimal("32000"), null, expiryDate);
    }

    @Test
    void todayIsFixedDate() {
        assertEquals(LocalDate.of(2026, 10, 12), report.today());
    }

    @Test
    void titleShowsVietnamTimeWithOffset() {
        assertTrue(report.title().endsWith("12/10/2026 07:00 +07:00"), report.title());
    }

    @Test
    void titleUsesVietnamZoneWhateverClockZone() {
        StockReport utc = new StockReport(Clock.fixed(TODAY_7AM_VN, ZoneOffset.UTC));

        assertTrue(utc.title().endsWith("12/10/2026 07:00 +07:00"), utc.title());
        assertEquals(LocalDate.of(2026, 10, 12), utc.today());
    }

    @Test
    void todayFollowsVietnamDateNearMidnightUtc() {
        StockReport lateUtc = new StockReport(Clock.fixed(Instant.parse("2026-10-11T18:00:00Z"), ZoneOffset.UTC));

        assertEquals(LocalDate.of(2026, 10, 12), lateUtc.today());
    }

    @Test
    void daysInStockCountsWholeDays() {
        assertEquals(41, report.daysInStock(bowl(LocalDate.of(2026, 9, 1))));
        assertEquals(0, report.daysInStock(bowl(LocalDate.of(2026, 10, 12))));
    }

    @Test
    void daysLeftIsNegativeWhenExpired() {
        assertEquals(-7, report.daysLeft(milk(LocalDate.of(2026, 10, 5))));
        assertEquals(0, report.daysLeft(milk(LocalDate.of(2026, 10, 12))));
        assertEquals(8, report.daysLeft(milk(LocalDate.of(2026, 10, 20))));
    }

    @Test
    void daysAcrossMonthsAreTotalNotPeriodDays() {
        assertEquals(68, report.daysInStock(bowl(LocalDate.of(2026, 8, 5))));
    }

    @Test
    void linesMatchExercise() {
        Product[] items = {
            bowl(LocalDate.of(2026, 9, 1)),
            milk(LocalDate.of(2026, 10, 5)),
            Product.food("F02", "Bánh mì", 5, new BigDecimal("15000"), null, LocalDate.of(2026, 10, 20)),
            Product.electronics("E01", "Nồi cơm điện", 7, new BigDecimal("1500000"))
        };

        assertArrayEquals(new String[] {
            "C01 | Bát sứ Minh Long | lưu kho 41 ngày",
            "F01 | Sữa tươi Vinamilk | quá hạn 7 ngày",
            "F02 | Bánh mì | còn hạn 8 ngày"
        }, report.lines(items));
    }

    @Test
    void rejectsMissingDatesAndNulls() {
        Product kettle = Product.electronics("E01", "Nồi cơm điện", 7, new BigDecimal("1500000"));

        assertThrows(IllegalArgumentException.class, () -> report.daysLeft(kettle));
        assertThrows(IllegalArgumentException.class, () -> report.daysInStock(kettle));
        assertThrows(IllegalArgumentException.class, () -> report.daysLeft(null));
        assertThrows(IllegalArgumentException.class, () -> new StockReport(null));
    }
}
