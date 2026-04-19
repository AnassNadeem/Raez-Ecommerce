package Ecommerce1.Ecommerce1;

import Ecommerce1.Ecommerce1.model.Product;
import Ecommerce1.Ecommerce1.model.Warehouse;
import Ecommerce1.Ecommerce1.util.DialogUtil;
import Ecommerce1.Ecommerce1.util.ValidationUtil;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

/**
 * AddProductDialogController — handles the Add Product dialog UI.
 * Validation delegated to ValidationUtil.
 *
 * OOP principles applied:
 *  - Single Responsibility: only handles dialog UI
 *  - Encapsulation: Result is an immutable data holder
 *  - Uses standalone Product/Warehouse models
 */
public class AddProductDialogController {

    @FXML private ComboBox<Warehouse> warehouseCombo;
    @FXML private TextField           nameField;
    @FXML private TextField           skuField;
    @FXML private TextField           quantityField;
    @FXML private TextField           minThresholdField;
    @FXML private TextField           reorderLevelField;
    @FXML private Label               errorLabel;

    private Stage  stage;
    private Result result;

    /**
     * Result — immutable data holder for dialog output.
     */
    public static class Result {
        public final Warehouse warehouse;
        public final String    name;
        public final String    sku;
        public final int       quantity;
        public final int       minThreshold;
        public final int       reorderLevel;
        public final String    lastRestock;

        public Result(Warehouse warehouse, String name, String sku,
                      int quantity, int minThreshold, int reorderLevel, String lastRestock) {
            this.warehouse    = warehouse;
            this.name         = name;
            this.sku          = sku;
            this.quantity     = quantity;
            this.minThreshold = minThreshold;
            this.reorderLevel = reorderLevel;
            this.lastRestock  = lastRestock;
        }
    }

    public void setStage(Stage stage) { this.stage = stage; }
    public Result getResult()         { return result; }

    public void setWarehouses(ObservableList<Warehouse> warehouses, Warehouse preselected) {
        warehouseCombo.getItems().setAll(warehouses);
        warehouseCombo.setCellFactory(cb -> warehouseCell());
        warehouseCombo.setButtonCell(warehouseCell());
        if (preselected != null) warehouseCombo.getSelectionModel().select(preselected);
    }

    @FXML private void onClose() { result = null; stage.close(); }

    @FXML
    private void onSubmit() {
        DialogUtil.hideError(errorLabel);

        Warehouse w      = warehouseCombo.getSelectionModel().getSelectedItem();
        String name      = ValidationUtil.safe(nameField.getText());
        String sku       = ValidationUtil.safe(skuField.getText());
        String qtyStr    = ValidationUtil.safe(quantityField.getText());
        String minStr    = ValidationUtil.safe(minThresholdField.getText());
        String reoStr    = ValidationUtil.safe(reorderLevelField.getText());

        if (w == null || name.isEmpty() || sku.isEmpty()
                || qtyStr.isEmpty() || minStr.isEmpty() || reoStr.isEmpty()) {
            DialogUtil.showError(errorLabel, "All fields are required.");
            return;
        }

        int qty = ValidationUtil.parseNonNegative(qtyStr);
        if (qty < 0) { DialogUtil.showError(errorLabel, "Quantity must be a non-negative number."); return; }

        int min = ValidationUtil.parseNonNegative(minStr);
        if (min < 0) { DialogUtil.showError(errorLabel, "Minimum threshold must be a non-negative number."); return; }

        int reo = ValidationUtil.parseNonNegative(reoStr);
        if (reo < 0) { DialogUtil.showError(errorLabel, "Reorder level must be a non-negative number."); return; }

        if (w.hasProductWithSku(sku)) {
            DialogUtil.showError(errorLabel, "A product with this SKU already exists in the selected warehouse.");
            return;
        }

        if (w.getMaxCapacity() > 0 && w.getAvailableSpace() < qty) {
            DialogUtil.showError(errorLabel, "Adding this product would exceed warehouse capacity. "
                    + "Available space: " + w.getAvailableSpace() + " units.");
            return;
        }
        
        result = new Result(w, name, sku, qty, min, reo, LocalDate.now().toString());
        stage.close();
    }

    private ListCell<Warehouse> warehouseCell() {
        return new ListCell<>() {
            @Override protected void updateItem(Warehouse item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " - " + item.getLocation());
            }
        };
    }
}