import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class LoginView {

    public static Scene createScene(Stage stage) {
        StackPane root = new StackPane();
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #162743, #1f3558, #294773);");

        BorderPane card = new BorderPane();
        card.setMaxWidth(580);
        card.setMaxHeight(650);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 26;" +
                "-fx-border-radius: 26;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.20), 25, 0.2, 0, 10);"
        );

        VBox header = new VBox(10);
        header.setPadding(new Insets(34, 30, 28, 30));
        header.setAlignment(Pos.CENTER);

        HBox brand = new HBox(12);
        brand.setAlignment(Pos.CENTER);
        Label circle = new Label("R");
        circle.setTextFill(Color.WHITE);
        circle.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        circle.setMinSize(54, 54);
        circle.setAlignment(Pos.CENTER);
        circle.setStyle("-fx-background-color: #19233b; -fx-background-radius: 40;");

        Label title = new Label("RAEZ");
        title.setFont(Font.font("Arial", FontWeight.MEDIUM, 42));
        title.setTextFill(Color.web("#1c2541"));

        brand.getChildren().addAll(circle, title);

        Label subtitle = new Label("Warehouse Management");
        subtitle.setFont(Font.font("Arial", 18));
        subtitle.setTextFill(Color.web("#5f6778"));

        header.getChildren().addAll(brand, subtitle);

        VBox body = new VBox(16);
        body.setPadding(new Insets(28, 46, 34, 46));
        body.setStyle("-fx-border-color: #ececf3 transparent transparent transparent; -fx-border-width: 1;");

        Label userLabel = new Label("Username");
        userLabel.setFont(Font.font("Arial", FontWeight.MEDIUM, 16));
        userLabel.setTextFill(Color.web("#2f3442"));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setPrefHeight(48);
        usernameField.setStyle(fieldStyle());

        Label passwordLabel = new Label("Password");
        passwordLabel.setFont(Font.font("Arial", FontWeight.MEDIUM, 16));
        passwordLabel.setTextFill(Color.web("#2f3442"));

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(48);
        passwordField.setStyle(fieldStyle());

        CheckBox rememberMe = new CheckBox("Remember me");
        rememberMe.setSelected(true);
        rememberMe.setFont(Font.font("Arial", 14));

        Hyperlink forgotPassword = new Hyperlink("Forgot password?");
        forgotPassword.setFont(Font.font("Arial", 14));
        forgotPassword.setBorder(null);
        forgotPassword.setTextFill(Color.web("#2c68c9"));

        Region optionsSpacer = new Region();
        HBox.setHgrow(optionsSpacer, Priority.ALWAYS);

        HBox optionsRow = new HBox(10, rememberMe, optionsSpacer, forgotPassword);
        optionsRow.setAlignment(Pos.CENTER_LEFT);

        Label messageLabel = new Label();
        messageLabel.setTextFill(Color.web("#c0392b"));
        messageLabel.setFont(Font.font("Arial", 13));

        Button loginButton = new Button("Log In");
        loginButton.setPrefHeight(54);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        loginButton.setTextFill(Color.WHITE);
        loginButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #2d68d8, #3a78e7);" +
                "-fx-background-radius: 14;" +
                "-fx-cursor: hand;"
        );

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if ((username.equalsIgnoreCase("admin") && password.equals("admin123"))
                    || (username.equalsIgnoreCase("raez") && password.equals("1234"))) {
                stage.setScene(OrdersDashboardView.createScene(stage, username.isBlank() ? "KS" : username));
            } else {
                messageLabel.setText("Use admin / admin123 or raez / 1234");
            }
        });

        Label signText = new Label("Don't have an account? ");
        signText.setFont(Font.font("Arial", 14));
        signText.setTextFill(Color.web("#6c7385"));

        Hyperlink signUp = new Hyperlink("Sign up ›");
        signUp.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        signUp.setTextFill(Color.web("#2d68d8"));
        signUp.setBorder(null);

        HBox signRow = new HBox(signText, signUp);
        signRow.setAlignment(Pos.CENTER);

        body.getChildren().addAll(
                userLabel, usernameField,
                passwordLabel, passwordField,
                optionsRow,
                messageLabel,
                loginButton,
                signRow
        );

        HBox footer = new HBox(18);
        footer.setPadding(new Insets(20, 30, 24, 30));
        footer.setAlignment(Pos.CENTER);
        footer.setBackground(new Background(new BackgroundFill(Color.web("#f5f5f9"), new CornerRadii(0, 0, 26, 26, false), Insets.EMPTY)));

        Label help = footerLabel("Help");
        Label privacy = footerLabel("Privacy");
        Label terms = footerLabel("Terms");
        footer.getChildren().addAll(help, divider(), privacy, divider(), terms);

        card.setTop(header);
        card.setCenter(body);
        card.setBottom(footer);

        root.getChildren().add(card);
        return new Scene(root, 1200, 800);
    }

    private static Label divider() {
        Label divider = new Label("|");
        divider.setTextFill(Color.web("#b8beca"));
        return divider;
    }

    private static Label footerLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", 14));
        label.setTextFill(Color.web("#636b79"));
        return label;
    }

    private static String fieldStyle() {
        return "-fx-background-color: #f6f7fb;" +
               "-fx-border-color: #dde1ea;" +
               "-fx-border-radius: 12;" +
               "-fx-background-radius: 12;" +
               "-fx-font-size: 15px;";
    }
}
