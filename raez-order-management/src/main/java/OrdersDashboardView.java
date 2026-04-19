import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class OrdersDashboardView {

    public static Scene createScene(Stage stage, String username) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to right, #192844, #223355 18%, #f4f4f7 18%, #f4f4f7 100%);");

        VBox sidebar = createSidebar();
        VBox content = createContent(stage, username);

        root.setLeft(sidebar);
        root.setCenter(content);
        return new Scene(root, 1440, 900);
    }

    private static VBox createSidebar() {
        VBox sidebar = new VBox(24);
        sidebar.setPadding(new Insets(24, 14, 24, 14));
        sidebar.setPrefWidth(260);
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #111d31, #1a2942); -fx-border-color: rgba(255,255,255,0.06);");

        HBox brand = new HBox(12);
        brand.setAlignment(Pos.CENTER_LEFT);
        Label badge = new Label("R");
        badge.setTextFill(Color.web("#0f1930"));
        badge.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        badge.setMinSize(40, 40);
        badge.setAlignment(Pos.CENTER);
        badge.setStyle("-fx-background-color: white; -fx-background-radius: 30;");

        Label title = new Label("RAEZ");
        title.setFont(Font.font("Arial", FontWeight.MEDIUM, 26));
        title.setTextFill(Color.WHITE);

        brand.getChildren().addAll(badge, title);

        VBox nav = new VBox(10,
                navButton("Dashboard", false),
                navButton("Orders", true),
                navButton("Customers", false),
                navButton("Products", false),
                navButton("Settings", false)
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button bottomSettings = new Button("⚙  Settings");
        bottomSettings.setPrefWidth(220);
        bottomSettings.setAlignment(Pos.CENTER_LEFT);
        bottomSettings.setStyle("-fx-background-color: transparent; -fx-text-fill: #d2d7e4; -fx-font-size: 16px;");

        sidebar.getChildren().addAll(brand, sectionLine(), nav, spacer, sectionLine(), bottomSettings);
        return sidebar;
    }

    private static VBox createContent(Stage stage, String username) {
        VBox content = new VBox(18);
        content.setPadding(new Insets(24, 28, 28, 28));

        HBox topBar = new HBox(12);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label heading = new Label("Order Management");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        heading.setTextFill(Color.web("#1d2432"));

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Button signIn = ghostButton("Sign In");
        Button register = primaryButton("Register");

        Circle avatar = new Circle(22, Color.web("#efb653"));
        Label initials = new Label(username.length() >= 2 ? username.substring(0, 2).toUpperCase() : username.toUpperCase());
        initials.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        HBox profile = new HBox(10, register, signIn);
        profile.setAlignment(Pos.CENTER);

        StackPaneWithLabel avatarBox = new StackPaneWithLabel(avatar, initials);
        Label caret = new Label("⌄");
        caret.setTextFill(Color.web("#707889"));
        caret.setFont(Font.font(18));

        topBar.getChildren().addAll(heading, topSpacer, signIn, register, avatarBox, caret);

        HBox statCards = new HBox(16,
                statCard("Total Orders", "245", "📋", "#f8f8f8", "#222b3b"),
                statCard("Processing", "32", "+", "#fbf6e7", "#b78410"),
                statCard("Shipped", "120", "⇢", "#edf5fd", "#1976d2"),
                statCard("Delivered", "93", "✓", "#eef8f0", "#1f8f48")
        );

        VBox mainPanel = new VBox(18);
        mainPanel.setPadding(new Insets(18));
        mainPanel.setStyle("-fx-background-color: #f2f2f6; -fx-background-radius: 18; -fx-border-radius: 18;");

        HBox filters = new HBox(12);
        filters.setAlignment(Pos.CENTER_LEFT);
        filters.setPadding(new Insets(12));
        filters.setStyle("-fx-background-color: white; -fx-background-radius: 14;");

        TextField searchField = new TextField();
        searchField.setPromptText("Search Order ID...");
        searchField.setPrefWidth(260);
        searchField.setStyle(controlStyle());

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All", "Paid", "Processing", "Shipped", "Delivered", "Cancelled");
        statusFilter.setValue("All");
        statusFilter.setPrefWidth(150);
        statusFilter.setStyle(controlStyle());

        ComboBox<String> dateFilter = new ComboBox<>();
        dateFilter.getItems().addAll("Date Range", "11/12", "12/12", "13/12", "14/12", "15/12");
        dateFilter.setValue("Date Range");
        dateFilter.setPrefWidth(180);
        dateFilter.setStyle(controlStyle());

        ComboBox<String> viewFilter = new ComboBox<>();
        viewFilter.getItems().addAll("All", "This Week", "This Month");
        viewFilter.setValue("All");
        viewFilter.setPrefWidth(120);
        viewFilter.setStyle(controlStyle());

        Button applyFilters = primaryButton("Apply Filters");
        applyFilters.setPrefWidth(170);
        applyFilters.setPrefHeight(42);

        filters.getChildren().addAll(searchField, statusFilter, dateFilter, viewFilter, applyFilters);

        ObservableList<Order> orders = FXCollections.observableArrayList(
                new Order("#API001", "John Smith", "Cake", 2, "11/12", "£100", "Paid"),
                new Order("#API002", "Sarah Lee", "Bread", 1, "12/12", "£10", "Processing"),
                new Order("#API003", "Michael Brown", "Shoes", 1, "13/12", "£150", "Shipped"),
                new Order("#API004", "Emily White", "Water", 2, "14/12", "£2", "Delivered"),
                new Order("#API005", "David Johnson", "Phones", 4, "15/12", "£1000", "Cancelled")
        );

        FilteredList<Order> filteredOrders = new FilteredList<>(orders, order -> true);

        TableView<Order> table = new TableView<>();
        table.setItems(filteredOrders);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(520);
        table.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-border-radius: 16;");

        TableColumn<Order, String> orderIdCol = column("Order ID", "orderId", 110);
        TableColumn<Order, String> customerCol = column("Customer", "customer", 160);
        TableColumn<Order, String> productCol = column("Product", "product", 140);
        TableColumn<Order, Integer> quantityCol = new TableColumn<>("Quantity");
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        quantityCol.setPrefWidth(100);
        TableColumn<Order, String> dateCol = column("Date", "date", 100);
        TableColumn<Order, String> amountCol = column("Amount", "amount", 110);
        TableColumn<Order, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(150);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label pill = new Label(item);
                pill.setFont(Font.font("Arial", FontWeight.MEDIUM, 13));
                pill.setPadding(new Insets(4, 12, 4, 12));
                switch (item.toLowerCase()) {
                    case "paid", "delivered" -> pill.setStyle("-fx-background-color: #e8f6ec; -fx-text-fill: #1f8f48; -fx-background-radius: 16;");
                    case "processing" -> pill.setStyle("-fx-background-color: #fff3d8; -fx-text-fill: #c48408; -fx-background-radius: 16;");
                    case "shipped" -> pill.setStyle("-fx-background-color: #e8f2ff; -fx-text-fill: #1976d2; -fx-background-radius: 16;");
                    default -> pill.setStyle("-fx-background-color: #fde9ea; -fx-text-fill: #c0392b; -fx-background-radius: 16;");
                }
                setGraphic(pill);
                setText(null);
            }
        });

        TableColumn<Order, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(120);
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button viewButton = primaryButton("View");
            {
                viewButton.setPrefWidth(72);
                viewButton.setPrefHeight(32);
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(viewButton);
                }
            }
        });

        table.getColumns().addAll(orderIdCol, customerCol, productCol, quantityCol, dateCol, amountCol, statusCol, actionCol);

        Runnable applyPredicate = () -> filteredOrders.setPredicate(order -> {
            String search = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
            String status = statusFilter.getValue();
            String date = dateFilter.getValue();

            boolean matchesSearch = search.isEmpty()
                    || order.getOrderId().toLowerCase().contains(search)
                    || order.getCustomer().toLowerCase().contains(search)
                    || order.getProduct().toLowerCase().contains(search);

            boolean matchesStatus = status == null || status.equals("All") || order.getStatus().equalsIgnoreCase(status);
            boolean matchesDate = date == null || date.equals("Date Range") || order.getDate().equals(date);

            return matchesSearch && matchesStatus && matchesDate;
        });

        applyFilters.setOnAction(e -> applyPredicate.run());
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyPredicate.run());
        statusFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyPredicate.run());
        dateFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyPredicate.run());

        HBox footer = new HBox(12);
        footer.setAlignment(Pos.CENTER_LEFT);

        Label footerText = new Label("Showing 1 to 5 of 100 orders");
        footerText.setTextFill(Color.web("#6e7483"));
        footerText.setFont(Font.font("Arial", 14));

        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);

        HBox pagination = new HBox(8,
                pageButton("‹", false),
                pageButton("1", true),
                pageButton("2", false),
                pageButton("3", false),
                pageButton("4", false),
                pageButton("5", false),
                pageButton("›", false)
        );
        pagination.setAlignment(Pos.CENTER_RIGHT);

        Button myCart = ghostButton("🛒 My Cart");
        Button logout = ghostButton("⎋ Log Out");
        logout.setOnAction(e -> stage.setScene(LoginView.createScene(stage)));

        footer.getChildren().addAll(footerText, footerSpacer, pagination, myCart, logout);

        mainPanel.getChildren().addAll(filters, table, footer);
        content.getChildren().addAll(topBar, statCards, mainPanel);
        return content;
    }

    private static Region sectionLine() {
        Region line = new Region();
        line.setPrefHeight(1);
        line.setStyle("-fx-background-color: rgba(255,255,255,0.08);");
        return line;
    }

    private static Button navButton(String text, boolean active) {
        Button button = new Button(text);
        button.setPrefWidth(220);
        button.setPrefHeight(52);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setTextFill(Color.WHITE);
        button.setFont(Font.font("Arial", FontWeight.MEDIUM, 16));
        if (active) {
            button.setStyle("-fx-background-color: linear-gradient(to right, #234a87, #203f77); -fx-background-radius: 14; -fx-cursor: hand;");
        } else {
            button.setStyle("-fx-background-color: transparent; -fx-background-radius: 14; -fx-cursor: hand;");
        }
        return button;
    }

    private static VBox statCard(String title, String value, String iconText, String background, String accent) {
        VBox card = new VBox(8);
        card.setPrefWidth(240);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 14;");

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label(iconText);
        icon.setMinSize(26, 26);
        icon.setAlignment(Pos.CENTER);
        icon.setTextFill(Color.WHITE);
        icon.setStyle("-fx-background-color: " + accent + "; -fx-background-radius: 20;");

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.MEDIUM, 15));
        titleLabel.setTextFill(Color.web("#2c3340"));

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 34));
        valueLabel.setTextFill(Color.web(accent));

        Region strip = new Region();
        strip.setPrefHeight(10);
        strip.setStyle("-fx-background-color: " + background + "; -fx-background-radius: 20;");

        top.getChildren().addAll(icon, titleLabel);
        card.getChildren().addAll(top, valueLabel, strip);
        return card;
    }

    private static <T> TableColumn<Order, T> column(String title, String property, double width) {
        TableColumn<Order, T> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        return column;
    }

    private static Button primaryButton(String text) {
        Button button = new Button(text);
        button.setTextFill(Color.WHITE);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        button.setStyle("-fx-background-color: linear-gradient(to right, #2d68d8, #3a78e7); -fx-background-radius: 10; -fx-cursor: hand;");
        return button;
    }

    private static Button ghostButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", FontWeight.MEDIUM, 14));
        button.setStyle("-fx-background-color: white; -fx-text-fill: #2c3340; -fx-background-radius: 10; -fx-border-color: #d8dce5; -fx-border-radius: 10; -fx-cursor: hand;");
        return button;
    }

    private static Button pageButton(String text, boolean active) {
        Button button = new Button(text);
        button.setPrefSize(38, 36);
        if (active) {
            button.setStyle("-fx-background-color: #2d68d8; -fx-text-fill: white; -fx-background-radius: 8;");
        } else {
            button.setStyle("-fx-background-color: white; -fx-text-fill: #3f4654; -fx-background-radius: 8; -fx-border-color: #d8dce5; -fx-border-radius: 8;");
        }
        return button;
    }

    private static String controlStyle() {
        return "-fx-background-color: white;" +
               "-fx-border-color: #d8dce5;" +
               "-fx-background-radius: 10;" +
               "-fx-border-radius: 10;";
    }

    private static class StackPaneWithLabel extends javafx.scene.layout.StackPane {
        StackPaneWithLabel(Circle circle, Label label) {
            super(circle, label);
            setAlignment(Pos.CENTER);
        }
    }
}
