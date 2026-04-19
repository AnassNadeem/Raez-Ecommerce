package Ecommerce1.Ecommerce1;

import Ecommerce1.Ecommerce1.model.Product;
import Ecommerce1.Ecommerce1.model.Warehouse;
import Ecommerce1.Ecommerce1.util.DialogUtil;
import Ecommerce1.Ecommerce1.util.ValidationUtil;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * EditProductDialogController — handles the Edit Product dialog UI.
 *
 * OOP principles applied:
 *  - Single Responsibility: only handles dialog UI
 *  - Encapsulation: Result is an immutable data holder
 *  - Uses standalone Product/Warehouse models
 */
public class EditProductDialogController {

    @FXML private TextField nameField;
    @FXML private TextField skuField;
    @FXML private TextField quantityField;
    @FXML private TextField minThresholdField;
    @FXML private TextField reorderLevelField;
    @FXML private Label     errorLabel;

    private Stage     stage;
    private Warehouse warehouse;
    private Product   product;
    private Result    result;

    /**
     * Result — immutable data holder for dialog output.
     */
    public static class Result {
        public final String name;
        public final String sku;
        public final int    quantity;
        public final int    minThreshold;
        public final int    reorderLevel;

        public Result(String name, String sku, int quantity, int minThreshold, int reorderLevel) {
            this.name         = name;
            this.sku          = sku;
            this.quantity     = quantity;
            this.minThreshold = minThreshold;
            this.reorderLevel = reorderLevel;
        }
    }

    public void setStage(Stage stage) { this.stage = stage; }
    public Result getResult()         { return result; }

    public void setData(Warehouse warehouse, Product product) {
        this.warehouse = warehouse;
        this.product   = product;

        nameField.setText(product.getName());
        skuField.setText(product.getSku());
        quantityField.setText(String.valueOf(product.getQuantity()));
        minThresholdField.setText(String.valueOf(product.getMinThreshold()));
        reorderLevelField.setText(String.valueOf(product.getReorderLevel()));
    }

    @FXML private void onClose() { result = null; stage.close(); }

    @FXML
    private void onSubmit() {
        DialogUtil.hideError(errorLabel);

        String name      = ValidationUtil.safe(nameField.getText());
        String sku       = ValidationUtil.safe(skuField.getText());
        String qtyStr    = ValidationUtil.safe(quantityField.getText());
        String minStr    = ValidationUtil.safe(minThresholdField.getText());
        String reorderStr = ValidationUtil.safe(reorderLevelField.getText());

        if (name.isEmpty() || sku.isEmpty() || qtyStr.isEmpty()
                || minStr.isEmpty() || reorderStr.isEmpty()) {
            DialogUtil.showError(errorLabel, "All fields are required.");
            return;
        }

        int qty = ValidationUtil.parseNonNegative(qtyStr);
        if (qty < 0) { DialogUtil.showError(errorLabel, "Quantity must be a non-negative number."); return; }

        int min = ValidationUtil.parseNonNegative(minStr);
        if (min < 0) { DialogUtil.showError(errorLabel, "Minimum threshold must be a non-negative number."); return; }

        int reorder = ValidationUtil.parseNonNegative(reorderStr);
        if (reorder < 0) { DialogUtil.showError(errorLabel, "Reorder level must be a non-negative number."); return; }

        result = new Result(name, sku, qty, min, reorder);
        stage.close();
    }
}