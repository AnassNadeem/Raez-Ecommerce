package com.raez.raez_marketplace.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class SuperAdminPanelController {

    @FXML private TextField searchEmailField;
    @FXML private Label     searchErrorLabel;

    @FXML private VBox customerInfoPane;
    @FXML private VBox updateEmailPane;
    @FXML private VBox updateIdCardPane;
    @FXML private VBox helpPane;

    @FXML private Label customerIdLabel;
    @FXML private Label customerNameLabel;
    @FXML private Label customerCurrentEmailLabel;
    @FXML private Label customerIdCardLabel;

    @FXML private TextField newEmailField;
    @FXML private Label     emailUpdateErrorLabel;
    @FXML private TextField newIdCardField;

    // Demo customer data — replace with DB later
    private static class CustomerRecord {
        String id, name, email, idCard;
        CustomerRecord(String id, String name, String email, String idCard) {
            this.id = id; this.name = name;
            this.email = email; this.idCard = idCard;
        }
    }

    private final List<CustomerRecord> customers = new ArrayList<>();
    private CustomerRecord selectedCustomer = null;

    @FXML
    public void initialize() {
        customers.add(new CustomerRecord("CUST-001", "John Doe",    "john@email.com",   "john_id.jpg"));
        customers.add(new CustomerRecord("CUST-002", "Jane Smith",  "jane@email.com",   "jane_id.jpg"));
        customers.add(new CustomerRecord("CUST-003", "Bob Johnson", "bob@email.com",    "bob_id.jpg"));
        customers.add(new CustomerRecord("CUST-004", "Alice Brown", "alice@email.com",  "alice_id.jpg"));
        customers.add(new CustomerRecord("CUST-005", "Charlie Lee", "charlie@email.com","charlie_id.jpg"));

        showCustomerPanes(false);
    }

    // ── Search ───────────────────────────────────────────────
    @FXML
    private void handleSearch() {
        searchErrorLabel.setText("");
        String searchEmail = searchEmailField.getText().trim().toLowerCase();

        if (searchEmail.isEmpty()) {
            searchErrorLabel.setText("Please enter an email to search.");
            return;
        }

        selectedCustomer = null;
        for (CustomerRecord c : customers) {
            if (c.email.equalsIgnoreCase(searchEmail)) {
                selectedCustomer = c;
                break;
            }
        }

        if (selectedCustomer == null) {
            searchErrorLabel.setText("Customer not found.");
            showCustomerPanes(false);
            return;
        }

        // Populate customer info
        customerIdLabel.setText(selectedCustomer.id);
        customerNameLabel.setText(selectedCustomer.name);
        customerCurrentEmailLabel.setText(selectedCustomer.email);
        customerIdCardLabel.setText(selectedCustomer.idCard);
        newEmailField.setText(selectedCustomer.email);
        newIdCardField.setText("");
        emailUpdateErrorLabel.setText("");

        showCustomerPanes(true);
    }

    // ── Update Email ─────────────────────────────────────────
    @FXML
    private void handleUpdateEmail() {
        if (selectedCustomer == null) return;

        emailUpdateErrorLabel.setText("");
        String newEmail = newEmailField.getText().trim();

        if (newEmail.isEmpty()) {
            emailUpdateErrorLabel.setText("Please enter a new email.");
            return;
        }

        if (!newEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            emailUpdateErrorLabel.setText("Please enter a valid email address.");
            return;
        }

        if (newEmail.equalsIgnoreCase(selectedCustomer.email)) {
            emailUpdateErrorLabel.setText("New email is the same as current email.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Email Update");
        confirm.setHeaderText("Update Email for " + selectedCustomer.name);
        confirm.setContentText(
                "⚠ WARNING: You are about to change the email for " +
                selectedCustomer.name + ".\n\n" +
                "Old email: " + selectedCustomer.email + "\n" +
                "New email: " + newEmail + "\n\n" +
                "This action requires Super Admin privileges. Continue?"
        );

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // TODO: update in database
                selectedCustomer.email = newEmail;
                customerCurrentEmailLabel.setText(newEmail);

                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Success");
                success.setContentText("Email updated successfully.");
                success.showAndWait();
            }
        });
    }

    // ── Update ID Card ────────────────────────────────────────
    @FXML
    private void handleUpdateIdCard() {
        if (selectedCustomer == null) return;

        String newIdCard = newIdCardField.getText().trim();

        if (newIdCard.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please enter a new ID card filename.");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm ID Card Update");
        confirm.setHeaderText("Replace ID Card for " + selectedCustomer.name);
        confirm.setContentText(
                "⚠ WARNING: You are about to replace the ID Card for " +
                selectedCustomer.name + ".\n\n" +
                "This action requires Super Admin privileges. Continue?"
        );

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // TODO: update in database
                selectedCustomer.idCard = newIdCard;
                customerIdCardLabel.setText(newIdCard);

                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Success");
                success.setContentText("ID Card updated successfully.");
                success.showAndWait();
            }
        });
    }

    // ── Back to Dashboard ─────────────────────────────────────
    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    com.raez.raez_marketplace.Main.class.getResource("/view/superadmin_dashboard.fxml"));
            Stage stage = (Stage) searchEmailField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), stage.getWidth(), stage.getHeight()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── Show/hide customer panes ──────────────────────────────
    private void showCustomerPanes(boolean show) {
        customerInfoPane.setVisible(show);  customerInfoPane.setManaged(show);
        updateEmailPane.setVisible(show);   updateEmailPane.setManaged(show);
        updateIdCardPane.setVisible(show);  updateIdCardPane.setManaged(show);
        helpPane.setVisible(!show);         helpPane.setManaged(!show);
    }
}
