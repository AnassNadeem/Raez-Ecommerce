package Ecommerce1.Ecommerce1;

import Ecommerce1.Ecommerce1.model.LowStockRow;
import Ecommerce1.Ecommerce1.model.Product;
import Ecommerce1.Ecommerce1.model.Warehouse;
import Ecommerce1.Ecommerce1.service.DeliveryService;
import Ecommerce1.Ecommerce1.service.ReportService;
import Ecommerce1.Ecommerce1.service.WarehouseService;
import Ecommerce1.Ecommerce1.util.DialogUtil;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Set;
import java.util.stream.Collectors;

public class StaffDashboardController {

    private final WarehouseService warehouseService = new WarehouseService();
    private final DeliveryService  deliveryService  = new DeliveryService();

    @FXML private Button toggleWarehousesBtn;
    @FXML private Button toggleReportBtn;

    @FXML private VBox lowStockCard;
    @FXML private TableView<LowStockRow> lowStockTable;
    @FXML private TableColumn<LowStockRow, String>  lsProductCol;
    @FXML private TableColumn<LowStockRow, String>  lsSkuCol;
    @FXML private TableColumn<LowStockRow, Integer> lsQtyCol;
    @FXML private TableColumn<LowStockRow, String>  lsWarehouseCol;

    @FXML private VBox  reportCard;
    @FXML private Label totalStockLabel;
    @FXML private Label lowStockCountLabel;
    @FXML private Label capacityUsageLabel;

    @FXML private VBox tablesSplit;

    @FXML private TableView<Warehouse> warehousesTable;
    @FXML private TableColumn<Warehouse, String>  wIdCol;
    @FXML private TableColumn<Warehouse, String>  wNameCol;
    @FXML private TableColumn<Warehouse, String>  wLocationCol;
    @FXML private TableColumn<Warehouse, String>  wLineCol;
    @FXML private TableColumn<Warehouse, String>  wCapacityCol;
    @FXML private TableColumn<Warehouse, Integer> wLowCountCol;
    @FXML private TableColumn<Warehouse, Void>    wActionsCol;

    @FXML private Label              productsTitle;
    @FXML private TableView<Product> productsTable;
    @FXML private TableColumn<Product, String>  pNameCol;
    @FXML private TableColumn<Product, String>  pSkuCol;
    @FXML private TableColumn<Product, Integer> pQtyCol;
    @FXML private TableColumn<Product, Integer> pMinCol;
    @FXML private TableColumn<Product, String>  pRestockCol;
    @FXML private TableColumn<Product, Integer> pReorderCol;

    @FXML private VBox deliveryCard;
    @FXML private TableView<DeliveryService.DeliveryRow>   deliveryTable;
    @FXML private TableColumn<DeliveryService.DeliveryRow, String> delIdCol;
    @FXML private TableColumn<DeliveryService.DeliveryRow, String> delOrderCol;
    @FXML private TableColumn<DeliveryService.DeliveryRow, String> delAddressCol;
    @FXML private TableColumn<DeliveryService.DeliveryRow, String> delItemsCol;
    @FXML private TableColumn<DeliveryService.DeliveryRow, String> delDriverCol;
    @FXML private TableColumn<DeliveryService.DeliveryRow, String> delWarehouseCol;
    @FXML private TableColumn<DeliveryService.DeliveryRow, String> delDateCol;
    @FXML private TableColumn<DeliveryService.DeliveryRow, Void>   delActionsCol;

    private final ObservableList<Warehouse>   warehouses      = FXCollections.observableArrayList();
    private final ObservableList<Product>     currentProducts = FXCollections.observableArrayList();
    private final ObservableList<LowStockRow> lowStockRows    = FXCollections.observableArrayList();
    private final ObservableList<DeliveryService.DeliveryRow> deliveries = FXCollections.observableArrayList();

    private Runnable onLogout;
    public void setOnLogout(Runnable onLogout) { this.onLogout = onLogout; }

    @FXML private void onAddDemoDeliveries() {
        boolean ok = deliveryService.insertDemoDeliveries();
        if (ok) {
            refreshDeliveries();
            DialogUtil.info("Demo Deliveries Added",
                    "3 new pending deliveries have been added!\nYour teacher can now confirm or reject them.");
        } else {
            DialogUtil.info("Error", "Could not add demo deliveries.");
        }
    }

