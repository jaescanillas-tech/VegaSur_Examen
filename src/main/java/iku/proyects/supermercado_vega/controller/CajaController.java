package iku.proyects.supermercado_vega.controller;

import iku.proyects.supermercado_vega.dao.PersistenciaException;
import iku.proyects.supermercado_vega.dao.ProductoDao;
import iku.proyects.supermercado_vega.dao.SQLSupermercadoDAO;
import iku.proyects.supermercado_vega.model.Boletas.Boleta;
import iku.proyects.supermercado_vega.model.Boletas.DetalleBoleta;
import iku.proyects.supermercado_vega.model.Productos.Estado;
import iku.proyects.supermercado_vega.model.Productos.Producto;
import iku.proyects.supermercado_vega.model.Users.Cajero;
import iku.proyects.supermercado_vega.model.Users.Usuario;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class CajaController {

    private final ProductoDao productoDao = new SQLSupermercadoDAO();
    private final ObservableList<DetalleBoleta> detallesVenta = FXCollections.observableArrayList();
    private final ObservableList<Producto> productosInventario = FXCollections.observableArrayList();
    private final FilteredList<Producto> inventarioFiltrado = new FilteredList<>(productosInventario);
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML public Label labelCaja;
    @FXML public Label labelVentaEnCurso;
    @FXML public Label labelSuperVega;
    @FXML public Label labelPuntoVenta;
    @FXML public Label textProductosEnVenta;
    @FXML public Label labelCantidadArticulos;
    @FXML public TableColumn<DetalleBoleta, String> tableProducto;
    @FXML public TableColumn<DetalleBoleta, Integer> tableCantidad;
    @FXML public TableColumn<DetalleBoleta, String> tablePrecioUnitario;
    @FXML public TableColumn<DetalleBoleta, String> tableSubtotal;
    @FXML public Label textResumenPago;
    @FXML public Label textSubtotal;
    @FXML public Label textIVA;
    @FXML public Label textTotalPagar;
    @FXML public Label textMetodoPago;
    @FXML private Label labelUsuario;
    @FXML private TextField textBuscar;
    @FXML private TableView<DetalleBoleta> tablaVenta;
    @FXML private Label lblSubtotal;
    @FXML private Label lblIva;
    @FXML private Label lblTotal;
    @FXML private Label labelNombreUser;
    @FXML private AnchorPane panelInventarioVenta;
    @FXML private TextField filtroInventario;
    @FXML private Label labelCantidadInventario;
    @FXML private TableView<Producto> tablaInventarioVenta;
    @FXML private TableColumn<Producto, String> colCodigoInventario;
    @FXML private TableColumn<Producto, String> colNombreInventario;
    @FXML private TableColumn<Producto, String> colMarcaInventario;
    @FXML private TableColumn<Producto, String> colStockInventario;
    @FXML private TableColumn<Producto, String> colPrecioInventario;
    @FXML private Button btnInventario;
    @FXML private Button btnCaja;
    @FXML private Button btnEfectivo;
    @FXML private Button btnTarjeta;
    @FXML private Button btnTransferencia;

    private Usuario usuario;
    private String metodoPago;

    @FXML
    public void initialize() {
        tableProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProducto().getNombre()));
        tableCantidad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        tablePrecioUnitario.setCellValueFactory(c ->
                new SimpleStringProperty(formatoMoneda.format(c.getValue().getPrecioUnitario())));
        tableSubtotal.setCellValueFactory(c ->
                new SimpleStringProperty(formatoMoneda.format(c.getValue().subtotal())));
        tablaVenta.setItems(detallesVenta);
        textBuscar.setOnAction(event -> onBuscar());
        colCodigoInventario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombreInventario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colMarcaInventario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colStockInventario.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getStock())));
        colPrecioInventario.setCellValueFactory(c ->
                new SimpleStringProperty(formatoMoneda.format(c.getValue().getPrecioVenta())));
        tablaInventarioVenta.setItems(inventarioFiltrado);
        filtroInventario.textProperty().addListener((observable, anterior, texto) -> filtrarInventario(texto));
        tablaInventarioVenta.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && tablaInventarioVenta.getSelectionModel().getSelectedItem() != null) {
                agregarProductoSeleccionado();
            }
        });
        labelUsuario.setText("Cajero");
        actualizarResumen();
    }

    @FXML
    private void onBuscar() {
        mostrarInventario(textBuscar.getText());
        textBuscar.clear();
    }

    private void mostrarInventario(String busquedaInicial) {
        panelInventarioVenta.setVisible(true);
        panelInventarioVenta.setManaged(true);
        filtroInventario.setText(busquedaInicial == null ? "" : busquedaInicial.trim());
        btnInventario.getStyleClass().setAll("sidebar-activo");
        btnCaja.getStyleClass().setAll("menu-item");
        try {
            productosInventario.setAll(productoDao.obtenerProducto().stream()
                    .filter(producto -> producto.getEstado() == Estado.EnGondola)
                    .filter(producto -> producto.getStock() > 0)
                    .filter(producto -> !producto.isVencido())
                    .toList());
            filtrarInventario(filtroInventario.getText());
        } catch (PersistenciaException e) {
            productosInventario.clear();
            mostrarAviso("No se pudo cargar el inventario: " + e.getMessage());
        }
    }

    private void filtrarInventario(String texto) {
        String consulta = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        inventarioFiltrado.setPredicate(producto -> consulta.isEmpty()
                || producto.getCodigo().toLowerCase(Locale.ROOT).contains(consulta)
                || producto.getNombre().toLowerCase(Locale.ROOT).contains(consulta)
                || producto.getMarca().toLowerCase(Locale.ROOT).contains(consulta));
        labelCantidadInventario.setText(inventarioFiltrado.size()
                + (inventarioFiltrado.size() == 1 ? " producto" : " productos"));
    }

    @FXML
    private void agregarProductoSeleccionado() {
        Producto producto = tablaInventarioVenta.getSelectionModel().getSelectedItem();
        if (producto == null) {
            mostrarAviso("Selecciona un producto del inventario.");
            return;
        }
        solicitarCantidad(producto);
    }

    private void solicitarCantidad(Producto producto) {
        int cantidadEnVenta = detallesVenta.stream()
                .filter(detalle -> detalle.getProducto().getCodigo().equals(producto.getCodigo()))
                .mapToInt(DetalleBoleta::getCantidad)
                .sum();
        int disponible = producto.getStock() - cantidadEnVenta;
        if (disponible <= 0) {
            mostrarAviso("Ya agregaste todas las unidades disponibles de ese producto a la venta.");
            return;
        }

        TextInputDialog dialogo = new TextInputDialog("1");
        dialogo.setTitle("Agregar producto");
        dialogo.setHeaderText(producto.getNombre() + " (" + producto.getCodigo() + ")");
        dialogo.setContentText("Cantidad (disponibles: " + disponible + "):");
        dialogo.showAndWait().ifPresent(texto -> {
            try {
                int cantidad = Integer.parseInt(texto.trim());
                if (cantidad <= 0 || cantidad > disponible) {
                    throw new NumberFormatException();
                }
                DetalleBoleta detalleExistente = detallesVenta.stream()
                        .filter(detalle -> detalle.getProducto().getCodigo().equals(producto.getCodigo()))
                        .findFirst()
                        .orElse(null);
                if (detalleExistente == null) {
                    detallesVenta.add(new DetalleBoleta(producto, cantidad));
                } else {
                    detalleExistente.setCantidad(detalleExistente.getCantidad() + cantidad);
                    tablaVenta.refresh();
                }
                actualizarResumen();
            } catch (NumberFormatException e) {
                mostrarAviso("Ingresa una cantidad entera entre 1 y " + disponible + ".");
            }
        });
    }

    private void actualizarResumen() {
        double total = detallesVenta.stream().mapToDouble(DetalleBoleta::subtotal).sum();
        double neto = total / 1.19;
        lblSubtotal.setText(formatoMoneda.format(neto));
        lblIva.setText(formatoMoneda.format(total - neto));
        lblTotal.setText(formatoMoneda.format(total));
        int cantidadArticulos = detallesVenta.stream().mapToInt(DetalleBoleta::getCantidad).sum();
        labelCantidadArticulos.setText(cantidadArticulos + (cantidadArticulos == 1 ? " artículo" : " artículos"));
    }

    private void mostrarAviso(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK);
        alerta.setTitle("Caja");
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    @FXML
    private void onEfectivo() {
        seleccionarMetodoPago("Efectivo", btnEfectivo);
    }

    @FXML
    private void onTarjeta() {
        seleccionarMetodoPago("Tarjeta", btnTarjeta);
    }

    @FXML
    private void onTransferencia() {
        seleccionarMetodoPago("Transferencia", btnTransferencia);
    }

    private void seleccionarMetodoPago(String metodo, Button botonSeleccionado) {
        metodoPago = metodo;
        btnEfectivo.getStyleClass().setAll("btn-pago");
        btnTarjeta.getStyleClass().setAll("btn-pago");
        btnTransferencia.getStyleClass().setAll("btn-pago");
        botonSeleccionado.getStyleClass().setAll("btn-pago-seleccionado");
        textMetodoPago.setText("Método de pago: " + metodo);
    }

    @FXML
    private void onFinalizarVenta() {
        if (!(usuario instanceof Cajero cajero)) {
            mostrarAviso("No se encontró el usuario cajero de esta sesión.");
            return;
        }
        if (detallesVenta.isEmpty()) {
            mostrarAviso("Agrega al menos un producto antes de finalizar la venta.");
            return;
        }
        if (metodoPago == null) {
            mostrarAviso("Selecciona efectivo, tarjeta o transferencia antes de finalizar.");
            return;
        }

        double total = detallesVenta.stream().mapToDouble(DetalleBoleta::subtotal).sum();
        double neto = total / 1.19;
        Boleta boleta = new Boleta(LocalDate.now(), cajero, neto, total);
        detallesVenta.forEach(boleta::agregarDetalle);
        try {
            new SQLSupermercadoDAO().ingresarBoleta(boleta);
            detallesVenta.clear();
            metodoPago = null;
            textMetodoPago.setText("Método de pago");
            btnEfectivo.getStyleClass().setAll("btn-verde");
            btnTarjeta.getStyleClass().setAll("btn-pago");
            btnTransferencia.getStyleClass().setAll("btn-pago");
            actualizarResumen();
            if (panelInventarioVenta.isVisible()) {
                mostrarInventario("");
            }
            mostrarAviso("Venta registrada correctamente.\nBoleta N.º " + boleta.getId()
                    + "\nTotal: " + formatoMoneda.format(total));
        } catch (PersistenciaException e) {
            mostrarAviso("No se pudo finalizar la venta. No se vació el carrito.\n" + e.getMessage());
        }
    }

    @FXML
    private void onCancelarVenta() {
        detallesVenta.clear();
        metodoPago = null;
        textMetodoPago.setText("Método de pago");
        btnEfectivo.getStyleClass().setAll("btn-verde");
        btnTarjeta.getStyleClass().setAll("btn-pago");
        btnTransferencia.getStyleClass().setAll("btn-pago");
        actualizarResumen();
    }

    @FXML public void onInicio(ActionEvent actionEvent) {

    }

    @FXML public void onInventario(ActionEvent actionEvent) {
        mostrarInventario("");
    }

    @FXML public void onCaja(ActionEvent actionEvent) {
        cerrarInventario();
    }

    @FXML
    private void onCerrarInventario() {
        cerrarInventario();
    }

    private void cerrarInventario() {
        panelInventarioVenta.setVisible(false);
        panelInventarioVenta.setManaged(false);
        btnInventario.getStyleClass().setAll("menu-item");
        btnCaja.getStyleClass().setAll("sidebar-activo");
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

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        String nombre = usuario.nombreCompleto();
        labelUsuario.setText(nombre);
        labelNombreUser.setText(nombre);
    }

    // cerrar seccion

    @FXML
    private void onCerrarSesion(ActionEvent event) {
        LoginController.cerrarSesion((Node) event.getSource());
    }
}
