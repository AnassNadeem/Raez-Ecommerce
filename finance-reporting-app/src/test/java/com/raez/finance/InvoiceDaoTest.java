package com.raez.finance;

import com.raez.finance.dao.InvoiceDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InvoiceDao Tests")
class InvoiceDaoTest extends TestBase {

    private final InvoiceDao dao = new InvoiceDao();

    private static final LocalDate FROM = LocalDate.of(2025, 1, 1);
    private static final LocalDate TO = LocalDate.of(2026, 12, 31);

    @Test
    @DisplayName("All invoice statuses appear when unfiltered")
    void testAllStatuses_returned() throws Exception {
        var rows = dao.findInvoices(FROM, TO, "All", null, 200, 0);
        assertFalse(rows.isEmpty());
    }

    @Test
    @DisplayName("Overdue filter returns only overdue invoices")
    void testStatusFilter_overdue() throws Exception {
        var rows = dao.findInvoices(FROM, TO, "OVERDUE", null, 200, 0);
        for (var r : rows) {
            assertEquals("OVERDUE", r.getStatus().toUpperCase());
        }
    }

    @Test
    @DisplayName("Search by invoice number substring returns matches")
    void testSearchByInvoiceId() throws Exception {
        var all = dao.findInvoices(FROM, TO, "All", null, 5, 0);
        if (all.isEmpty()) return;
        String num = all.get(0).getInvoiceNumber();
        String prefix = num.length() >= 2 ? num.substring(0, 2) : num;
        var found = dao.findInvoices(FROM, TO, "All", prefix, 50, 0);
        assertFalse(found.isEmpty());
    }
}
