package iku.proyects.supermercado_vega.controller;

import iku.proyects.supermercado_vega.model.Boletas.DetalleBoleta;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CajaController {

    @FXML public Label labelCaja;
    @FXML public Label labelVentaEnCurso;
    @FXML public Label labelSuperVega;
    @FXML public Label labelPuntoVenta;
    @FXML public Label textProductosEnVenta;
    @FXML public Label labelCantidadArticulos;
    @FXML public TableColumn tableProducto;
    @FXML public TableColumn tableCantidad;
    @FXML public TableColumn tablePrecioUnitario;
    @FXML public TableColumn tableSubtotal;
    @FXML public Label textResumenPago;
    @FXML public Label textSubtotal;
    @FXML public Label textIVA;
    @FXML public Label textTotalPagar;
    @FXML public Label textMetodoPago;
    @FXML private Label labelUsuario;
    @FXML private TextField textBuscar;
    @FXML private TableView<DetalleBoleta> tablaVenta;
    @FXML private Label lblSubtotal;
    @FXML private Label lblTotal;
    @FXML private Button btnFinalizar;

    @FXML
    public void initialize() {
        labelUsuario.setText("Cajero");
        lblSubtotal.setText("$0.00");
        lblTotal.setText("$0.00");
    }

    @FXML
    private void onBuscar() {

    }

    @FXML
    private void onEscanear() {

    }

    @FXML
    private void onEfectivo() {

    }

    @FXML
    private void onTarjeta() {

    }

    @FXML
    private void onTransferencia() {

    }

    @FXML
    private void onFinalizarVenta() {

    }

    @FXML
    private void onCancelarVenta() {

    }

    @FXML public void onInicio(ActionEvent actionEvent) {

    }

    @FXML public void onInventario(ActionEvent actionEvent) {

    }

    @FXML public void onCaja(ActionEvent actionEvent) {

    }

    @FXML public void onHistorialDeVentas(ActionEvent actionEvent) {

    }

    @FXML public void onAdministracion(ActionEvent actionEvent) {

    }

    @FXML public void onAjustes(ActionEvent actionEvent) {

    }

    public TextField getTextBuscar() {
        return textBuscar;
    }

    public void setTextBuscar(TextField textBuscar) {
        this.textBuscar = textBuscar;
    }
}

