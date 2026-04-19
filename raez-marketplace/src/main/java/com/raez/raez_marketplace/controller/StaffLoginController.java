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

public class StaffLoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    private final Pattern emailPattern =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final AdminDAO adminDAO = new AdminDAO();

    // ── Autofill demo credentials ─────────────────────────────
    @FXML
    private void handleAutofill() {
        emailField.setText("admin@raez.com");
        passwordField.setText("staff123");
        errorLabel.setText("");
    }

    // ── Login ─────────────────────────────────────────────────
    @FXML
    private void handleLogin() throws Exception {
        errorLabel.setText("");

        String email    = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both email and password.");
            return;
        }

        if (!emailPattern.matcher(email).matches()) {
            errorLabel.setText("Please enter a valid email address.");
            return;
        }

        if (!email.toLowerCase().endsWith("@raez.com")) {
            errorLabel.setText("Invalid staff email. Must end with @raez.com");
            return;
        }

        try {
            User user = adminDAO.staffLogin(email, password);

            if (user == null) {
                errorLabel.setText("Invalid credentials. Please try again.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(
                    com.raez.raez_marketplace.Main.class.getResource("/view/admin_dashboard.fxml")
            );
            Stage stage = (Stage) emailField.getScene().getWindow();            Scene scene = new Scene(loader.load(), stage.getWidth(), stage.getHeight());

            AdminDashboardController controller = loader.getController();
            controller.setCurrentUser(user);

            stage.setScene(scene);

        } catch (Exception e) {
            errorLabel.setText("Login error: " + e.getMessage());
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