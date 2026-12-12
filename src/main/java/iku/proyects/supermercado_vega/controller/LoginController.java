package iku.proyects.supermercado_vega.controller;

import iku.proyects.supermercado_vega.dao.PersistenciaException;
import iku.proyects.supermercado_vega.dao.SQLSupermercadoDAO;
import iku.proyects.supermercado_vega.model.Users.Administracion;
import iku.proyects.supermercado_vega.model.Users.Bodegero;
import iku.proyects.supermercado_vega.model.Users.Cajero;
import iku.proyects.supermercado_vega.model.Users.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Polygon;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class LoginController {
    @FXML public VBox vbox1;
    @FXML public Region region1;
    @FXML public Region region2;
    @FXML public Region region3;
    @FXML public VBox vbox2;
    @FXML public HBox hbox1;
    @FXML public Pane panePolygons;
    @FXML public Polygon polygon1;
    @FXML public Polygon polygon2;
    @FXML public Label labelSuperVega;
    @FXML public Label labelTitulo;
    @FXML public VBox vbox3;
    @FXML public Label labelIngresoRUN;
    @FXML public TextField textRUN;
    @FXML public Label labelIngresoContrasenia;
    @FXML public PasswordField textContrasenia;
    @FXML public Label labelError;
    @FXML public Button btnIngresarCuenta;

    private static final String RUTA_VISTAS = "/iku/proyects/supermercado_vega/";

    @FXML public void onIngresar(ActionEvent actionEvent) {
        SQLSupermercadoDAO dao = new SQLSupermercadoDAO();
        labelError.setVisible(false);

        String run = textRUN.getText().replace(".", "").replace("-", "").trim().toUpperCase();
        String contrasenia = textContrasenia.getText();

        if (run.isEmpty() || contrasenia.isEmpty()) {
            mostrarError("Ingresa tu RUN y tu contraseña.");
            return;
        }

        try {
            Usuario usuario = dao.obtenerUsuarioPorRun(run);
            if (usuario == null || !usuario.verificarContrasena(contrasenia)) {
                mostrarError("RUN o contraseña incorrectos.");
                return;
            }
            abrirPantallaPrincipal(usuario);
        } catch (PersistenciaException e) {
            mostrarError("No se pudo conectar con la base de datos.");
        }
    }

    private void abrirPantallaPrincipal(Usuario usuario) {
        // Elige la vista según el tipo de usuario
        String archivo;
        if (usuario instanceof Administracion) {
            archivo = "Administracion_view.fxml";
        } else if (usuario instanceof Bodegero) {
            archivo = "inventory_view.fxml";
        } else if (usuario instanceof Cajero) {
            archivo = "caja_view.fxml";
        } else {
            mostrarError("Tipo de usuario no reconocido.");
            return;
        }

        try {
            URL vista = getClass().getResource(RUTA_VISTAS + archivo);
            if (vista == null) {
                throw new IOException("No se encontró el archivo " + archivo);
            }

            FXMLLoader loader = new FXMLLoader(vista);
            Parent raiz = loader.load();
            System.out.println("LOOKUP username = " + raiz.lookup("#username"));
            System.out.println("RUTA FXML = " + vista);

            // Le pasa el usuario al controller de la pantalla que se abrió
            Object controller = loader.getController();
            if (controller instanceof AdministracionController adm) {
                adm.setUsuario(usuario);
            } else if (controller instanceof BodegaController bodega) {
                bodega.setUsuario(usuario);
            } else if (controller instanceof CajaController caja) {
                caja.setUsuario(usuario);
            }

            Stage stage = (Stage) btnIngresarCuenta.getScene().getWindow();
            stage.setScene(new Scene(raiz, 1000, 650));

        } catch (IOException | IllegalStateException e) {
            mostrarError("No se pudo abrir la pantalla principal: " + e.getMessage());
        }
    }

    // Vuelve a la pantalla de login desde cualquier otra pantalla
    public static void cerrarSesion(Node origen) {
        try {
            URL vista = LoginController.class.getResource("/iku/proyects/supermercado_vega/login_view.fxml");
            if (vista == null) {
                throw new IOException("No se encontró login_view.fxml");
            }
            Parent raiz = new FXMLLoader(vista).load();
            Stage stage = (Stage) origen.getScene().getWindow();
            stage.setScene(new Scene(raiz, 1000, 650));
        } catch (IOException | IllegalStateException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR, "No se pudo cerrar la sesión: " + e.getMessage(), ButtonType.OK);
            alerta.setTitle("Aviso");
            alerta.setHeaderText(null);
            alerta.showAndWait();
        }
    }

    private void mostrarError(String mensaje) {
        labelError.setText(mensaje);
        labelError.setVisible(true);
    }
}
