package Ecommerce1.Ecommerce1.service;

import Ecommerce1.Ecommerce1.model.LowStockRow;
import Ecommerce1.Ecommerce1.model.Product;
import Ecommerce1.Ecommerce1.model.Warehouse;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for WarehouseService business logic.
 * Tests run without JavaFX or a database.
 */
class WarehouseServiceTest {

    private WarehouseService service;
    private Warehouse        warehouseA;
    private Warehouse        warehouseB;
    private Product          product;

    @BeforeEach
    void setUp() {
        service    = new WarehouseService();
        warehouseA = new Warehouse("1", "WH-001", "North Hub", "Manchester, UK", "Robotics", 1000);
        warehouseB = new Warehouse("2", "WH-002", "South Hub", "London, UK",     "Robotics", 1000);
        product    = new Product("p1", "Robot Arm", "RBT-001", 50, 10, 20, "2025-01-01");
        warehouseA.getProducts().add(product);
    }

    // ── Transfer Tests ──

    @Test void transferStock_success() {
        var result = service.transferStock(warehouseA, warehouseB, product, 20);
        assertTrue(result.isSuccess());
        assertEquals(30, product.getQuantity());
        assertEquals(1,  warehouseB.getProducts().size());
        assertEquals(20, warehouseB.getProducts().get(0).getQuantity());
    }

    @Test void transferStock_mergesBySku() {
        warehouseB.getProducts().add(new Product("p2","Robot Arm","RBT-001",10,5,10,"2025-01-01"));
        service.transferStock(warehouseA, warehouseB, product, 20);
        assertEquals(1,  warehouseB.getProducts().size());
        assertEquals(30, warehouseB.getProducts().get(0).getQuantity());
    }

    @Test void transferStock_failsInsufficientStock() {
        var result = service.transferStock(warehouseA, warehouseB, product, 999);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Insufficient stock"));
    }

    @Test void transferStock_failsSameWarehouse() {
        var result = service.transferStock(warehouseA, warehouseA, product, 10);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("same warehouse"));
    }

    @Test void transferStock_failsExceedsDestinationCapacity() {
        Warehouse tiny = new Warehouse("3","WH-003","Tiny","Leeds, UK","Robotics",5);
        var result = service.transferStock(warehouseA, tiny, product, 10);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("capacity"));
    }

    @Test void transferStock_failsZeroQuantity() {
        var result = service.transferStock(warehouseA, warehouseB, product, 0);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("positive"));
    }

    @Test void transferStock_failsNullWarehouse() {
        var result = service.transferStock(null, warehouseB, product, 10);
        assertFalse(result.isSuccess());
    }

    // ── Add Product Tests ──

    @Test void addProduct_success() {
        var result = service.addProduct(warehouseB, "Sensor", "SNS-001", 10, 5, 8, "2025-01-01");
        assertTrue(result.isSuccess());
        assertNotNull(result.getProduct());
        assertEquals(1, warehouseB.getProducts().size());
    }

    @Test void addProduct_failsDuplicateSku() {
        var result = service.addProduct(warehouseA, "Duplicate", "RBT-001", 10, 5, 8, "2025-01-01");
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("SKU already exists"));
    }

    @Test void addProduct_failsExceedsCapacity() {
        var result = service.addProduct(warehouseA, "Big", "BBB-999", 9999, 5, 8, "2025-01-01");
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("capacity"));
    }

    @Test void addProduct_failsNullWarehouse() {
        var result = service.addProduct(null, "Item", "ITM-001", 10, 5, 8, "2025-01-01");
        assertFalse(result.isSuccess());
    }

    // ── Update Product Tests ──

    @Test void updateProduct_success() {
        var result = service.updateProduct(warehouseA, product, "Updated Arm", "RBT-001", 40, 10, 20);
        assertTrue(result.isSuccess());
        assertEquals("Updated Arm", result.getProduct().getName());
        assertEquals(40, result.getProduct().getQuantity());
    }

    @Test void updateProduct_failsDuplicateSku() {
        Product p2 = new Product("p2","Sensor","SNS-001",10,5,10,"2025-01-01");
        warehouseA.getProducts().add(p2);
        var result = service.updateProduct(warehouseA, product, "Robot Arm", "SNS-001", 50, 10, 20);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("SKU already exists"));
    }

    @Test void updateProduct_failsExceedsCapacity() {
        var result = service.updateProduct(warehouseA, product, "Robot Arm", "RBT-001", 9999, 10, 20);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("capacity"));
    }

    // ── Low Stock Tests ──

    @Test void getLowStockRows_returnsLowStockProducts() {
        warehouseA.getProducts().add(new Product("p3","Low Item","LOW-001",2,10,5,"2025-01-01"));
        ObservableList<Warehouse> list = FXCollections.observableArrayList(warehouseA);
        List<LowStockRow> rows = service.getLowStockRows(list);
        assertEquals(1, rows.size());
        assertEquals("Low Item", rows.get(0).getProductName());
    }

    @Test void getLowStockRows_emptyWhenNoLowStock() {
        ObservableList<Warehouse> list = FXCollections.observableArrayList(warehouseA);
        assertTrue(service.getLowStockRows(list).isEmpty());
    }

    @Test void getLowStockRows_multipleWarehouses() {
        warehouseA.getProducts().add(new Product("p3","Low A","LOW-001",2,10,5,"2025-01-01"));
        warehouseB.getProducts().add(new Product("p4","Low B","LOW-002",1,10,5,"2025-01-01"));
        ObservableList<Warehouse> list = FXCollections.observableArrayList(warehouseA, warehouseB);
        assertEquals(2, service.getLowStockRows(list).size());
    }

    // ── Capacity Tests ──

    @Test void getTotalStock_sumsAcrossWarehouses() {
        warehouseB.getProducts().add(new Product("p2","Item B","ITB-001",30,5,10,"2025-01-01"));
        ObservableList<Warehouse> list = FXCollections.observableArrayList(warehouseA, warehouseB);
        assertEquals(80, service.getTotalStock(list));
    }

    @Test void getCapacityUsagePercent_calculatesCorrectly() {
        ObservableList<Warehouse> list = FXCollections.observableArrayList(warehouseA);
        assertEquals(5, service.getCapacityUsagePercent(list)); // 50/1000 = 5%
    }

    @Test void getCapacityUsagePercent_zeroWhenNoWarehouses() {
        ObservableList<Warehouse> list = FXCollections.observableArrayList();
        assertEquals(0, service.getCapacityUsagePercent(list));
    }
}