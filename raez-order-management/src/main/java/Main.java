import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("RAEZ Order Management");
        stage.setMinWidth(1200);
        stage.setMinHeight(800);
        stage.setScene(LoginView.createScene(stage));
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
