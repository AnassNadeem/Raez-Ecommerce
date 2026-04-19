package Ecommerce1.Ecommerce1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.sql.Connection;        // ADD THIS
import java.sql.SQLException;      // ADD THIS

public class App extends Application {
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        stage.setTitle("Ecommerce1");

        // ADD THIS BLOCK ↓
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("✅ Connected to database successfully!");
        } catch (SQLException e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
        }
        // ADD THIS BLOCK ↑

        showLogin();
        stage.show();
    }

    private void showLogin() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginScreen.fxml"));
        Scene scene = new Scene(loader.load(), 900, 600);
        scene.getStylesheets().add(getClass().getResource("/login.css").toExternalForm());
        LoginScreenController controller = loader.getController();
        controller.setOnLoginListener((type, email) -> {
            try {
                if ("staff".equals(type)) {
                    showStaffDashboard();
                } else {
                    showUserDashboard();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        stage.setTitle("Login");
        stage.setScene(scene);
    }

    private void showStaffDashboard() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/StaffDashboard.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/login.css").toExternalForm());
        StaffDashboardController controller = loader.getController();
        controller.setOnLogout(() -> {
            try {
                showLogin();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        stage.setTitle("Staff Dashboard");
        stage.setScene(scene);
    }

    public void showUserDashboard() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/UserDashboard.fxml"));
        Scene scene = new Scene(loader.load(), 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/login.css").toExternalForm());
        UserDashboardController controller = loader.getController();
        controller.setOnLogout(() -> {
            try {
                showLogin();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        stage.setTitle("User Dashboard");
        stage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}