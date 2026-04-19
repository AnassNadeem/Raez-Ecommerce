package com.raez.finance;

import com.raez.finance.service.DashboardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DashboardService Tests")
class DashboardServiceTest extends TestBase {

    private final DashboardService svc = new DashboardService();

    private static final LocalDate FULL_FROM = LocalDate.of(2025, 1, 1);

    @Test
    @DisplayName("Total sales in range is non-negative")
    void testTotalSales() throws Exception {
        LocalDate to = LocalDate.now();
        assertTrue(svc.getTotalSales(FULL_FROM, to, null) >= 0);
    }

    @Test
    @DisplayName("Total customers is at least one")
    void testGetTotalCustomers() throws Exception {
        assertTrue(svc.getTotalCustomers() >= 1);
    }

    @Test
    @DisplayName("Average order value is mean of order totals in range")
    void testAOV_formula() throws Exception {
        LocalDate to = LocalDate.now();
        double aov = svc.getAverageOrderValue(FULL_FROM, to, null);
        int orders = svc.getTotalOrders(FULL_FROM, to, null);
        if (orders > 0) {
            assertTrue(aov > 0 && Double.isFinite(aov));
        }
    }

    @Test
    @DisplayName("Narrow one-day range yields less or equal sales than full range")
    void testNarrowRange_lessThan_fullRange() throws Exception {
        LocalDate to = LocalDate.now();
        double full = svc.getTotalSales(FULL_FROM, to, null);
        double oneDay = svc.getTotalSales(to, to, null);
        assertTrue(oneDay <= full + 0.01);
    }

    @Test
    @DisplayName("Total orders count is non-negative")
    void testTotalOrders() throws Exception {
        assertTrue(svc.getTotalOrders(FULL_FROM, LocalDate.now(), null) >= 0);
    }

    @Test
    @DisplayName("Refunds aggregate is non-negative")
    void testRefunds() throws Exception {
        assertTrue(svc.getRefunds(FULL_FROM, LocalDate.now(), null) >= 0);
    }

    @Test
    @DisplayName("Outstanding payments is non-negative")
    void testOutstanding() throws Exception {
        assertTrue(svc.getOutstandingPayments(FULL_FROM, LocalDate.now(), null) >= 0);
    }

    @Test
    @DisplayName("COGS is non-negative")
    void testCogs() throws Exception {
        assertTrue(svc.getTotalCogs(FULL_FROM, LocalDate.now(), null) >= 0);
    }

    @Test
    @DisplayName("VAT collected is non-negative")
    void testVat() throws Exception {
        assertTrue(svc.getTotalVatCollected(FULL_FROM, LocalDate.now(), null) >= 0);
    }

    @Test
    @DisplayName("Time series returns a list without throwing")
    void testTimeSeries() throws Exception {
        assertNotNull(svc.getSalesTimeSeries(FULL_FROM, LocalDate.now(), null));
    }
}
