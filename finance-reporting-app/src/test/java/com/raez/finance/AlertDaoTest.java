package com.raez.finance;

import com.raez.finance.dao.AlertDao;
import com.raez.finance.dao.FinancialAnomalyDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Alert and FinancialAnomaly DAO Tests")
class AlertDaoTest extends TestBase {

    private final AlertDao alertDao = new AlertDao();
    private final FinancialAnomalyDao anomalyDao = new FinancialAnomalyDao();

    @Test
    @DisplayName("findAlerts returns rows")
    void testFindAlerts() throws Exception {
        assertFalse(alertDao.findAlerts(false).isEmpty());
    }

    @Test
    @DisplayName("setResolved marks alert as resolved")
    void testSetResolved_true() throws Exception {
        String idStr = queryString("SELECT alertID FROM Alert WHERE isResolved = 0 LIMIT 1");
        if (idStr == null) return;
        int id = Integer.parseInt(idStr);
        alertDao.setResolved(id, true);
        assertEquals("1", queryString("SELECT isResolved FROM Alert WHERE alertID = ?", id));
    }

    @Test
    @DisplayName("setResolved false clears resolved state")
    void testSetResolved_false_clearsResolved() throws Exception {
        String idStr = queryString("SELECT alertID FROM Alert LIMIT 1");
        if (idStr == null) return;
        int id = Integer.parseInt(idStr);
        alertDao.setResolved(id, false);
        assertEquals("0", queryString("SELECT isResolved FROM Alert WHERE alertID = ?", id));
    }

    @Test
    @DisplayName("Unresolved-only query returns no resolved rows")
    void testFindAlerts_unresolvedOnly() throws Exception {
        for (var row : alertDao.findAlerts(true)) {
            assertFalse(row.isResolved());
        }
    }

    @Test
    @DisplayName("Financial anomaly setResolved updates flag")
    void testAnomalySetResolved() throws Exception {
        String idStr = queryString("SELECT anomalyID FROM FinancialAnomalies LIMIT 1");
        if (idStr == null) return;
        int id = Integer.parseInt(idStr);
        anomalyDao.setResolved(id, true);
        assertEquals(1, Integer.parseInt(queryString("SELECT isResolved FROM FinancialAnomalies WHERE anomalyID = ?", id)));
    }

    @Test
    @DisplayName("Unresolved anomaly count is non-negative")
    void testAnomalyCount() throws Exception {
        assertTrue(anomalyDao.countUnresolved() >= 0);
    }
}
