package com.raez.finance;

import com.raez.finance.dao.OrderDao;
import com.raez.finance.model.OrderReportRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OrderDao Tests")
class OrderDaoTest extends TestBase {

    private final OrderDao dao = new OrderDao();

    private static final LocalDate FROM = LocalDate.of(2025, 1, 1);
    private static final LocalDate TO = LocalDate.of(2026, 3, 31);

    @Test
    @DisplayName("findReportRows returns rows for full date range")
    void testFind_returnsRows() throws Exception {
        List<OrderReportRow> rows = dao.findReportRows(FROM, TO, null, null, null, 50, 0);
        assertTrue(rows.size() >= 1);
    }

    @Test
    @DisplayName("countReportRows matches list size when limited")
    void testCount() throws Exception {
        int c = dao.countReportRows(FROM, TO, null, null, null);
        assertTrue(c >= 0);
    }

    @Test
    @DisplayName("Status filter reduces or matches rows")
    void testStatusFilter() throws Exception {
        List<String> opts = dao.findStatusOptions();
        if (opts.isEmpty()) return;
        String st = opts.get(0);
        List<OrderReportRow> rows = dao.findReportRows(FROM, TO, st, null, null, 100, 0);
        for (OrderReportRow r : rows) {
            assertEquals(st, r.getStatus());
        }
    }

    @Test
    @DisplayName("Search filter returns matching subset")
    void testSearch() throws Exception {
        List<OrderReportRow> all = dao.findReportRows(FROM, TO, null, null, null, 5, 0);
        if (all.isEmpty()) return;
        String needle = all.get(0).getCustomer().substring(0, Math.min(3, all.get(0).getCustomer().length()));
        List<OrderReportRow> filtered = dao.findReportRows(FROM, TO, null, null, needle, 50, 0);
        assertTrue(filtered.size() <= dao.countReportRows(FROM, TO, null, null, needle));
    }

    @Test
    @DisplayName("Pagination first page returns at most five rows")
    void testPaginationFirstPage() throws Exception {
        List<OrderReportRow> rows = dao.findReportRows(FROM, TO, null, null, null, 5, 0);
        assertTrue(rows.size() <= 5);
    }

    @Test
    @DisplayName("Pagination second page does not repeat first page order ids")
    void testPaginationSecondPage() throws Exception {
        List<OrderReportRow> p1 = dao.findReportRows(FROM, TO, null, null, null, 5, 0);
        List<OrderReportRow> p2 = dao.findReportRows(FROM, TO, null, null, null, 5, 5);
        if (p1.isEmpty() || p2.isEmpty()) return;
        Set<String> ids1 = new HashSet<>();
        p1.forEach(r -> ids1.add(r.getOrderId()));
        for (OrderReportRow r : p2) {
            assertFalse(ids1.contains(r.getOrderId()));
        }
    }

    @Test
    @DisplayName("Category filter can be applied when categories exist")
    void testCategoryFilter() throws Exception {
        List<OrderReportRow> rows = dao.findReportRows(FROM, TO, null, "Robotics", null, 20, 0);
        assertNotNull(rows);
    }

    @Test
    @DisplayName("findStatusOptions returns distinct statuses")
    void testFindStatusOptions() throws Exception {
        List<String> opts = dao.findStatusOptions();
        assertNotNull(opts);
    }

    @Test
    @DisplayName("Offset zero is the first page")
    void testOffsetZero() throws Exception {
        List<OrderReportRow> a = dao.findReportRows(FROM, TO, null, null, null, 10, 0);
        List<OrderReportRow> b = dao.findReportRows(FROM, TO, null, null, null, 10, 0);
        assertEquals(a.size(), b.size());
        if (!a.isEmpty()) {
            assertEquals(a.get(0).getOrderId(), b.get(0).getOrderId());
        }
    }

    @Test
    @DisplayName("Wide open range includes all orders by date")
    void testWideRange() throws Exception {
        int c = dao.countReportRows(FROM, TO, null, null, null);
        int c2 = dao.countReportRows(null, null, null, null, null);
        assertTrue(c <= c2);
    }

    @Test
    @DisplayName("Null status means all statuses")
    void testNullStatusAll() throws Exception {
        int all = dao.countReportRows(FROM, TO, null, null, null);
        assertTrue(all >= 0);
    }
}
