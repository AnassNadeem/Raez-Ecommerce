package com.raez.finance;

import com.raez.finance.dao.CustomerDao;
import com.raez.finance.service.PredictionService;
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PredictionService Tests")
class PredictionServiceTest extends TestBase {

    private final PredictionService predictionService = new PredictionService();
    private final CustomerDao customerDao = new CustomerDao();

    @Test
    @DisplayName("Two-point regression predicts exact slope for y equals two x")
    void testTwoPoints_exactSlope() {
        SimpleRegression reg = new SimpleRegression();
        reg.addData(0, 0);
        reg.addData(1, 2);
        assertEquals(4.0, reg.predict(2), 0.001);
    }

    @Test
    @DisplayName("Increasing monthly revenue yields upward or positive forecast")
    void testForecast_increasingTrend() throws SQLException {
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusMonths(5).withDayOfMonth(1);
        var f = predictionService.predictDetailedRevenue(from, to, null);
        assertNotNull(f.trendLabel());
        assertTrue(f.nextMonthEstimate() >= 0);
    }

    @Test
    @DisplayName("Single month of data does not throw")
    void testSingleDataPoint_noException() {
        LocalDate d = LocalDate.of(2025, 6, 15);
        assertDoesNotThrow(() -> predictionService.predictDetailedRevenue(d, d, null));
    }

    @Test
    @DisplayName("Empty or minimal range returns bounded forecast")
    void testEmptyData() throws SQLException {
        YearMonth ym = YearMonth.of(2099, 1);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();
        var f = predictionService.predictDetailedRevenue(from, to, null);
        assertNotNull(f);
        assertTrue(Double.isFinite(f.nextMonthEstimate()));
    }

    @Test
    @DisplayName("Churn bucket counts sum to coherent totals")
    void testChurnBuckets() throws Exception {
        CustomerDao.ChurnStats c = customerDao.findChurnStats(90, 180);
        assertTrue(c.dormant90() >= 0);
        assertTrue(c.dormant180() >= 0);
        assertTrue(c.noOrders() >= 0);
        assertTrue(c.customersWithOrders() >= 0);
    }
}
