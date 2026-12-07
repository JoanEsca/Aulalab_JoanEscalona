package cl.duoc.aulalab;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cl/duoc/aulalab/view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        URL css = getClass().getResource("/cl/duoc/aulalab/view/estilos.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("AulaLab - Gestión de Solicitudes de Talleres");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}