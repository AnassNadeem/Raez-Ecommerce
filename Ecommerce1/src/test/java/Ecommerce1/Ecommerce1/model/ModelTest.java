package Ecommerce1.Ecommerce1.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Product and Warehouse models.
 */
class ModelTest {

    private Product   product;
    private Warehouse warehouse;

    @BeforeEach
    void setUp() {
        product   = new Product("p1", "Robot Arm", "RBT-001", 50, 10, 20, "2025-01-01");
        warehouse = new Warehouse("w1", "WH-001", "North Hub", "Manchester, UK", "Robotics", 1000);
    }

    // ── Product ──

    @Test void product_isLowStock_below()    { assertTrue(new Product("p2","S","S-001",3,10,5,"").isLowStock()); }
    @Test void product_isNotLowStock_above()  { assertFalse(product.isLowStock()); }
    @Test void product_isNotLowStock_atThreshold() {
        assertFalse(new Product("p3","I","I-001",10,10,5,"").isLowStock());
    }

    @Test void product_getters() {
        assertEquals("p1",         product.getId());
        assertEquals("Robot Arm",  product.getName());
        assertEquals("RBT-001",    product.getSku());
        assertEquals(50,           product.getQuantity());
        assertEquals(10,           product.getMinThreshold());
        assertEquals(20,           product.getReorderLevel());
        assertEquals("2025-01-01", product.getLastRestock());
    }

    @Test void product_setQuantity()     { product.setQuantity(25); assertEquals(25, product.getQuantity()); }
    @Test void product_setName()         { product.setName("New Name"); assertEquals("New Name", product.getName()); }
    @Test void product_setSku()          { product.setSku("NEW-001"); assertEquals("NEW-001", product.getSku()); }
    @Test void product_setMinThreshold() { product.setMinThreshold(5); assertEquals(5, product.getMinThreshold()); }
    @Test void product_setReorderLevel() { product.setReorderLevel(15); assertEquals(15, product.getReorderLevel()); }

    @Test void product_toString() {
        assertTrue(product.toString().contains("Robot Arm"));
        assertTrue(product.toString().contains("RBT-001"));
    }

    @Test void product_properties_notNull() {
        assertNotNull(product.nameProperty());
        assertNotNull(product.skuProperty());
        assertNotNull(product.quantityProperty());
        assertNotNull(product.minThresholdProperty());
        assertNotNull(product.reorderLevelProperty());
        assertNotNull(product.lastRestockProperty());
    }

    // ── Warehouse ──

    @Test void warehouse_getCurrentStock() {
        warehouse.getProducts().add(product);
        warehouse.getProducts().add(new Product("p2","S","S-001",30,5,10,""));
        assertEquals(80, warehouse.getCurrentStock());
    }

    @Test void warehouse_getCurrentStock_empty() {
        assertEquals(0, warehouse.getCurrentStock());
    }

    @Test void warehouse_getAvailableSpace() {
        warehouse.getProducts().add(product);
        assertEquals(950, warehouse.getAvailableSpace());
    }

    @Test void warehouse_getLowStockCount() {
        warehouse.getProducts().add(product);
        warehouse.getProducts().add(new Product("p2","Low","LOW-001",2,10,5,""));
        assertEquals(1, warehouse.getLowStockCount());
    }

    @Test void warehouse_getLowStockCount_none() {
        warehouse.getProducts().add(product);
        assertEquals(0, warehouse.getLowStockCount());
    }

    @Test void warehouse_getCapacityPercentage() {
        warehouse.getProducts().add(product);
        assertEquals(5, warehouse.getCapacityPercentage());
    }

    @Test void warehouse_getCapacityPercentage_zero() {
        assertEquals(0, warehouse.getCapacityPercentage());
    }

    @Test void warehouse_hasProductWithSku_true() {
        warehouse.getProducts().add(product);
        assertTrue(warehouse.hasProductWithSku("RBT-001"));
    }

    @Test void warehouse_hasProductWithSku_caseInsensitive() {
        warehouse.getProducts().add(product);
        assertTrue(warehouse.hasProductWithSku("rbt-001"));
    }

    @Test void warehouse_hasProductWithSku_false() {
        assertFalse(warehouse.hasProductWithSku("FAKE-999"));
    }

    @Test void warehouse_getFormattedCapacity() {
        warehouse.getProducts().add(product);
        String f = warehouse.getFormattedCapacity();
        assertTrue(f.contains("50"));
        assertTrue(f.contains("1000"));
        assertTrue(f.contains("5%"));
    }

    @Test void warehouse_toString() {
        assertTrue(warehouse.toString().contains("North Hub"));
        assertTrue(warehouse.toString().contains("Manchester, UK"));
    }

    @Test void warehouse_setters() {
        warehouse.setName("New Name");
        warehouse.setLocation("London, UK");
        warehouse.setMaxCapacity(2000);
        assertEquals("New Name",   warehouse.getName());
        assertEquals("London, UK", warehouse.getLocation());
        assertEquals(2000,         warehouse.getMaxCapacity());
    }

    @Test void warehouse_properties_notNull() {
        assertNotNull(warehouse.nameProperty());
        assertNotNull(warehouse.locationProperty());
        assertNotNull(warehouse.warehouseIdProperty());
        assertNotNull(warehouse.maxCapacityProperty());
    }
}