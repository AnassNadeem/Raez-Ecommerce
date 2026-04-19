package Ecommerce1.Ecommerce1;

import Ecommerce1.Ecommerce1.model.Product;
import Ecommerce1.Ecommerce1.model.Warehouse;
import Ecommerce1.Ecommerce1.util.DialogUtil;
import Ecommerce1.Ecommerce1.util.ValidationUtil;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.stream.Collectors;

/**
 * TransferStockDialogController — handles the Transfer Stock dialog UI.
 *
 * OOP principles applied:
 *  - Single Responsibility: only handles dialog UI
 *  - Encapsulation: Result is an immutable data holder
 *  - Uses standalone Product/Warehouse models
 */
public class TransferStockDialogController {

    @FXML private ComboBox<Warehouse> fromWarehouseCombo;
    @FXML private ComboBox<Warehouse> toWarehouseCombo;
    @FXML private ComboBox<Product>   productCombo;
    @FXML private TextField           quantityField;
    @FXML private Label               availableLabel;
    @FXML private Label               errorLabel;

    private Stage  stage;
    private Result result;

    /**
     * Result — immutable data holder for dialog output.
     */
    public static class Result {
        public final Warehouse from;
        public final Warehouse to;
        public final Product   product;
        public final int       quantity;

        public Result(Warehouse from, Warehouse to, Product product, int quantity) {
            this.from     = from;
            this.to       = to;
            this.product  = product;
            this.quantity = quantity;
        }
    }

    public void setStage(Stage stage) { this.stage = stage; }
    public Result getResult()         { return result; }

    public void setWarehouses(ObservableList<Warehouse> warehouses) {
        fromWarehouseCombo.getItems().setAll(warehouses);
        setupWarehouseCell(fromWarehouseCombo);
        setupWarehouseCell(toWarehouseCombo);

        fromWarehouseCombo.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldW, newW) -> {
                    productCombo.getItems().clear();
                    productCombo.getSelectionModel().clearSelection();
                    quantityField.clear();
                    DialogUtil.hideError(errorLabel);
                    DialogUtil.hideError(availableLabel);

                    if (newW != null) {
                        toWarehouseCombo.getItems().setAll(
                                warehouses.stream()
                                        .filter(w -> w != newW)
                                        .collect(Collectors.toList())
                        );
                        productCombo.getItems().setAll(newW.getProducts());
                        setupProductCell(productCombo);
                    } else {
                        toWarehouseCombo.getItems().clear();
                    }
                });

        productCombo.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldP, newP) -> {
                    if (newP != null) {
                        availableLabel.setText("Available: " + newP.getQuantity() + " units");
                        availableLabel.setManaged(true);
                        availableLabel.setVisible(true);
                    } else {
                        DialogUtil.hideError(availableLabel);
                    }
                });
    }

    @FXML private void onClose() { result = null; stage.close(); }

    @FXML
    private void onSubmit() {
        DialogUtil.hideError(errorLabel);

        Warehouse from    = fromWarehouseCombo.getSelectionModel().getSelectedItem();
        Warehouse to      = toWarehouseCombo.getSelectionModel().getSelectedItem();
        Product   product = productCombo.getSelectionModel().getSelectedItem();
        String    qtyStr  = ValidationUtil.safe(quantityField.getText());

        if (from == null || to == null || product == null || qtyStr.isEmpty()) {
            DialogUtil.showError(errorLabel, "All fields are required.");
            return;
        }
        if (from == to) {
            DialogUtil.showError(errorLabel, "Cannot transfer to the same warehouse.");
            return;
        }

        int qty = ValidationUtil.parsePositive(qtyStr);
        if (qty < 0) {
            DialogUtil.showError(errorLabel, "Quantity must be a positive number.");
            return;
        }
        if (qty > product.getQuantity()) {
            DialogUtil.showError(errorLabel,
                    "Insufficient stock. Available: " + product.getQuantity() + " units.");
            return;
        }
        if (to.getAvailableSpace() < qty) {
            DialogUtil.showError(errorLabel,
                    "Transfer would exceed destination warehouse capacity. "
                    + "Available space: " + to.getAvailableSpace() + " units.");
            return;
        }

        result = new Result(from, to, product, qty);
        stage.close();
    }

    private void setupWarehouseCell(ComboBox<Warehouse> combo) {
        combo.setCellFactory(cb -> new ListCell<>() {
            @Override protected void updateItem(Warehouse item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " - " + item.getLocation());
            }
        });
        combo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Warehouse item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " - " + item.getLocation());
            }
        });
    }

    private void setupProductCell(ComboBox<Product> combo) {
        combo.setCellFactory(cb -> new ListCell<>() {
            @Override protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null :
                        item.getName() + " (" + item.getSku() + ") - Available: " + item.getQuantity());
            }
        });
        combo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null :
                        item.getName() + " (" + item.getSku() + ") - Available: " + item.getQuantity());
            }
        });
    }
}