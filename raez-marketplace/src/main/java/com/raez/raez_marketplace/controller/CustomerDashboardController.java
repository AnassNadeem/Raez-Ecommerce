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

public class CustomerDashboardController {

    @FXML private Label  customerNameLabel;
    @FXML private Label  customerIdLabel;
    @FXML private Label  customerStatusLabel;
    @FXML private Button toggleAccountBtn;

    @FXML private Button tabProfile;
    @FXML private Button tabPreferences;
    @FXML private Button tabOrders;

    @FXML private VBox profilePane;
    @FXML private VBox preferencesPane;
    @FXML private VBox ordersPane;

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextArea  addressField;
    @FXML private Label     phoneErrorLabel;
    @FXML private Label     profileMessageLabel;

    @FXML private FlowPane         categoriesPane;
    @FXML private ComboBox<String> notificationsCombo;
    @FXML private TextArea         deliveryInstructionsField;
    @FXML private Label            preferencesMessageLabel;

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
    private User currentUser;

    // ── Called from login controller ──────────────────────────
    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadUserData();
    }

    // ── Load all data from DB ─────────────────────────────────
    private void loadUserData() {
        if (currentUser == null) return;
        try {
            customerNameLabel.setText(currentUser.getName());
            customerIdLabel.setText("Customer ID: CUST-" +
                    String.format("%03d", currentUser.getId()));

            // Update status badge and toggle button
            updateStatusDisplay();

            String[] nameParts = currentUser.getName().split(" ", 2);
            firstNameField.setText(nameParts.length > 0 ? nameParts[0] : "");
            lastNameField.setText(nameParts.length > 1 ? nameParts[1] : "");
            emailField.setText(currentUser.getEmail());

            CustomerProfile profile = customerDAO.getProfile(currentUser.getId());
            if (profile != null) {
                phoneField.setText(profile.getPhone() != null ? profile.getPhone() : "");
                addressField.setText(profile.getAddress() != null ? profile.getAddress() : "");
            }

            Preference prefs = preferenceDAO.getByUserId(currentUser.getId());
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

            List<Order> orders = orderDAO.getOrdersByUserId(currentUser.getId());
            ordersTable.setItems(FXCollections.observableArrayList(orders));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── Update status badge and toggle button ─────────────────
    private void updateStatusDisplay() {
        if (currentUser.isActive()) {
            // ACTIVE — green badge
            customerStatusLabel.setText("● ACTIVE");
            customerStatusLabel.setStyle(
                    "-fx-text-fill: #16A34A; -fx-font-weight: bold; " +
                    "-fx-font-size: 13px; -fx-padding: 6 16; " +
                    "-fx-background-color: #DCFCE7; -fx-background-radius: 20;");
            // Show red Deactivate button
            toggleAccountBtn.setText("Deactivate Account");
            toggleAccountBtn.setStyle(
                    "-fx-background-color: #DC2626; -fx-text-fill: white; " +
                    "-fx-padding: 10 20; -fx-cursor: hand; -fx-background-radius: 6;");
        } else {
            // INACTIVE — red badge
            customerStatusLabel.setText("● INACTIVE");
            customerStatusLabel.setStyle(
                    "-fx-text-fill: #DC2626; -fx-font-weight: bold; " +
                    "-fx-font-size: 13px; -fx-padding: 6 16; " +
                    "-fx-background-color: #FEE2E2; -fx-background-radius: 20;");
            // Show green Activate button
            toggleAccountBtn.setText("Activate Account");
            toggleAccountBtn.setStyle(
                    "-fx-background-color: #16A34A; -fx-text-fill: white; " +
                    "-fx-padding: 10 20; -fx-cursor: hand; -fx-background-radius: 6;");
        }
    }

    // ── Toggle activate / deactivate ──────────────────────────
    @FXML
    private void handleToggleAccount() {
        if (currentUser.isActive()) {
            // Currently ACTIVE → confirm deactivation
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Deactivate Account");
            alert.setHeaderText("Confirm Account Deactivation");
            alert.setContentText(
                    "Are you sure you want to deactivate your account?\n" +
                    "You will not be able to place new orders.");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        customerDAO.deactivateAccount(currentUser.getId());
                        // ✅ Reload fresh from DB so status is accurate
                        currentUser = customerDAO.getById(currentUser.getId());
                        updateStatusDisplay();
                        profileMessageLabel.setStyle("-fx-text-fill: #DC2626;");
                        profileMessageLabel.setText("Your account has been deactivated.");
                    } catch (Exception e) {
                        profileMessageLabel.setStyle("-fx-text-fill: red;");
                        profileMessageLabel.setText("Failed: " + e.getMessage());
                    }
                }
            });
        } else {
            // Currently INACTIVE → confirm activation
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Activate Account");
            alert.setHeaderText("Confirm Account Activation");
            alert.setContentText("Do you want to reactivate your account?");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        customerDAO.activateAccount(currentUser.getId());
                        // ✅ Reload fresh from DB so status is accurate
                        currentUser = customerDAO.getById(currentUser.getId());
                        updateStatusDisplay();
                        profileMessageLabel.setStyle("-fx-text-fill: green;");
                        profileMessageLabel.setText("Your account has been activated.");
                    } catch (Exception e) {
                        profileMessageLabel.setStyle("-fx-text-fill: red;");
                        profileMessageLabel.setText("Failed: " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    public void initialize() {
        notificationsCombo.setItems(FXCollections.observableArrayList(
                "All", "Promotions Only", "None"));
        notificationsCombo.setValue("All");

        for (String category : ROBOT_CATEGORIES) {
            Button btn = new Button(category);
            btn.setStyle(unselectedStyle());
            btn.setOnAction(e -> toggleCategory(btn, category));
            categoriesPane.getChildren().add(btn);
        }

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

        showTab("profile");
    }

    @FXML private void handleTabProfile()     { showTab("profile");     }
    @FXML private void handleTabPreferences() { showTab("preferences"); }
    @FXML private void handleTabOrders()      { showTab("orders");      }

    private void showTab(String tab) {
        profilePane.setVisible(false);     profilePane.setManaged(false);
        preferencesPane.setVisible(false); preferencesPane.setManaged(false);
        ordersPane.setVisible(false);      ordersPane.setManaged(false);

        String active   = "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-padding: 8 20;";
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

    @FXML
    private void handleSaveProfile() {
        profileMessageLabel.setText("");
        phoneErrorLabel.setText("");

        String firstName = firstNameField.getText().trim();
        String lastName  = lastNameField.getText().trim();
        String phone     = phoneField.getText().trim();
        String address   = addressField.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() ||
            phone.isEmpty() || address.isEmpty()) {
            profileMessageLabel.setStyle("-fx-text-fill: red;");
            profileMessageLabel.setText("All fields are required.");
            return;
        }

        if (!phone.matches("^[\\d+\\s-]*$")) {
            phoneErrorLabel.setText("Please enter numbers only.");
            return;
        }

        try {
            String fullName = firstName + " " + lastName;
            customerDAO.updateProfile(currentUser.getId(), fullName, phone, address);
            currentUser.setName(fullName);
            customerNameLabel.setText(fullName);
            profileMessageLabel.setStyle("-fx-text-fill: green;");
            profileMessageLabel.setText("Profile updated successfully!");
        } catch (Exception e) {
            profileMessageLabel.setStyle("-fx-text-fill: red;");
            profileMessageLabel.setText("Failed to update: " + e.getMessage());
        }
    }

    @FXML
    private void handleSavePreferences() {
        try {
            String categories    = String.join(",", selectedCategories);
            String deliveryNotes = deliveryInstructionsField.getText().trim();
            preferenceDAO.savePreferences(currentUser.getId(), categories, deliveryNotes);
            preferencesMessageLabel.setStyle("-fx-text-fill: green;");
            preferencesMessageLabel.setText("Preferences saved successfully!");
        } catch (Exception e) {
            preferencesMessageLabel.setStyle("-fx-text-fill: red;");
            preferencesMessageLabel.setText("Failed: " + e.getMessage());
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

    @FXML
    private void handleLogout() { navigateTo("/view/welcome.fxml"); }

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
        return "-fx-background-color: #2563EB; -fx-text-fill: white; " +
               "-fx-padding: 6 14; -fx-background-radius: 20;";
    }

    private String unselectedStyle() {
        return "-fx-background-color: #F3F4F6; -fx-text-fill: #374151; " +
               "-fx-padding: 6 14; -fx-background-radius: 20;";
    }
}