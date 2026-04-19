package com.raez.raez_marketplace.controller;

import com.raez.raez_marketplace.dao.AdminDAO;
import com.raez.raez_marketplace.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.regex.Pattern;

public class SuperAdminLoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         emailErrorLabel;
    @FXML private Label         passwordErrorLabel;
    @FXML private Label         generalErrorLabel;

    private final Pattern emailPattern =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final AdminDAO adminDAO = new AdminDAO();

    // ── Autofill demo credentials ─────────────────────────────
    @FXML
    private void handleAutofill() {
        emailField.setText("admin@superadmin.raez.com");
        passwordField.setText("superadmin2025");
        emailErrorLabel.setText("");
        passwordErrorLabel.setText("");
        generalErrorLabel.setText("");
    }

    // ── Login ─────────────────────────────────────────────────
    @FXML
    private void handleLogin() throws Exception {
        emailErrorLabel.setText("");
        passwordErrorLabel.setText("");
        generalErrorLabel.setText("");

        String email    = emailField.getText().trim();
        String password = passwordField.getText();

        if (!emailPattern.matcher(email).matches()) {
            emailErrorLabel.setText("Please enter a valid email address.");
            return;
        }

        if (!email.toLowerCase().endsWith("@superadmin.raez.com")) {
            emailErrorLabel.setText("Access restricted to Super Admin accounts only.");
            return;
        }

        if (password.trim().isEmpty()) {
            passwordErrorLabel.setText("Password is required.");
            return;
        }

        try {
            User user = adminDAO.superAdminLogin(email, password);

            if (user == null) {
                generalErrorLabel.setText("Invalid credentials. Please try again.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(
                    com.raez.raez_marketplace.Main.class.getResource("/view/superadmin_dashboard.fxml")
            );
            Stage stage = (Stage) emailField.getScene().getWindow();            Scene scene = new Scene(loader.load(), stage.getWidth(), stage.getHeight());

            SuperAdminDashboardController controller = loader.getController();
            controller.setCurrentUser(user);

            stage.setScene(scene);

        } catch (Exception e) {
            generalErrorLabel.setText("Login error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() throws Exception {
        FXMLLoader loader = new FXMLLoader(
                com.raez.raez_marketplace.Main.class.getResource("/view/welcome.fxml")
        );
        Stage stage = (Stage) emailField.getScene().getWindow();        stage.setScene(new Scene(loader.load(), stage.getWidth(), stage.getHeight()));
    }
}