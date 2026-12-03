package cl.duoc.australpack;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Scene scene = new Scene(new VBox(), 800, 600);
        stage.setTitle("AustralPack Logística");
        stage.setScene(scene);
        stage.show();
    }
}
