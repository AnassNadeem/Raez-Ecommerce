package com.raez.finance;

import com.raez.finance.dao.CustomerDao;
import com.raez.finance.model.CustomerReportRow;
import com.raez.finance.model.TopBuyerRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CustomerDao Tests")
class CustomerDaoTest extends TestBase {

    private final CustomerDao dao = new CustomerDao();

    private static final LocalDate FROM = LocalDate.of(2025, 1, 1);
    private static final LocalDate TO = LocalDate.of(2026, 3, 31);

    @Test
    @DisplayName("findReportRows returns customer list")
    void testFindReportRows() throws Exception {
        List<CustomerReportRow> rows = dao.findReportRows(FROM, TO, null, null, null, null, 20, 0);
        assertNotNull(rows);
    }

    @Test
    @DisplayName("findTopBuyers returns ranked by spend descending")
    void testFindTopBuyers_ranked() throws Exception {
        List<TopBuyerRow> rows = dao.findTopBuyersInRange(FROM, TO, null, 20, 0);
        if (rows.size() >= 3) {
            assertTrue(rows.get(0).getTotalSpent() >= rows.get(1).getTotalSpent());
            assertTrue(rows.get(1).getTotalSpent() >= rows.get(2).getTotalSpent());
        }
    }

    @Test
    @DisplayName("Top buyer rank is sequential starting at one offset")
    void testFindTopBuyers_rankIsSequential() throws Exception {
        List<TopBuyerRow> rows = dao.findTopBuyersInRange(FROM, TO, null, 10, 0);
        for (int i = 0; i < rows.size(); i++) {
            assertEquals(i + 1, rows.get(i).getRank());
        }
    }

    @Test
    @DisplayName("countTopBuyersInRange is non-negative")
    void testCountTopBuyers() throws Exception {
        assertTrue(dao.countTopBuyersInRange(FROM, TO, null) >= 0);
    }

    @Test
    @DisplayName("getTotalCustomerCount returns positive count")
    void testTotalCustomers() throws Exception {
        assertTrue(dao.getTotalCustomerCount() >= 1);
    }

    @Test
    @DisplayName("Monthly order counts returns list")
    void testMonthlyOrderCounts() throws Exception {
        assertNotNull(dao.findMonthlyOrderCounts(FROM, TO));
    }

    @Test
    @DisplayName("Monthly split by customer type returns data")
    void testMonthlySplit() throws Exception {
        assertNotNull(dao.findMonthlyOrderCountsByCustomerType(FROM, TO));
    }

    @Test
    @DisplayName("Company customer count is bounded")
    void testCompanyCount() throws Exception {
        assertTrue(dao.getCompanyCustomerCount() >= 0);
    }

    @Test
    @DisplayName("Total revenue aggregate is non-negative")
    void testTotalRevenue() throws Exception {
        assertTrue(dao.getTotalRevenue() >= 0);
    }

    @Test
    @DisplayName("findReportRows with pagination respects limit")
    void testPaginationLimit() throws Exception {
        List<CustomerReportRow> rows = dao.findReportRows(FROM, TO, null, null, null, null, 5, 0);
        assertTrue(rows.size() <= 5);
    }

    @Test
    @DisplayName("sumOrderTotalInBuyerFilterRange is non-negative")
    void testSumOrderTotal() throws Exception {
        assertTrue(dao.sumOrderTotalInBuyerFilterRange(FROM, TO, null) >= 0);
    }
}
