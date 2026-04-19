package com.raez.finance;

import com.raez.finance.dao.RevenueVatDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RevenueVatDao Tests")
class RevenueVatDaoTest extends TestBase {

    private final RevenueVatDao dao = new RevenueVatDao();

    private static final LocalDate FROM = LocalDate.of(2025, 1, 1);
    private static final LocalDate TO = LocalDate.of(2026, 3, 31);

    @Test
    @DisplayName("findCategoryVatRows returns rows")
    void testRows() throws Exception {
        assertFalse(dao.findCategoryVatRows(FROM, TO).isEmpty());
    }

    @Test
    @DisplayName("VAT is always less than gross for each category row")
    void testVatLessThanGross() throws Exception {
        for (var row : dao.findCategoryVatRows(FROM, TO)) {
            assertTrue(row.vat() <= row.gross());
        }
    }

    @Test
    @DisplayName("COGS is non-negative")
    void testCogsNonNegative() throws Exception {
        for (var row : dao.findCategoryVatRows(FROM, TO)) {
            assertTrue(row.cogs() >= 0);
        }
    }

    @Test
    @DisplayName("Order counts are positive when gross is positive")
    void testOrders() throws Exception {
        for (var row : dao.findCategoryVatRows(FROM, TO)) {
            if (row.gross() > 0) {
                assertTrue(row.orders() >= 1);
            }
        }
    }
}