    @FXML
    private void initialize() {
        wireColumns();
        wireActionButtons();
        wireLowStockHighlight();
        wireDeliveryButtons();

        warehousesTable.setItems(warehouses);
        productsTable.setItems(currentProducts);
        lowStockTable.setItems(lowStockRows);
        deliveryTable.setItems(deliveries);

        warehouses.setAll(warehouseService.loadWarehousesFromDb());

        warehousesTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldW, newW) -> {
                    if (newW == null) {
                        currentProducts.clear();
                        productsTitle.setText("Products");
                    } else {
                        currentProducts.setAll(newW.getProducts());
                        productsTitle.setText("Products in " + newW.getName());
                    }
                });

        refreshComputedUI();
        refreshDeliveries();
        if (!warehouses.isEmpty()) warehousesTable.getSelectionModel().select(0);
    }

    private void wireColumns() {
        lsProductCol.setCellValueFactory(c -> c.getValue().productNameProperty());
        lsSkuCol.setCellValueFactory(c -> c.getValue().skuProperty());
        lsQtyCol.setCellValueFactory(c -> c.getValue().qtyProperty().asObject());
        lsWarehouseCol.setCellValueFactory(c -> c.getValue().warehouseLocationProperty());

        wIdCol.setCellValueFactory(c -> c.getValue().warehouseIdProperty());
        wNameCol.setCellValueFactory(c -> c.getValue().nameProperty());
        wLocationCol.setCellValueFactory(c -> c.getValue().locationProperty());
        wLineCol.setCellValueFactory(c -> c.getValue().productLineProperty());
        wCapacityCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFormattedCapacity()));
        wLowCountCol.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(
                c.getValue().getLowStockCount()).asObject());

        pNameCol.setCellValueFactory(c -> c.getValue().nameProperty());
        pSkuCol.setCellValueFactory(c -> c.getValue().skuProperty());
        pQtyCol.setCellValueFactory(c -> c.getValue().quantityProperty().asObject());
        pMinCol.setCellValueFactory(c -> c.getValue().minThresholdProperty().asObject());
        pRestockCol.setCellValueFactory(c -> c.getValue().lastRestockProperty());
        pReorderCol.setCellValueFactory(c -> c.getValue().reorderLevelProperty().asObject());

        delIdCol.setCellValueFactory(c -> c.getValue().deliveryIdProperty());
        delOrderCol.setCellValueFactory(c -> c.getValue().orderIdProperty());
        delAddressCol.setCellValueFactory(c -> c.getValue().addressProperty());
        delItemsCol.setCellValueFactory(c -> c.getValue().numItemsProperty());
        delDriverCol.setCellValueFactory(c -> c.getValue().driverProperty());
        delWarehouseCol.setCellValueFactory(c -> c.getValue().warehouseNameProperty());
        delDateCol.setCellValueFactory(c -> c.getValue().orderDateProperty());
    }

    private void wireDeliveryButtons() {
        delActionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button confirmBtn = new Button("✔ Confirm");
            private final Button rejectBtn  = new Button("✘ Reject");
            private final HBox   box        = new HBox(6, confirmBtn, rejectBtn);

            {
                confirmBtn.setStyle(
                    "-fx-background-color: #16a34a; -fx-text-fill: white;" +
                    "-fx-font-size:11px; -fx-padding: 4 10; -fx-background-radius: 5;");
                rejectBtn.setStyle(
                    "-fx-background-color: #dc2626; -fx-text-fill: white;" +
                    "-fx-font-size:11px; -fx-padding: 4 10; -fx-background-radius: 5;");

                confirmBtn.setOnAction(e -> {
                    DeliveryService.DeliveryRow row = getTableRow().getItem();
                    if (row != null) {
                        DeliveryService.ConfirmResult result = deliveryService.confirmDelivery(
                                row.getDeliveryIdInt(),
                                row.getNumItemsInt(),
                                row.getWarehouseIdInt()
                        );
                        if (result.isSuccess()) {
                            warehouses.setAll(warehouseService.loadWarehousesFromDb());
                            refreshComputedUI();
                            refreshDeliveries();
                            DialogUtil.info("Delivery Confirmed! ✅",
                                    "Delivery #" + row.getDeliveryIdInt() + " to " +
                                    row.warehouseNameProperty().get() + " confirmed!\n" +
                                    row.getNumItemsInt() + " units have been added to warehouse stock.");
                        } else {
                            DialogUtil.info("Error", "Could not confirm delivery. Check database.");
                        }
                    }
                });

                rejectBtn.setOnAction(e -> {
                    DeliveryService.DeliveryRow row = getTableRow().getItem();
                    if (row != null && DialogUtil.confirm("Reject Delivery",
                            "Are you sure you want to reject delivery #" +
                            row.getDeliveryIdInt() + " to " +
                            row.warehouseNameProperty().get() + "?")) {
                        boolean ok = deliveryService.rejectDelivery(row.getDeliveryIdInt());
                        if (ok) {
                            refreshDeliveries();
                            DialogUtil.info("Rejected",
                                    "Delivery #" + row.getDeliveryIdInt() + " has been rejected.");
                        } else {
                            DialogUtil.info("Error", "Could not reject delivery.");
                        }
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void wireActionButtons() {
        wActionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button viewBtn   = new Button("View Stock");
            private final Button editBtn   = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox   box       = new HBox(4, viewBtn, editBtn, deleteBtn);

            {
                viewBtn.getStyleClass().add("primary-button");
                editBtn.getStyleClass().add("neutral-button");
                deleteBtn.getStyleClass().add("danger-button");
                viewBtn.setStyle("-fx-font-size:11px; -fx-padding: 4 8;");
                editBtn.setStyle("-fx-font-size:11px; -fx-padding: 4 8;");
                deleteBtn.setStyle("-fx-font-size:11px; -fx-padding: 4 8;");

                viewBtn.setOnAction(e -> {
                    Warehouse w = getTableRow().getItem();
                    if (w != null) {
                        warehousesTable.getSelectionModel().select(w);
                        currentProducts.setAll(w.getProducts());
                        productsTitle.setText("Products in " + w.getName());
                    }
                });
                editBtn.setOnAction(e -> {
                    warehousesTable.getSelectionModel().select(getTableRow().getItem());
                    onEditWarehouse();
                });
                deleteBtn.setOnAction(e -> {
                    warehousesTable.getSelectionModel().select(getTableRow().getItem());
                    onDeleteWarehouse();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void wireLowStockHighlight() {
        pQtyCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().removeAll("low-stock-cell");
                } else {
                    setText(String.valueOf(item));
                    Product p = getTableRow() == null ? null : (Product) getTableRow().getItem();
                    boolean low = p != null && p.isLowStock();
                    if (low) {
                        if (!getStyleClass().contains("low-stock-cell")) getStyleClass().add("low-stock-cell");
                    } else {
                        getStyleClass().removeAll("low-stock-cell");
                    }
                }
            }
        });
    }

    @FXML private void onLogout() { if (onLogout != null) onLogout.run(); }

    @FXML private void onToggleWarehouses() {
        boolean visible = tablesSplit.isVisible();
        tablesSplit.setVisible(!visible);
        tablesSplit.setManaged(!visible);
        toggleWarehousesBtn.setText(visible ? "Show Warehouses" : "Hide Warehouses");
    }

    @FXML private void onToggleReport() {
        boolean show = !reportCard.isVisible();
        reportCard.setVisible(show);
        reportCard.setManaged(show);
        toggleReportBtn.setText(show ? "Hide Report" : "Generate Report");
        refreshComputedUI();
    }

    @FXML private void onRefreshDeliveries() {
        refreshDeliveries();
        DialogUtil.info("Refreshed", "Delivery list has been refreshed.");
    }

    @FXML
    private void onAddWarehouse() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AddWarehouseDialog.fxml"));
            Stage dialogStage = buildDialog("Add Warehouse", loader, 520, 360);
            AddWarehouseDialogController c = loader.getController();
            c.setStage(dialogStage);
            Set<String> ids = warehouses.stream().map(Warehouse::getWarehouseId).collect(Collectors.toSet());
            c.setExistingWarehouseIds(ids);
            dialogStage.showAndWait();

            AddWarehouseDialogController.Result r = c.getResult();
            if (r != null) {
                int dbId = warehouseService.saveWarehouseToDb(r.name, r.location, "", r.maxCapacity);
                if (dbId == -1) { DialogUtil.info("Error", "Could not save warehouse to database."); return; }

                // Reload from DB so warehouse code is always correct
                warehouses.setAll(warehouseService.loadWarehousesFromDb());
                refreshComputedUI();

                // Select the newly added warehouse
                warehouses.stream()
                        .filter(w -> w.getId().equals(String.valueOf(dbId)))
                        .findFirst()
                        .ifPresent(w -> warehousesTable.getSelectionModel().select(w));
            }
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.info("Error", "Could not open Add Warehouse dialog.");
        }
    }

    @FXML
    private void onAddProduct() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AddProductDialog.fxml"));
            Stage dialogStage = buildDialog("Add Product", loader, 540, 420);
            AddProductDialogController c = loader.getController();
            c.setStage(dialogStage);
            c.setWarehouses(warehouses, warehousesTable.getSelectionModel().getSelectedItem());
            dialogStage.showAndWait();

            AddProductDialogController.Result r = c.getResult();
            if (r != null) {
                WarehouseService.AddProductResult result = warehouseService.addProduct(
                        r.warehouse, r.name, r.sku, r.quantity,
                        r.minThreshold, r.reorderLevel, r.lastRestock);
                if (!result.isSuccess()) { DialogUtil.info("Error", result.getMessage()); return; }

                int warehouseDbId = Integer.parseInt(r.warehouse.getId());
                int productDbId   = warehouseService.saveProductToDb(
                        warehouseDbId, r.name, r.quantity,
                        r.minThreshold, r.reorderLevel, r.lastRestock, 0.0);
                if (productDbId == -1)
                    DialogUtil.info("Warning", "Product added in app but could not save to database.");

                Warehouse nowSelected = warehousesTable.getSelectionModel().getSelectedItem();
                if (nowSelected != null && nowSelected == r.warehouse)
                    currentProducts.setAll(nowSelected.getProducts());
                refreshComputedUI();
            }
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.info("Error", "Could not open Add Product dialog.");
        }
    }

    @FXML
    private void onTransferStock() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/TransferStockDialog.fxml"));
            Stage dialogStage = buildDialog("Transfer Stock", loader, 560, 340);
            TransferStockDialogController c = loader.getController();
            c.setStage(dialogStage);
            c.setWarehouses(warehouses);
            dialogStage.showAndWait();

            TransferStockDialogController.Result r = c.getResult();
            if (r != null) {
                WarehouseService.TransferResult result = warehouseService.transferStock(
                        r.from, r.to, r.product, r.quantity);
                if (!result.isSuccess()) { DialogUtil.info("Error", result.getMessage()); return; }

                int fromDbId    = Integer.parseInt(r.from.getId());
                int toDbId      = Integer.parseInt(r.to.getId());
                int productDbId = Integer.parseInt(r.product.getId());
                warehouseService.updateStockTransferInDb(productDbId, fromDbId, productDbId, toDbId, r.quantity);

                String selectedId = warehousesTable.getSelectionModel().getSelectedItem() != null
                        ? warehousesTable.getSelectionModel().getSelectedItem().getId() : null;

                warehouses.setAll(warehouseService.loadWarehousesFromDb());
                refreshComputedUI();

                if (selectedId != null) {
                    warehouses.stream()
                            .filter(w -> w.getId().equals(selectedId))
                            .findFirst()
                            .ifPresent(w -> {
                                warehousesTable.getSelectionModel().select(w);
                                currentProducts.setAll(w.getProducts());
                                productsTitle.setText("Products in " + w.getName());
                            });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.info("Error", "Could not open Transfer Stock dialog.");
        }
    }

    @FXML
    private void onEditProduct() {
        Warehouse w = warehousesTable.getSelectionModel().getSelectedItem();
        Product   p = productsTable.getSelectionModel().getSelectedItem();
        if (w == null || p == null) { DialogUtil.info("No selection", "Select a warehouse and a product first."); return; }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EditProductDialog.fxml"));
            Stage dialogStage = buildDialog("Edit Product", loader, 520, 360);
            EditProductDialogController c = loader.getController();
            c.setStage(dialogStage);
            c.setData(w, p);
            dialogStage.showAndWait();

            EditProductDialogController.Result r = c.getResult();
            if (r != null) {
                WarehouseService.UpdateProductResult result = warehouseService.updateProduct(
                        w, p, r.name, r.sku, r.quantity, r.minThreshold, r.reorderLevel);
                if (!result.isSuccess()) { DialogUtil.info("Error", result.getMessage()); return; }

                try {
                    warehouseService.updateProductInDb(Integer.parseInt(p.getId()),
                            Integer.parseInt(w.getId()), r.name, r.quantity,
                            r.minThreshold, r.reorderLevel, p.getLastRestock());
                } catch (NumberFormatException ignored) {}

                for (int i = 0; i < w.getProducts().size(); i++) {
                    if (w.getProducts().get(i).getId().equals(p.getId())) {
                        w.getProducts().set(i, result.getProduct()); break;
                    }
                }
                currentProducts.setAll(w.getProducts());
                refreshComputedUI();
                productsTable.getSelectionModel().select(result.getProduct());
            }
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.info("Error", "Could not open Edit Product dialog.");
        }
    }

    @FXML
    private void onEditWarehouse() {
        Warehouse w = warehousesTable.getSelectionModel().getSelectedItem();
        if (w == null) { DialogUtil.info("No selection", "Select a warehouse first."); return; }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EditWarehouseDialog.fxml"));
            Stage dialogStage = buildDialog("Edit Warehouse", loader, 520, 360);
            EditWarehouseDialogController c = loader.getController();
            c.setStage(dialogStage);
            Set<String> ids = warehouses.stream().map(Warehouse::getWarehouseId).collect(Collectors.toSet());
            c.setExistingWarehouseIds(ids);
            c.setWarehouse(w);
            dialogStage.showAndWait();

            Warehouse updated = c.getResult();
            if (updated != null) {
                try {
                    warehouseService.updateWarehouseInDb(Integer.parseInt(w.getId()),
                            updated.getName(), updated.getLocation(), "", updated.getMaxCapacity());
                } catch (NumberFormatException ignored) {}

                for (int i = 0; i < warehouses.size(); i++) {
                    if (warehouses.get(i).getId().equals(w.getId())) {
                        warehouses.set(i, updated); break;
                    }
                }
                refreshComputedUI();
                warehousesTable.getSelectionModel().select(updated);
            }
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.info("Error", "Could not open Edit Warehouse dialog.");
        }
    }

    @FXML
    private void onDeleteWarehouse() {
        Warehouse w = warehousesTable.getSelectionModel().getSelectedItem();
        if (w == null) { DialogUtil.info("No selection", "Select a warehouse first."); return; }

        if (DialogUtil.confirm("Delete warehouse?", "Are you sure you want to delete this warehouse?")) {
            try { warehouseService.deleteWarehouseFromDb(Integer.parseInt(w.getId())); }
            catch (NumberFormatException ignored) {}

            // Reload from DB so warehouse codes are always correct after deletion
            warehouses.setAll(warehouseService.loadWarehousesFromDb());
            currentProducts.clear();
            productsTitle.setText("Products");
            refreshComputedUI();
        }
    }

    @FXML
    private void onDeleteProduct() {
        Warehouse w = warehousesTable.getSelectionModel().getSelectedItem();
        Product   p = productsTable.getSelectionModel().getSelectedItem();
        if (w == null || p == null) { DialogUtil.info("No selection", "Select a warehouse and a product."); return; }

        if (DialogUtil.confirm("Delete product?", "Are you sure you want to delete this product?")) {
            try {
                warehouseService.deleteProductFromDb(Integer.parseInt(p.getId()), Integer.parseInt(w.getId()));
            } catch (NumberFormatException ignored) {}
            w.getProducts().remove(p);
            currentProducts.remove(p);
            refreshComputedUI();
        }
    }

    @FXML private void onResetData() {
        if (DialogUtil.confirm("Reset data?", "Reload data from the database?")) {
            warehouses.setAll(warehouseService.loadWarehousesFromDb());
            refreshComputedUI();
            refreshDeliveries();
            if (!warehouses.isEmpty()) warehousesTable.getSelectionModel().select(0);
            DialogUtil.info("Reset", "Data has been reloaded from the database.");
        }
    }

    @FXML private void onDownloadReport() {
        try {
            String fileName = "InventoryReport_" + java.time.LocalDate.now() + ".pdf";
            String filePath = System.getProperty("user.dir") + java.io.File.separator + fileName;

            new ReportService().generateReport(filePath, warehouses,
                    new java.util.ArrayList<>(lowStockRows),
                    warehouseService.getTotalStock(warehouses),
                    lowStockRows.size(),
                    warehouseService.getCapacityUsagePercent(warehouses));

            DialogUtil.info("Report Downloaded", "PDF saved to:\n" + filePath);
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.info("Error", "Could not generate PDF: " + e.getMessage());
        }
    }

    private void refreshDeliveries() {
        deliveries.setAll(deliveryService.loadPendingDeliveries());
    }

    private void refreshComputedUI() {
        lowStockRows.setAll(warehouseService.getLowStockRows(warehouses));
        boolean showLowStock = !lowStockRows.isEmpty();
        lowStockCard.setVisible(showLowStock);
        lowStockCard.setManaged(showLowStock);

        totalStockLabel.setText(warehouseService.getTotalStock(warehouses) + " units");
        lowStockCountLabel.setText(String.valueOf(lowStockRows.size()));
        capacityUsageLabel.setText(warehouseService.getCapacityUsagePercent(warehouses) + "%");
        warehousesTable.refresh();
    }

    private Stage buildDialog(String title, FXMLLoader loader, int w, int h) throws Exception {
        Stage dialogStage = new Stage();
        dialogStage.setTitle(title);
        dialogStage.initOwner(toggleWarehousesBtn.getScene().getWindow());
        dialogStage.initModality(Modality.WINDOW_MODAL);
        dialogStage.setScene(new Scene(loader.load(), w, h));
        return dialogStage;
    }
}