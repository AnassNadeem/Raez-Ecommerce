package com.raez.raez_marketplace.controller;

import com.raez.raez_marketplace.dao.CustomerDAO;
import com.raez.raez_marketplace.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.regex.Pattern;

public class CustomerSignupController {

    @FXML private TextField     firstNameField;
    @FXML private TextField     lastNameField;
    @FXML private TextField     emailField;
    @FXML private TextField     phoneField;
    @FXML private TextArea      addressField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label         idCardLabel;

    @FXML private Label firstNameErrorLabel;
    @FXML private Label lastNameErrorLabel;
    @FXML private Label emailErrorLabel;
    @FXML private Label phoneErrorLabel;
    @FXML private Label passwordErrorLabel;
    @FXML private Label confirmPasswordErrorLabel;
    @FXML private Label idCardErrorLabel;
    @FXML private Label generalErrorLabel;

    private final Pattern emailPattern =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final CustomerDAO customerDAO = new CustomerDAO();

    // Stores the selected image file path
    private String selectedIdCardPath = "";

    // ── Upload ID Card ────────────────────────────────────────
    @FXML
    private void handleUploadIdCard() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select ID Card Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files",
                        "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );

        Stage stage = (Stage) emailField.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            selectedIdCardPath = selectedFile.getAbsolutePath();
            idCardLabel.setText("✅ " + selectedFile.getName());
            idCardLabel.setStyle("-fx-text-fill: green; -fx-font-size: 12px;");
            idCardErrorLabel.setText("");
        }
    }

    // ── Sign Up ───────────────────────────────────────────────
    @FXML
    private void handleSignup() {
        clearErrors();

        String firstName       = firstNameField.getText().trim();
        String lastName        = lastNameField.getText().trim();
        String email           = emailField.getText().trim();
        String phone           = phoneField.getText().trim();
        String address         = addressField.getText().trim();
        String password        = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        boolean valid = true;

        if (firstName.isEmpty()) {
            firstNameErrorLabel.setText("This field is required.");
            valid = false;
        }

        if (lastName.isEmpty()) {
            lastNameErrorLabel.setText("This field is required.");
            valid = false;
        }

        if (!emailPattern.matcher(email).matches()) {
            emailErrorLabel.setText("Please enter a valid email address.");
            valid = false;
        } else {
            // Check duplicate email live
            try {
                if (customerDAO.emailExists(email)) {
                    emailErrorLabel.setText(
                            "This email address already exists. Please use a different email.");
                    valid = false;
                }
            } catch (Exception e) {
                emailErrorLabel.setText("Error checking email.");
                valid = false;
            }
        }

        if (phone.isEmpty() || !phone.matches("^[\\d+\\s-]*$")) {
            phoneErrorLabel.setText("Please enter numbers only.");
            valid = false;
        }

        if (address.isEmpty()) {
            generalErrorLabel.setStyle("-fx-text-fill: red;");
            generalErrorLabel.setText("Delivery address is required.");
            valid = false;
        }

        if (!isValidPassword(password)) {
            passwordErrorLabel.setText(
                    "Password must be 8+ characters with letters and numbers.");
            valid = false;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordErrorLabel.setText("Passwords do not match.");
            valid = false;
        }

        if (selectedIdCardPath.isEmpty()) {
            idCardErrorLabel.setText("Please upload your ID card image.");
            valid = false;
        }

        if (!valid) return;

        try {
            String fullName = firstName + " " + lastName;
            User newUser = customerDAO.register(
                    fullName, email, password, phone, address, selectedIdCardPath);

            if (newUser != null) {
                // ✅ Show success popup then navigate to login
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Account Created");
                alert.setHeaderText("Account Created Successfully!");
                alert.setContentText(
                        "Welcome, " + fullName + "!\n\n" +
                        "Your account has been created successfully.\n" +
                        "You can now login with your email and password.");
                alert.showAndWait();

                // Navigate back to login page
                Stage stage = (Stage) emailField.getScene().getWindow();
                FXMLLoader loader = new FXMLLoader(
                        com.raez.raez_marketplace.Main.class.getResource(
                                "/view/customer_login.fxml")
                );
                stage.setScene(new Scene(loader.load(),
                        stage.getWidth(), stage.getHeight()));
            }

        } catch (Exception e) {
            generalErrorLabel.setStyle("-fx-text-fill: red;");
            generalErrorLabel.setText(e.getMessage());
            e.printStackTrace();
        }
    }

    // ── Reset form ────────────────────────────────────────────
    private void resetForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        addressField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        selectedIdCardPath = "";
        idCardLabel.setText("No file selected");
        idCardLabel.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 12px;");
        clearErrors();
    }

    // ── Back to login ─────────────────────────────────────────
    @FXML
    private void handleBack() throws Exception {
        Stage stage = (Stage) emailField.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(
                com.raez.raez_marketplace.Main.class.getResource("/view/customer_login.fxml")
        );
        stage.setScene(new Scene(loader.load(),
                stage.getWidth(), stage.getHeight()));
    }

    // ── Helpers ───────────────────────────────────────────────
    private boolean isValidPassword(String password) {
        if (password.length() < 8) return false;
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasNumber = password.matches(".*\\d.*");
        return hasLetter && hasNumber;
    }

    private void clearErrors() {
        firstNameErrorLabel.setText("");
        lastNameErrorLabel.setText("");
        emailErrorLabel.setText("");
        phoneErrorLabel.setText("");
        passwordErrorLabel.setText("");
        confirmPasswordErrorLabel.setText("");
        idCardErrorLabel.setText("");
        generalErrorLabel.setText("");
    }
}