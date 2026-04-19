module com.raez.raez_marketplace {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.raez.raez_marketplace to javafx.fxml;
    opens com.raez.raez_marketplace.controller to javafx.fxml;
    opens com.raez.raez_marketplace.util to javafx.fxml;
    opens com.raez.raez_marketplace.model to javafx.fxml;
    opens com.raez.raez_marketplace.dao to javafx.fxml;

    exports com.raez.raez_marketplace;
}