package com.raez.raez_marketplace.controller;

import com.raez.raez_marketplace.dao.CustomerDAO;
import com.raez.raez_marketplace.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.regex.Pattern;

public class CustomerLoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         emailErrorLabel;
    @FXML private Label         passwordErrorLabel;
    @FXML private Label         generalErrorLabel;

    private final Pattern emailPattern =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final CustomerDAO customerDAO = new CustomerDAO();

    // ── Autofill demo credentials ─────────────────────────────
    @FXML
    private void handleAutofill() {
        emailField.setText("customer@email.com");
        passwordField.setText("demo123");
        emailErrorLabel.setText("");
        passwordErrorLabel.setText("");
        generalErrorLabel.setText("");
    }

    // ── Login ─────────────────────────────────────────────────
    @FXML
    private void handleLogin() throws Exception {
        String email    = emailField.getText().trim();
        String password = passwordField.getText();

        emailErrorLabel.setText("");
        passwordErrorLabel.setText("");
        generalErrorLabel.setText("");

        boolean isValid = true;

        if (!emailPattern.matcher(email).matches()) {
            emailErrorLabel.setText("Please enter a valid email address.");
            isValid = false;
        }

        if (password == null || password.trim().isEmpty()) {
            passwordErrorLabel.setText("Password is required.");
            isValid = false;
        }

        if (!isValid) return;

        try {
            User user = customerDAO.login(email, password);

            if (user == null) {
                generalErrorLabel.setText("Account not found or incorrect password.");
                return;
            }

            if (!user.isActive()) {
                generalErrorLabel.setText("Your account has been deactivated. Please contact support.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(
                    com.raez.raez_marketplace.Main.class.getResource("/view/customer_dashboard.fxml")
            );
            Stage stage = (Stage) emailField.getScene().getWindow();
            Scene scene = new Scene(loader.load(), stage.getWidth(), stage.getHeight());

            CustomerDashboardController controller = loader.getController();
            controller.setCurrentUser(user);

            stage.setScene(scene);

        } catch (Exception e) {
            generalErrorLabel.setText("Login error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() throws Exception {
        Stage stage = (Stage) emailField.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(
                com.raez.raez_marketplace.Main.class.getResource("/view/welcome.fxml")
        );
        stage.setScene(new Scene(loader.load(), stage.getWidth(), stage.getHeight()));
    }

    @FXML
    private void handleCreateAccount(ActionEvent event) throws Exception {
        Stage stage = (Stage) ((Node) event.getSource())
                .getScene()
                .getWindow();
        FXMLLoader loader = new FXMLLoader(
                com.raez.raez_marketplace.Main.class.getResource("/view/customer_signup.fxml")
        );
        stage.setScene(new Scene(loader.load(), stage.getWidth(), stage.getHeight()));
    }
}