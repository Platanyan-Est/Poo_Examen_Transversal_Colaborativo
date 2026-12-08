package dev.platanyan.poo_examen;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;

/**
 * Carga la ventana principal definida en main-view.fxml.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/dev/platanyan/poo_examen/view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("GameForge Store & Lab — Gestión de Órdenes y Clientes");
        stage.setScene(scene);
        stage.show();
    }
}