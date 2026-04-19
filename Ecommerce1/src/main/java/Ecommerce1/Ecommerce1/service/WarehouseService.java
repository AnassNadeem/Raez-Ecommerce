package Ecommerce1.Ecommerce1.service;

import Ecommerce1.Ecommerce1.DatabaseConnection;
import Ecommerce1.Ecommerce1.model.LowStockRow;
import Ecommerce1.Ecommerce1.model.Product;
import Ecommerce1.Ecommerce1.model.Warehouse;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WarehouseService {

    // ====================================================
    // DATABASE LOAD
    // ====================================================

    public ObservableList<Warehouse> loadWarehousesFromDb() {
        ObservableList<Warehouse> result = FXCollections.observableArrayList();

        String warehouseSql = "SELECT warehouseID, warehouseName, location, capacityLimit, warehouseCode FROM Warehouse";
        String inventorySql = "SELECT p.productID, p.name, ir.quantityOnHand, " +
                              "ir.minStockThreshold, ir.reorderQuantity, ir.lastRestockDate " +
                              "FROM InventoryRecord ir " +
                              "JOIN Product p ON ir.productID = p.productID " +
                              "WHERE ir.warehouseID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement warehouseStmt = conn.prepareStatement(warehouseSql);
             ResultSet warehouseRs = warehouseStmt.executeQuery()) {

            while (warehouseRs.next()) {
                int    dbId     = warehouseRs.getInt("warehouseID");
                String whId     = warehouseRs.getString("warehouseCode") != null
                        ? warehouseRs.getString("warehouseCode")
                        : "WH-" + String.format("%03d", dbId);
                String name     = warehouseRs.getString("warehouseName");
                String location = warehouseRs.getString("location");
                int    capacity = warehouseRs.getInt("capacityLimit");

                Warehouse w = new Warehouse(String.valueOf(dbId), whId, name, location, "", capacity);

                try (PreparedStatement invStmt = conn.prepareStatement(inventorySql)) {
                    invStmt.setInt(1, dbId);
                    ResultSet invRs = invStmt.executeQuery();
                    while (invRs.next()) {
                        Product p = new Product(
                                String.valueOf(invRs.getInt("productID")),
                                invRs.getString("name"),
                                "PRD-" + invRs.getInt("productID"),
                                invRs.getInt("quantityOnHand"),
                                invRs.getInt("minStockThreshold"),
                                invRs.getInt("reorderQuantity"),
                                invRs.getString("lastRestockDate") != null
                                        ? invRs.getString("lastRestockDate") : ""
                        );
                        w.getProducts().add(p);
                    }
                }
                result.add(w);
            }

        } catch (SQLException e) {
            System.err.println("WarehouseService.loadWarehousesFromDb error: " + e.getMessage());
        }

        return result;
    }

    public ObservableList<UserProductRow> loadUserProductsFromDb() {
        ObservableList<UserProductRow> result = FXCollections.observableArrayList();

        String sql = "SELECT p.name, p.productID, ir.quantityOnHand, ir.minStockThreshold, " +
                     "w.warehouseName, w.location, COALESCE(w.productLine, 'General') AS productLine " +
                     "FROM InventoryRecord ir " +
                     "JOIN Product p ON ir.productID = p.productID " +
                     "JOIN Warehouse w ON ir.warehouseID = w.warehouseID";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String name      = rs.getString("name");
                String sku       = "PRD-" + rs.getInt("productID");
                int    qty       = rs.getInt("quantityOnHand");
                int    min       = rs.getInt("minStockThreshold");
                String warehouse = rs.getString("warehouseName") + " - " + rs.getString("location");
                String category  = rs.getString("productLine");
                result.add(new UserProductRow(name, sku, qty, min, warehouse, category));
            }

        } catch (SQLException e) {
            System.err.println("WarehouseService.loadUserProductsFromDb error: " + e.getMessage());
        }

        return result;
    }

    // ====================================================
    // DATABASE SAVE — WAREHOUSE
    // ====================================================

    public int saveWarehouseToDb(String name, String location, String contactEmail, int capacity) {
        String sql = "INSERT INTO Warehouse (warehouseName, location, contactEmail, capacityLimit, warehouseCode) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name);
            stmt.setString(2, location);
            stmt.setString(3, contactEmail);
            stmt.setInt(4, capacity);
            stmt.setString(5, "WH-TEMP");
            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                int newId = keys.getInt(1);
                String whCode = getNextWarehouseCode(conn);
                try (PreparedStatement update = conn.prepareStatement(
                        "UPDATE Warehouse SET warehouseCode=? WHERE warehouseID=?")) {
                    update.setString(1, whCode);
                    update.setInt(2, newId);
                    update.executeUpdate();
                }
                return newId;
            }

        } catch (SQLException e) {
            System.err.println("WarehouseService.saveWarehouseToDb error: " + e.getMessage());
        }
        return -1;
    }

    public boolean updateWarehouseInDb(int warehouseDbId, String name, String location,
                                        String contactEmail, int capacity) {
        String sql = "UPDATE Warehouse SET warehouseName=?, location=?, contactEmail=?, " +
                     "capacityLimit=? WHERE warehouseID=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, location);
            stmt.setString(3, contactEmail);
            stmt.setInt(4, capacity);
            stmt.setInt(5, warehouseDbId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("WarehouseService.updateWarehouseInDb error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteWarehouseFromDb(int warehouseDbId) {
        String sql = "DELETE FROM Warehouse WHERE warehouseID=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, warehouseDbId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("WarehouseService.deleteWarehouseFromDb error: " + e.getMessage());
            return false;
        }
    }

    // ====================================================
    // DATABASE SAVE — PRODUCT / INVENTORY
    // ====================================================

    public int saveProductToDb(int warehouseDbId, String name, int quantity,
                                int minThreshold, int reorderLevel,
                                String lastRestock, double price) {
        String insertProduct   = "INSERT INTO Product (name, price, stock, status) VALUES (?, ?, ?, 'active')";
        String insertInventory = "INSERT INTO InventoryRecord (warehouseID, productID, quantityOnHand, " +
                                 "minStockThreshold, reorderQuantity, lastRestockDate) VALUES (?,?,?,?,?,?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            int productId;
            try (PreparedStatement ps = conn.prepareStatement(insertProduct, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setDouble(2, price);
                ps.setInt(3, quantity);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (!keys.next()) { conn.rollback(); return -1; }
                productId = keys.getInt(1);
            }

            try (PreparedStatement ps = conn.prepareStatement(insertInventory)) {
                ps.setInt(1, warehouseDbId);
                ps.setInt(2, productId);
                ps.setInt(3, quantity);
                ps.setInt(4, minThreshold);
                ps.setInt(5, reorderLevel);
                ps.setString(6, lastRestock.isEmpty() ? null : lastRestock);
                ps.executeUpdate();
            }

            conn.commit();
            return productId;

        } catch (SQLException e) {
            System.err.println("WarehouseService.saveProductToDb error: " + e.getMessage());
            return -1;
        }
    }

    public boolean updateProductInDb(int productDbId, int warehouseDbId, String name,
                                      int quantity, int minThreshold,
                                      int reorderLevel, String lastRestock) {
        String updateProduct   = "UPDATE Product SET name=?, stock=? WHERE productID=?";
        String updateInventory = "UPDATE InventoryRecord SET quantityOnHand=?, minStockThreshold=?, " +
                                 "reorderQuantity=?, lastRestockDate=? " +
                                 "WHERE warehouseID=? AND productID=?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(updateProduct)) {
                ps.setString(1, name);
                ps.setInt(2, quantity);
                ps.setInt(3, productDbId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(updateInventory)) {
                ps.setInt(1, quantity);
                ps.setInt(2, minThreshold);
                ps.setInt(3, reorderLevel);
                ps.setString(4, lastRestock.isEmpty() ? null : lastRestock);
                ps.setInt(5, warehouseDbId);
                ps.setInt(6, productDbId);
                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("WarehouseService.updateProductInDb error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteProductFromDb(int productDbId, int warehouseDbId) {
        String deleteInventory = "DELETE FROM InventoryRecord WHERE productID=? AND warehouseID=?";
        String deleteProduct   = "DELETE FROM Product WHERE productID=?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(deleteInventory)) {
                ps.setInt(1, productDbId);
                ps.setInt(2, warehouseDbId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(deleteProduct)) {
                ps.setInt(1, productDbId);
                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("WarehouseService.deleteProductFromDb error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStockTransferInDb(int fromProductDbId, int fromWarehouseDbId,
                                            int toProductDbId, int toWarehouseDbId,
                                            int quantity) {
        String subtract = "UPDATE InventoryRecord SET quantityOnHand = quantityOnHand - ? " +
                          "WHERE productID=? AND warehouseID=?";
        String add      = "UPDATE InventoryRecord SET quantityOnHand = quantityOnHand + ? " +
                          "WHERE productID=? AND warehouseID=?";
        String insert   = "INSERT INTO InventoryRecord (warehouseID, productID, quantityOnHand) VALUES (?,?,?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(subtract)) {
                ps.setInt(1, quantity);
                ps.setInt(2, fromProductDbId);
                ps.setInt(3, fromWarehouseDbId);
                ps.executeUpdate();
            }

            String check = "SELECT COUNT(*) FROM InventoryRecord WHERE productID=? AND warehouseID=?";
            int count = 0;
            try (PreparedStatement ps = conn.prepareStatement(check)) {
                ps.setInt(1, toProductDbId);
                ps.setInt(2, toWarehouseDbId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) count = rs.getInt(1);
            }

            if (count > 0) {
                try (PreparedStatement ps = conn.prepareStatement(add)) {
                    ps.setInt(1, quantity);
                    ps.setInt(2, toProductDbId);
                    ps.setInt(3, toWarehouseDbId);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(insert)) {
                    ps.setInt(1, toWarehouseDbId);
                    ps.setInt(2, toProductDbId);
                    ps.setInt(3, quantity);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("WarehouseService.updateStockTransferInDb error: " + e.getMessage());
            return false;
        }
    }

    // ====================================================
    // BUSINESS LOGIC
    // ====================================================

    public TransferResult transferStock(Warehouse from, Warehouse to,
                                        Product product, int quantity) {
        if (from == null || to == null || product == null)
            return TransferResult.fail("Invalid transfer parameters.");
        if (from == to)
            return TransferResult.fail("Cannot transfer to the same warehouse.");
        if (quantity <= 0)
            return TransferResult.fail("Quantity must be a positive number.");
        if (quantity > product.getQuantity())
            return TransferResult.fail("Insufficient stock. Available: " + product.getQuantity() + " units.");
        if (to.getAvailableSpace() < quantity)
            return TransferResult.fail("Transfer would exceed destination warehouse capacity. " +
                    "Available space: " + to.getAvailableSpace() + " units.");

        product.setQuantity(product.getQuantity() - quantity);

        Product existing = to.getProducts().stream()
                .filter(p -> p.getSku().equalsIgnoreCase(product.getSku()))
                .findFirst().orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
        } else {
            Product copy = new Product("p" + System.currentTimeMillis(),
                    product.getName(), product.getSku(), quantity,
                    product.getMinThreshold(), product.getReorderLevel(), product.getLastRestock());
            to.getProducts().add(copy);
        }

        return TransferResult.success();
    }

    public AddProductResult addProduct(Warehouse warehouse, String name, String sku,
                                       int quantity, int minThreshold,
                                       int reorderLevel, String lastRestock) {
        if (warehouse == null)
            return AddProductResult.fail("Please select a warehouse.");
        if (warehouse.hasProductWithSku(sku))
            return AddProductResult.fail("A product with this SKU already exists in the selected warehouse.");
        if (warehouse.getAvailableSpace() < quantity)
            return AddProductResult.fail("Adding this product would exceed warehouse capacity. " +
                    "Available space: " + warehouse.getAvailableSpace() + " units.");

        Product newProduct = new Product("p" + System.currentTimeMillis(),
                name, sku, quantity, minThreshold, reorderLevel, lastRestock);
        warehouse.getProducts().add(newProduct);
        return AddProductResult.success(newProduct);
    }

    public UpdateProductResult updateProduct(Warehouse warehouse, Product original,
                                             String name, String sku, int quantity,
                                             int minThreshold, int reorderLevel) {
        if (!sku.equalsIgnoreCase(original.getSku()) && warehouse.hasProductWithSku(sku))
            return UpdateProductResult.fail("A product with this SKU already exists in this warehouse.");

        int capacityDiff = quantity - original.getQuantity();
        if (warehouse.getCurrentStock() + capacityDiff > warehouse.getMaxCapacity()) {
            int available = warehouse.getMaxCapacity() - warehouse.getCurrentStock() + original.getQuantity();
            return UpdateProductResult.fail("This change would exceed warehouse capacity. " +
                    "Available space: " + available + " units.");
        }

        Product updated = new Product(original.getId(), name, sku, quantity,
                minThreshold, reorderLevel, original.getLastRestock());
        return UpdateProductResult.success(updated);
    }

    public List<LowStockRow> getLowStockRows(ObservableList<Warehouse> warehouses) {
        List<LowStockRow> rows = new ArrayList<>();
        for (Warehouse w : warehouses)
            for (Product p : w.getProducts())
                if (p.isLowStock())
                    rows.add(new LowStockRow(p.getName(), p.getSku(), p.getQuantity(), w.getLocation()));
        return rows;
    }

    public int getTotalStock(ObservableList<Warehouse> warehouses) {
        return warehouses.stream().mapToInt(Warehouse::getCurrentStock).sum();
    }

    public int getCapacityUsagePercent(ObservableList<Warehouse> warehouses) {
        int totalStock = getTotalStock(warehouses);
        int totalMax   = warehouses.stream().mapToInt(Warehouse::getMaxCapacity).sum();
        return totalMax == 0 ? 0 : Math.round((totalStock * 100f) / totalMax);
    }

    // ====================================================
    // WAREHOUSE CODE HELPER
    // ====================================================

    private String getNextWarehouseCode(Connection conn) throws SQLException {
        String sql = "SELECT warehouseCode FROM Warehouse ORDER BY warehouseCode";
        int next = 1;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String code = rs.getString("warehouseCode");
                if (code != null && code.startsWith("WH-")) {
                    try {
                        int num = Integer.parseInt(code.substring(3));
                        if (num == next) next++;
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        return "WH-" + String.format("%03d", next);
    }

    // ====================================================
    // USER PRODUCT ROW MODEL
    // ====================================================

    public static class UserProductRow {
        private final String name;
        private final String sku;
        private final int    quantity;
        private final int    minThreshold;
        private final String warehouse;
        private final String category;

        public UserProductRow(String name, String sku, int quantity,
                               int minThreshold, String warehouse, String category) {
            this.name         = name;
            this.sku          = sku;
            this.quantity     = quantity;
            this.minThreshold = minThreshold;
            this.warehouse    = warehouse;
            this.category     = category;
        }

        public String getName()         { return name; }
        public String getSku()          { return sku; }
        public int    getQuantity()     { return quantity; }
        public int    getMinThreshold() { return minThreshold; }
        public String getWarehouse()    { return warehouse; }
        public String getCategory()     { return category; }
        public String getStatus()       { return quantity < minThreshold ? "Low Stock" : "In Stock"; }
    }

    // ====================================================
    // RESULT CLASSES
    // ====================================================

    public static class TransferResult {
        private final boolean success;
        private final String  message;
        private TransferResult(boolean success, String message) { this.success = success; this.message = message; }
        public static TransferResult success()            { return new TransferResult(true, null); }
        public static TransferResult fail(String message) { return new TransferResult(false, message); }
        public boolean isSuccess()  { return success; }
        public String  getMessage() { return message; }
    }

    public static class AddProductResult {
        private final boolean success;
        private final String  message;
        private final Product product;
        private AddProductResult(boolean success, String message, Product product) {
            this.success = success; this.message = message; this.product = product;
        }
        public static AddProductResult success(Product p)   { return new AddProductResult(true, null, p); }
        public static AddProductResult fail(String message) { return new AddProductResult(false, message, null); }
        public boolean isSuccess()  { return success; }
        public String  getMessage() { return message; }
        public Product getProduct() { return product; }
    }

    public static class UpdateProductResult {
        private final boolean success;
        private final String  message;
        private final Product product;
        private UpdateProductResult(boolean success, String message, Product product) {
            this.success = success; this.message = message; this.product = product;
        }
        public static UpdateProductResult success(Product p)   { return new UpdateProductResult(true, null, p); }
        public static UpdateProductResult fail(String message) { return new UpdateProductResult(false, message, null); }
        public boolean isSuccess()  { return success; }
        public String  getMessage() { return message; }
        public Product getProduct() { return product; }
    }
}