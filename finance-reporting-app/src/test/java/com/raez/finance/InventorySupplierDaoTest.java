package com.raez.finance;

import com.raez.finance.dao.InventorySupplierDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InventorySupplierDao Tests")
class InventorySupplierDaoTest extends TestBase {

    private final InventorySupplierDao dao = new InventorySupplierDao();

    @Test
    @DisplayName("findSuppliers returns suppliers")
    void testFindSuppliers() throws Exception {
        assertFalse(dao.findSuppliers().isEmpty());
    }

    @Test
    @DisplayName("Low stock items respect reorder threshold")
    void testFindLowStockItems() throws Exception {
        for (var item : dao.findLowStockItems()) {
            assertTrue(item.currentStock() <= item.reorderLevel());
        }
    }

    @Test
    @DisplayName("Product inventory rows have non-blank status labels")
    void testStatusLabel_present() throws Exception {
        for (var row : dao.findProductInventoryRows()) {
            assertFalse(row.statusLabel().isBlank());
        }
    }

    @Test
    @DisplayName("Stock value is non-negative")
    void testStockValue() throws Exception {
        assertTrue(dao.getCurrentStockValue() >= 0);
    }

    @Test
    @DisplayName("Counts are consistent")
    void testCounts() throws Exception {
        assertTrue(dao.countActiveProducts() >= 1);
        assertTrue(dao.countSuppliers() >= 1);
    }

    @Test
    @DisplayName("Low stock count is bounded")
    void testLowStockCount() throws Exception {
        assertTrue(dao.countLowStockProducts() >= 0);
    }
}
