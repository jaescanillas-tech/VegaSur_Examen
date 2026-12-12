package iku.proyects.supermercado_vega;

import iku.proyects.supermercado_vega.controller.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class App extends Application {
    private static final String VISTA_PRINCIPAL = "login_view.fxml";

    @Override
    public void start(Stage stage) throws Exception {
        URL vista = App.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }
        FXMLLoader loader = new FXMLLoader(vista);
        Parent root = loader.load();
        stage.setTitle("Super Vega");
        stage.setScene(new Scene(root));
        LoginController controller = loader.getController();
        stage.show();

    }
}
