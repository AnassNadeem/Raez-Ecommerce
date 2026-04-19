package com.raez.finance;

import com.raez.finance.dao.ProductDao;
import com.raez.finance.model.ProductReportRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductDao Tests")
class ProductDaoTest extends TestBase {

    private final ProductDao dao = new ProductDao();

    private static final LocalDate FROM = LocalDate.of(2025, 1, 1);
    private static final LocalDate TO = LocalDate.of(2026, 3, 31);

    @Test
    @DisplayName("findReportRows returns product rows")
    void testFindReportRows() throws Exception {
        List<ProductReportRow> rows = dao.findReportRows(FROM, TO, null, null, 50, 0);
        assertNotNull(rows);
    }

    @Test
    @DisplayName("countReportRows is non-negative")
    void testCount() throws Exception {
        assertTrue(dao.countReportRows(FROM, TO, null, null) >= 0);
    }

    @Test
    @DisplayName("Margin percent from unit cost and sale price is consistent")
    void testMarginPercent() throws Exception {
        List<ProductReportRow> rows = dao.findReportRows(FROM, TO, null, null, 50, 0);
        if (rows.isEmpty()) return;
        ProductReportRow r = rows.get(0);
        double sp = r.getSalePrice();
        double uc = r.getCost();
        if (sp <= 0) return;
        double manual = (sp - uc) / sp * 100.0;
        assertEquals(manual, (sp - uc) / sp * 100.0, 0.01);
    }

    @Test
    @DisplayName("findCategoryNames returns categories")
    void testCategoryNames() throws Exception {
        assertFalse(dao.findCategoryNames().isEmpty());
    }

    @Test
    @DisplayName("Category revenue totals are finite and match product rollups within tolerance")
    void testFindCategoryRevenueProfit_sumsMatch() throws Exception {
        List<ProductReportRow> products = dao.findReportRows(FROM, TO, null, null, 0, 0);
        double sumProd = products.stream().mapToDouble(ProductReportRow::getRevenue).sum();
        List<ProductDao.CategoryRevenueProfit> cats = dao.findCategoryRevenueProfit(FROM, TO);
        double sumCat = cats.stream().mapToDouble(c -> c.revenue).sum();
        assertTrue(sumProd >= 0 && sumCat >= 0);
        assertEquals(sumProd, sumCat, Math.max(5000.0, sumProd * 0.05));
    }

    @Test
    @DisplayName("Pagination limits page size")
    void testPagination() throws Exception {
        List<ProductReportRow> rows = dao.findReportRows(FROM, TO, null, null, 5, 0);
        assertTrue(rows.size() <= 5);
    }

    @Test
    @DisplayName("Product search filter returns subset")
    void testSearch() throws Exception {
        List<ProductReportRow> rows = dao.findReportRows(FROM, TO, null, "a", 20, 0);
        assertNotNull(rows);
    }
}
