package com.raez.raez_marketplace;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/welcome.fxml")
        );
        Scene scene = new Scene(loader.load(), stage.getWidth(), stage.getHeight());
        scene.setFill(Color.WHITE);
        stage.setTitle("RAEZ Marketplace");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}