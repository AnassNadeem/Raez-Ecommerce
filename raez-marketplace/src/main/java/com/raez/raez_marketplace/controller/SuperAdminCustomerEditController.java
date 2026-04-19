package com.raez.raez_marketplace.controller;

import com.raez.raez_marketplace.dao.CustomerDAO;
import com.raez.raez_marketplace.dao.OrderDAO;
import com.raez.raez_marketplace.dao.PreferenceDAO;
import com.raez.raez_marketplace.model.CustomerProfile;
import com.raez.raez_marketplace.model.Order;
import com.raez.raez_marketplace.model.Preference;
import com.raez.raez_marketplace.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class SuperAdminCustomerEditController {

    // ── Header ────────────────────────────────────────────────
    @FXML private Label  customerNameLabel;
    @FXML private Label  customerIdLabel;
    @FXML private Label  customerSpentLabel;
    @FXML private Label  customerStatusLabel;
    @FXML private Button toggleStatusBtn;

    // ── Tab buttons ───────────────────────────────────────────
    @FXML private Button tabProfile;
    @FXML private Button tabPreferences;
    @FXML private Button tabOrders;

    // ── Tab panes ─────────────────────────────────────────────
    @FXML private VBox profilePane;
    @FXML private VBox preferencesPane;
    @FXML private VBox ordersPane;

    // ── Profile fields ────────────────────────────────────────
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextArea  addressField;
    @FXML private Label     idCardLabel;
    @FXML private Label     emailErrorLabel;
    @FXML private Label     phoneErrorLabel;
    @FXML private Label     profileMessageLabel;

    // ── Preferences ───────────────────────────────────────────
    @FXML private FlowPane         categoriesPane;
    @FXML private ComboBox<String> notificationsCombo;
    @FXML private TextArea         deliveryInstructionsField;
    @FXML private Label            preferencesMessageLabel;

    // ── Orders ────────────────────────────────────────────────
    @FXML private TableView<Order>           ordersTable;
    @FXML private TableColumn<Order, String> colOrderId;
    @FXML private TableColumn<Order, String> colRobotType;
    @FXML private TableColumn<Order, String> colDate;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, String> colAmount;

    private static final String[] ROBOT_CATEGORIES = {
        "Industrial", "Medical", "Domestic", "Agricultural",
        "Military", "Educational", "Entertainment", "Research"
    };

    private final List<String>  selectedCategories = new ArrayList<>();
    private final CustomerDAO   customerDAO        = new CustomerDAO();
    private final PreferenceDAO preferenceDAO      = new PreferenceDAO();
    private final OrderDAO      orderDAO           = new OrderDAO();

    // ── New ID card path if changed ───────────────────────────
    private String newIdCardPath = "";

    // ── Customer passed from dashboard ────────────────────────
    public static SuperAdminDashboardController.CustomerRow currentCustomer = null;

    // ── Real user loaded from DB ──────────────────────────────
    private User loadedUser = null;

    // ── Initialize ────────────────────────────────────────────
    @FXML
    public void initialize() {

        // Setup notifications dropdown
        notificationsCombo.setItems(FXCollections.observableArrayList(
                "All", "Promotions Only", "None"));
        notificationsCombo.setValue("All");

        // Setup category buttons
        for (String category : ROBOT_CATEGORIES) {
            Button btn = new Button(category);
            btn.setStyle(unselectedStyle());
            btn.setOnAction(e -> toggleCategory(btn, category));
            categoriesPane.getChildren().add(btn);
        }

        // Setup orders table columns
        colOrderId.setCellValueFactory(d ->
                new SimpleStringProperty("ORD-" +
                        String.format("%03d", d.getValue().getId())));
        colRobotType.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getProductName() != null
                        ? d.getValue().getProductName() : "N/A"));
        colDate.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getOrderDate()));
        colStatus.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStatus()));
        colAmount.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getFormattedAmount()));

        if (currentCustomer == null) return;

        try {
            // Extract numeric ID from "CUST-001"
            String idStr = currentCustomer.getId().replace("CUST-", "").trim();
            int userId = Integer.parseInt(idStr);

            // Load fresh from DB
            loadedUser = customerDAO.getById(userId);

            if (loadedUser != null) {
                customerNameLabel.setText(loadedUser.getName());
                customerIdLabel.setText("Customer ID: " + currentCustomer.getId());
                customerSpentLabel.setText("Total Spent: $" +
                        String.format("%,.0f", currentCustomer.getTotalSpent()));

                updateStatusDisplay();

                // Profile fields
                String[] nameParts = loadedUser.getName().split(" ", 2);
                firstNameField.setText(nameParts.length > 0 ? nameParts[0] : "");
                lastNameField.setText(nameParts.length > 1 ? nameParts[1] : "");
                emailField.setText(loadedUser.getEmail());

                // Load profile
                CustomerProfile profile = customerDAO.getProfile(userId);
                if (profile != null) {
                    phoneField.setText(profile.getPhone() != null ? profile.getPhone() : "");
                    addressField.setText(profile.getAddress() != null ? profile.getAddress() : "");
                    idCardLabel.setText(profile.getIdCardFileName() != null &&
                                        !profile.getIdCardFileName().isEmpty()
                            ? profile.getIdCardFileName()
                            : "No ID card uploaded");
                }

                // Load preferences
                Preference prefs = preferenceDAO.getByUserId(userId);
                if (prefs != null) {
                    deliveryInstructionsField.setText(
                            prefs.getDeliveryNotes() != null ? prefs.getDeliveryNotes() : "");
                    if (prefs.getPreferredCategories() != null &&
                        !prefs.getPreferredCategories().isEmpty()) {
                        for (String cat : prefs.getPreferredCategories().split(",")) {
                            selectedCategories.add(cat.trim());
                        }
                    }
                }

                // Load orders
                List<Order> orders = orderDAO.getOrdersByUserId(userId);
                ordersTable.setItems(FXCollections.observableArrayList(orders));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        showTab("profile");
    }

    // ── Update status badge and toggle button ─────────────────
    private void updateStatusDisplay() {
        if (loadedUser == null) return;
        if (loadedUser.isActive()) {
            customerStatusLabel.setText("● ACTIVE");
            customerStatusLabel.setStyle(
                    "-fx-text-fill: #16A34A; -fx-font-weight: bold; " +
                    "-fx-font-size: 13px; -fx-padding: 4 12; " +
                    "-fx-background-color: #DCFCE7; -fx-background-radius: 20;");
            toggleStatusBtn.setText("Deactivate Account");
            toggleStatusBtn.setStyle(
                    "-fx-background-color: #DC2626; -fx-text-fill: white; " +
                    "-fx-padding: 10 20; -fx-cursor: hand; -fx-background-radius: 6;");
        } else {
            customerStatusLabel.setText("● INACTIVE");
            customerStatusLabel.setStyle(
                    "-fx-text-fill: #DC2626; -fx-font-weight: bold; " +
                    "-fx-font-size: 13px; -fx-padding: 4 12; " +
                    "-fx-background-color: #FEE2E2; -fx-background-radius: 20;");
            toggleStatusBtn.setText("Activate Account");
            toggleStatusBtn.setStyle(
                    "-fx-background-color: #16A34A; -fx-text-fill: white; " +
                    "-fx-padding: 10 20; -fx-cursor: hand; -fx-background-radius: 6;");
        }
    }

    // ── Toggle activate / deactivate ──────────────────────────
    @FXML
    private void handleToggleStatus() {
        if (loadedUser == null) return;

        if (loadedUser.isActive()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Deactivate Account");
            alert.setHeaderText("Confirm Deactivation");
            alert.setContentText("Are you sure you want to deactivate this account?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        customerDAO.deactivateAccount(loadedUser.getId());
                        loadedUser = customerDAO.getById(loadedUser.getId());
                        updateStatusDisplay();
                        profileMessageLabel.setStyle("-fx-text-fill: #DC2626;");
                        profileMessageLabel.setText("Account deactivated successfully.");
                    } catch (Exception e) {
                        profileMessageLabel.setStyle("-fx-text-fill: red;");
                        profileMessageLabel.setText("Failed: " + e.getMessage());
                    }
                }
            });
        } else {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Activate Account");
            alert.setHeaderText("Confirm Activation");
            alert.setContentText("Do you want to reactivate this account?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        customerDAO.activateAccount(loadedUser.getId());
                        loadedUser = customerDAO.getById(loadedUser.getId());
                        updateStatusDisplay();
                        profileMessageLabel.setStyle("-fx-text-fill: green;");
                        profileMessageLabel.setText("Account activated successfully.");
                    } catch (Exception e) {
                        profileMessageLabel.setStyle("-fx-text-fill: red;");
                        profileMessageLabel.setText("Failed: " + e.getMessage());
                    }
                }
            });
        }
    }

    // ── Change Image ──────────────────────────────────────────
    @FXML
    private void handleChangeImage() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Select New ID Card Image");
        fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter(
                        "Image Files", "*.png", "*.jpg", "*.jpeg"));
        Stage stage = (Stage) customerNameLabel.getScene().getWindow();
        java.io.File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            newIdCardPath = file.getAbsolutePath();
            idCardLabel.setText("✅ " + file.getName());
        }
    }

    // ── Save Profile ──────────────────────────────────────────
    @FXML
    private void handleSaveProfile() {
        profileMessageLabel.setText("");
        emailErrorLabel.setText("");
        phoneErrorLabel.setText("");

        String firstName = firstNameField.getText().trim();
        String lastName  = lastNameField.getText().trim();
        String email     = emailField.getText().trim();
        String phone     = phoneField.getText().trim();
        String address   = addressField.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() ||
            email.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            profileMessageLabel.setStyle("-fx-text-fill: red;");
            profileMessageLabel.setText("All fields are required.");
            return;
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            emailErrorLabel.setText("Please enter a valid email address.");
            return;
        }

        if (email.toLowerCase().contains("@raez.com") ||
            email.toLowerCase().contains("@superadmin.raez.com")) {
            emailErrorLabel.setText(
                    "Customer email must not be @raez.com or @superadmin.raez.com");
            return;
        }

        if (!phone.matches("^[\\d+\\s-]*$")) {
            phoneErrorLabel.setText("Please enter numbers only.");
            return;
        }

        try {
            String fullName = firstName + " " + lastName;

            // ✅ Save name, phone, address to DB
            customerDAO.updateProfile(loadedUser.getId(), fullName, phone, address);

            // ✅ Save email if changed
            if (!email.equals(loadedUser.getEmail())) {
                customerDAO.updateEmail(loadedUser.getId(), email);
            }

            // ✅ Save new ID card if changed
            if (!newIdCardPath.isEmpty()) {
                customerDAO.updateIdCard(loadedUser.getId(), newIdCardPath);
            }

            // Reload fresh from DB
            loadedUser = customerDAO.getById(loadedUser.getId());
            customerNameLabel.setText(loadedUser.getName());

            profileMessageLabel.setStyle("-fx-text-fill: green;");
            profileMessageLabel.setText("Profile updated successfully!");

        } catch (Exception e) {
            profileMessageLabel.setStyle("-fx-text-fill: red;");
            profileMessageLabel.setText("Failed: " + e.getMessage());
        }
    }

    // ── Save Preferences ──────────────────────────────────────
    @FXML
    private void handleSavePreferences() {
        try {
            String categories    = String.join(",", selectedCategories);
            String deliveryNotes = deliveryInstructionsField.getText().trim();
            preferenceDAO.savePreferences(loadedUser.getId(), categories, deliveryNotes);
            preferencesMessageLabel.setStyle("-fx-text-fill: green;");
            preferencesMessageLabel.setText("Preferences saved successfully!");
        } catch (Exception e) {
            preferencesMessageLabel.setStyle("-fx-text-fill: red;");
            preferencesMessageLabel.setText("Failed: " + e.getMessage());
        }
    }

    // ── Tab switching ─────────────────────────────────────────
    @FXML private void handleTabProfile()     { showTab("profile");     }
    @FXML private void handleTabPreferences() { showTab("preferences"); }
    @FXML private void handleTabOrders()      { showTab("orders");      }

    private void showTab(String tab) {
        profilePane.setVisible(false);     profilePane.setManaged(false);
        preferencesPane.setVisible(false); preferencesPane.setManaged(false);
        ordersPane.setVisible(false);      ordersPane.setManaged(false);

        String active   = "-fx-background-color: #7C3AED; -fx-text-fill: white; -fx-padding: 8 20;";
        String inactive = "-fx-background-color: transparent; -fx-border-color: #E5E7EB; -fx-padding: 8 20;";

        tabProfile.setStyle(inactive);
        tabPreferences.setStyle(inactive);
        tabOrders.setStyle(inactive);

        switch (tab) {
            case "profile":
                profilePane.setVisible(true);    profilePane.setManaged(true);
                tabProfile.setStyle(active);     break;
            case "preferences":
                preferencesPane.setVisible(true); preferencesPane.setManaged(true);
                tabPreferences.setStyle(active);  break;
            case "orders":
                ordersPane.setVisible(true);     ordersPane.setManaged(true);
                tabOrders.setStyle(active);      break;
        }
    }

    private void toggleCategory(Button btn, String category) {
        if (selectedCategories.contains(category)) {
            selectedCategories.remove(category);
            btn.setStyle(unselectedStyle());
        } else {
            selectedCategories.add(category);
            btn.setStyle(selectedStyle());
        }
    }

    @FXML private void handleBack()   { navigateTo("/view/superadmin_dashboard.fxml"); }
    @FXML private void handleLogout() { navigateTo("/view/welcome.fxml"); }

    private void navigateTo(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    com.raez.raez_marketplace.Main.class.getResource(path));
            Stage stage = (Stage) customerNameLabel.getScene().getWindow();
            stage.setScene(new Scene(loader.load(),
                    stage.getWidth(), stage.getHeight()));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private String selectedStyle() {
        return "-fx-background-color: #7C3AED; -fx-text-fill: white; " +
               "-fx-padding: 6 14; -fx-background-radius: 20;";
    }

    private String unselectedStyle() {
        return "-fx-background-color: #F3F4F6; -fx-text-fill: #374151; " +
               "-fx-padding: 6 14; -fx-background-radius: 20;";
    }
}
