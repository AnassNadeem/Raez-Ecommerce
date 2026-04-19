package com.raez.reviews.app;

import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;

import com.raez.reviews.controller.AdminDashboardController;
import com.raez.reviews.controller.CustomerDashboardController;
import com.raez.reviews.controller.LoginController;
import com.raez.reviews.controller.ReviewFormController;
import com.raez.reviews.model.Review;
import com.raez.reviews.model.ReviewDraft;
import com.raez.reviews.model.UserSession;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ReviewsApplication extends Application {
    private Stage primaryStage;
    private AppContext appContext;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.appContext = new AppContext(Path.of("data", "raez_master.db"));
        primaryStage.setTitle("RAEZ Reviews & Ratings");
        showLoginView();
        primaryStage.show();
    }

    public void showLoginView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/reviews-login-view.fxml"));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.init(this, appContext);
            Scene scene = createStyledScene(root);
            primaryStage.setScene(scene);
            applyResponsiveStageSize(0.54, 0.88, 780, 680);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load the login view.", exception);
        }
    }

    public void showCustomerDashboard(UserSession session) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/reviews-customer-dashboard.fxml"));
            Parent root = loader.load();
            CustomerDashboardController controller = loader.getController();
            controller.init(this, appContext, session);
            Scene scene = createStyledScene(root);
            primaryStage.setScene(scene);
            applyResponsiveStageSize(0.88, 0.90, 1120, 760);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load the customer dashboard.", exception);
        }
    }

    public void showAdminDashboard(UserSession session) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/reviews-admin-dashboard.fxml"));
            Parent root = loader.load();
            AdminDashboardController controller = loader.getController();
            controller.init(this, appContext, session);
            Scene scene = createStyledScene(root);
            primaryStage.setScene(scene);
            applyResponsiveStageSize(0.90, 0.92, 1180, 780);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load the admin dashboard.", exception);
        }
    }

    public void openReviewDialog(String title, Review existingReview, boolean adminMode, Consumer<ReviewDraft> onSave) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/reviews-review-form.fxml"));
            Parent root = loader.load();
            ReviewFormController controller = loader.getController();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(title);
            dialogStage.initOwner(primaryStage);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            controller.init(dialogStage, title, existingReview, adminMode, onSave);

            Scene scene = createStyledScene(root);
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);
            dialogStage.showAndWait();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load the review dialog.", exception);
        }
    }

    private Scene createStyledScene(Parent root) {
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/css/reviews-app.css").toExternalForm());
        return scene;
    }

    private void applyResponsiveStageSize(double widthRatio, double heightRatio, double minWidth, double minHeight) {
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();

        // Keep each view usable on smaller screens without wasting space on larger monitors.
        double width = Math.min(bounds.getWidth(), Math.max(minWidth, bounds.getWidth() * widthRatio));
        double height = Math.min(bounds.getHeight(), Math.max(minHeight, bounds.getHeight() * heightRatio));

        primaryStage.setMinWidth(Math.min(minWidth, bounds.getWidth()));
        primaryStage.setMinHeight(Math.min(minHeight, bounds.getHeight()));
        primaryStage.setWidth(width);
        primaryStage.setHeight(height);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
