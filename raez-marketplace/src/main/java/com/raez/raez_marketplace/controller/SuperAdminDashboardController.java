package com.raez.raez_marketplace.controller;

import com.raez.raez_marketplace.dao.AdminDAO;
import com.raez.raez_marketplace.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class SuperAdminDashboardController {

    @FXML private Label totalCustomersLabel;
    @FXML private Label totalRevenueLabel;
    @FXML private Label activeAccountsLabel;
    @FXML private Label deactivatedAccountsLabel;

    @FXML private TextField        searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Label            noResultsLabel;

    @FXML private TableView<User>           customersTable;
    @FXML private TableColumn<User, String> colName;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colStatus;
    @FXML private TableColumn<User, String> colSpent;
    @FXML private TableColumn<User, String> colAction;

    private final AdminDAO adminDAO = new AdminDAO();
    private User currentUser;
    private List<User> allCustomers = new ArrayList<>();
    private ObservableList<User> tableData;

    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadData();
    }

    private void loadData() {
        try {
            allCustomers = adminDAO.getAllCustomers();
            tableData.setAll(allCustomers);
            updateAnalytics();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize() {
        statusFilter.setItems(FXCollections.observableArrayList("All", "ACTIVE", "INACTIVE"));
        statusFilter.setValue("All");

        colName.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getName() + "\nCUST-" +
                        String.format("%03d", d.getValue().getId())));
        colEmail.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getEmail()));
        colStatus.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStatus()));
        colSpent.setCellValueFactory(d ->
                new SimpleStringProperty("N/A"));

        // Edit Details button
        colAction.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Edit Details");
            {
                btn.setStyle("-fx-background-color: #7C3AED; -fx-text-fill: white; -fx-padding: 4 10;");
                btn.setOnAction(e -> {
                    User row = getTableView().getItems().get(getIndex());
                    handleEditCustomer(row);
                });
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        tableData = FXCollections.observableArrayList();
        customersTable.setItems(tableData);
    }

    @FXML
    private void handleSearch() {
        try {
            String search = searchField.getText().trim();
            String status = statusFilter.getValue();
            List<User> filtered = adminDAO.searchCustomers(search, status);
            tableData.setAll(filtered);

            boolean noResults = filtered.isEmpty();
            noResultsLabel.setVisible(noResults);
            noResultsLabel.setManaged(noResults);
            customersTable.setVisible(!noResults);
            customersTable.setManaged(!noResults);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleEditCustomer(User customer) {
        try {
            SuperAdminCustomerEditController.currentCustomer =
                    new CustomerRow(
                            "CUST-" + String.format("%03d", customer.getId()),
                            customer.getName(),
                            customer.getEmail(),
                            customer.getStatus(),
                            0
                    );

            FXMLLoader loader = new FXMLLoader(
                    com.raez.raez_marketplace.Main.class.getResource(
                            "/view/superadmin_customer_edit.fxml"));
            Stage stage = (Stage) searchField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), stage.getWidth(), stage.getHeight()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleOpenPanel() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    com.raez.raez_marketplace.Main.class.getResource("/view/superadmin_panel.fxml"));
            Stage stage = (Stage) searchField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), stage.getWidth(), stage.getHeight()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateAnalytics() {
        try {
            int total       = allCustomers.size();
            double revenue  = adminDAO.getTotalRevenue();
            int active      = adminDAO.countByStatus("ACTIVE");
            int deactivated = adminDAO.countByStatus("INACTIVE");

            totalCustomersLabel.setText(String.valueOf(total));
            totalRevenueLabel.setText("$" + String.format("%,.0f", revenue));
            activeAccountsLabel.setText(String.valueOf(active));
            deactivatedAccountsLabel.setText(String.valueOf(deactivated));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── Inner class ───────────────────────────────────────────
    public static class CustomerRow {
        private final String id, name, email;
        private String status;
        private final double totalSpent;

        public CustomerRow(String id, String name, String email,
                           String status, double totalSpent) {
            this.id = id; this.name = name; this.email = email;
            this.status = status; this.totalSpent = totalSpent;
        }

        public String getId()             { return id;         }
        public String getName()           { return name;       }
        public String getEmail()          { return email;      }
        public String getStatus()         { return status;     }
        public void   setStatus(String s) { this.status = s;   }
        public double getTotalSpent()     { return totalSpent; }
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    com.raez.raez_marketplace.Main.class.getResource("/view/welcome.fxml"));
            Stage stage = (Stage) searchField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), stage.getWidth(), stage.getHeight()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}