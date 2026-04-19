package Ecommerce1.Ecommerce1.service;

import Ecommerce1.Ecommerce1.DatabaseConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

/**
 * DeliveryService — handles loading, confirming and rejecting deliveries.
 * When a delivery is confirmed, the warehouse stock is updated automatically.
 */
public class DeliveryService {

    public ObservableList<DeliveryRow> loadPendingDeliveries() {
        ObservableList<DeliveryRow> result = FXCollections.observableArrayList();

        String sql = "SELECT d.deliveryID, d.orderID, d.customerAddress, " +
                     "d.numOfItems, d.orderDate, d.warehouseID, " +
                     "COALESCE(dr.driverName, 'Unassigned') AS driverName, " +
                     "COALESCE(w.warehouseName, 'Unknown') AS warehouseName " +
                     "FROM Delivery d " +
                     "LEFT JOIN Driver dr ON d.driverID = dr.driverID " +
                     "LEFT JOIN Warehouse w ON d.warehouseID = w.warehouseID " +
                     "WHERE d.orderStatus = 'Pending' " +
                     "ORDER BY d.deliveryID DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                result.add(new DeliveryRow(
                        rs.getInt("deliveryID"),
                        rs.getInt("orderID"),
                        rs.getString("customerAddress") != null ? rs.getString("customerAddress") : "N/A",
                        rs.getInt("numOfItems"),
                        rs.getString("driverName"),
                        rs.getString("orderDate") != null ? rs.getString("orderDate") : "N/A",
                        rs.getInt("warehouseID"),
                        rs.getString("warehouseName")
                ));
            }

        } catch (SQLException e) {
            System.err.println("DeliveryService.loadPendingDeliveries error: " + e.getMessage());
        }

        return result;
    }

    /**
     * Confirms a delivery and adds numOfItems to the warehouse stock.
     */
    public ConfirmResult confirmDelivery(int deliveryId, int numItems, int warehouseId) {
        String updateDelivery = "UPDATE Delivery SET orderStatus = 'Delivered' WHERE deliveryID = ?";
        String findProduct    = "SELECT productID FROM InventoryRecord WHERE warehouseID = ? LIMIT 1";
        String updateStock    = "UPDATE InventoryRecord SET quantityOnHand = quantityOnHand + ? " +
                                "WHERE warehouseID = ? AND productID = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(updateDelivery)) {
                ps.setInt(1, deliveryId);
                ps.executeUpdate();
            }

            int productId = -1;
            try (PreparedStatement ps = conn.prepareStatement(findProduct)) {
                ps.setInt(1, warehouseId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) productId = rs.getInt("productID");
            }

            if (productId != -1) {
                try (PreparedStatement ps = conn.prepareStatement(updateStock)) {
                    ps.setInt(1, numItems);
                    ps.setInt(2, warehouseId);
                    ps.setInt(3, productId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return new ConfirmResult(true, warehouseId, productId, numItems);

        } catch (SQLException e) {
            System.err.println("DeliveryService.confirmDelivery error: " + e.getMessage());
            return new ConfirmResult(false, -1, -1, 0);
        }
    }

    public boolean rejectDelivery(int deliveryId) {
        String sql = "UPDATE Delivery SET orderStatus = 'Rejected' WHERE deliveryID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, deliveryId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("DeliveryService.rejectDelivery error: " + e.getMessage());
            return false;
        }
    }

    // ── ConfirmResult ──
    public static class ConfirmResult {
        private final boolean success;
        private final int warehouseId;
        private final int productId;
        private final int quantityAdded;

        public ConfirmResult(boolean success, int warehouseId, int productId, int quantityAdded) {
            this.success = success;
            this.warehouseId = warehouseId;
            this.productId = productId;
            this.quantityAdded = quantityAdded;
        }

        public boolean isSuccess()        { return success; }
        public int     getWarehouseId()   { return warehouseId; }
        public int     getProductId()     { return productId; }
        public int     getQuantityAdded() { return quantityAdded; }
    }

    // ── DeliveryRow ──
    public static class DeliveryRow {
        private final int deliveryIdInt;
        private final int warehouseIdInt;
        private final int numItemsInt;

        private final StringProperty deliveryId    = new SimpleStringProperty();
        private final StringProperty orderId       = new SimpleStringProperty();
        private final StringProperty address       = new SimpleStringProperty();
        private final StringProperty numItems      = new SimpleStringProperty();
        private final StringProperty driver        = new SimpleStringProperty();
        private final StringProperty orderDate     = new SimpleStringProperty();
        private final StringProperty warehouseName = new SimpleStringProperty();

        public DeliveryRow(int deliveryId, int orderId, String address,
                           int numItems, String driver, String orderDate,
                           int warehouseId, String warehouseName) {
            this.deliveryIdInt  = deliveryId;
            this.warehouseIdInt = warehouseId;
            this.numItemsInt    = numItems;

            this.deliveryId.set(String.valueOf(deliveryId));
            this.orderId.set(String.valueOf(orderId));
            this.address.set(address);
            this.numItems.set(String.valueOf(numItems));
            this.driver.set(driver);
            this.orderDate.set(orderDate);
            this.warehouseName.set(warehouseName);
        }

        public int getDeliveryIdInt()  { return deliveryIdInt; }
        public int getWarehouseIdInt() { return warehouseIdInt; }
        public int getNumItemsInt()    { return numItemsInt; }

        public StringProperty deliveryIdProperty()    { return deliveryId; }
        public StringProperty orderIdProperty()       { return orderId; }
        public StringProperty addressProperty()       { return address; }
        public StringProperty numItemsProperty()      { return numItems; }
        public StringProperty driverProperty()        { return driver; }
        public StringProperty orderDateProperty()     { return orderDate; }
        public StringProperty warehouseNameProperty() { return warehouseName; }
    }
    
    /**
     * Inserts 3 fresh dummy pending deliveries for demo purposes.
     */
    public boolean insertDemoDeliveries() {
        String sql = "INSERT INTO Delivery (orderID, customerAddress, orderStatus, " +
                     "orderDate, numOfItems, driverID, warehouseID) VALUES (?,?,?,?,?,?,?)";

        // Demo data — cycles through warehouses 1, 2, 3
        int[][] demos = {
            {1, 1, 3},  // orderID, warehouseID, numItems
            {2, 2, 5},
            {3, 3, 2}
        };
        String[] addresses = {
            "123 High Street, London",
            "45 Baker Street, Manchester",
            "78 Park Lane, Birmingham"
        };
        String today = java.time.LocalDate.now().toString();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < demos.length; i++) {
                stmt.setInt(1, demos[i][0]);
                stmt.setString(2, addresses[i]);
                stmt.setString(3, "Pending");
                stmt.setString(4, today);
                stmt.setInt(5, demos[i][2]);
                stmt.setInt(6, i + 1);       // driverID
                stmt.setInt(7, demos[i][1]); // warehouseID
                stmt.addBatch();
            }
            stmt.executeBatch();
            return true;

        } catch (SQLException e) {
            System.err.println("DeliveryService.insertDemoDeliveries error: " + e.getMessage());
            return false;
        }
    }
}