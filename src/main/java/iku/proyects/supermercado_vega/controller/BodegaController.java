package iku.proyects.supermercado_vega.controller;

import iku.proyects.supermercado_vega.dao.PersistenciaException;
import iku.proyects.supermercado_vega.dao.ProductoDao;
import iku.proyects.supermercado_vega.dao.ProveedorDao;
import iku.proyects.supermercado_vega.dao.SQLSupermercadoDAO;
import iku.proyects.supermercado_vega.model.Productos.Estado;
import iku.proyects.supermercado_vega.model.Productos.NoPerecible;
import iku.proyects.supermercado_vega.model.Productos.Perecible;
import iku.proyects.supermercado_vega.model.Productos.Producto;
import iku.proyects.supermercado_vega.model.Users.Usuario;
import iku.proyects.supermercado_vega.model.proveedor.Proveedor;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.util.StringConverter;

import javafx.event.ActionEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BodegaController {
    // colores paleta: #1cbbc4 #4fd190 #ffb762 #ff9459

    private final ProductoDao dao = new SQLSupermercadoDAO();
    private final ProveedorDao proveedorDao = new SQLSupermercadoDAO();

    private boolean esPerecible = false;

    private Usuario usuario;

    @FXML private Button btn_agregarProducto;
    @FXML private Button btn_Agregar;
    @FXML private Button btn_Modificar;
    @FXML private Button btn_Eliminar;
    @FXML private Button btn_Busqueda;
    @FXML private Button btn_Filtro;
    @FXML private Button btn_BorrarFiltro;
    @FXML private Label lblEstado;
    @FXML private Label lblVencimiento;
    @FXML private ChoiceBox<String> tipoProd;
    @FXML private TextField codigo;
    @FXML private TextField nom_prod;
    @FXML private TextField marca;
    @FXML private TextField precioV;
    @FXML private TextField precioC;
    @FXML private TextField busqueda_prod;
    @FXML private Spinner<Integer> stock;
    @FXML private ChoiceBox<Proveedor> proveedores;
    @FXML private ChoiceBox<Estado> estados;
    @FXML private DatePicker fech_elab;
    @FXML private DatePicker fech_venc;
    @FXML private AnchorPane venProd;
    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colMarca;
    @FXML private TableColumn<Producto, String> colProveedor;
    @FXML private TableColumn<Producto, LocalDate> colVence;
    @FXML private TableColumn<Producto, String> colEstado;
    @FXML private TableColumn<Producto, Integer> conStockEstado;
    @FXML private Label username;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colMarca.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMarca()));
        colProveedor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProveedor()));
        colVence.setCellValueFactory(d -> new SimpleObjectProperty<>(vencimientoDe(d.getValue())));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().name()));
        conStockEstado.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getStock()));
        conStockEstado.setCellFactory(column -> new TableCell<>() {
            private final Label indicador = new Label();

            {
                indicador.getStyleClass().add("stock-indicador");
                setStyle("-fx-alignment: CENTER;");
            }

            @Override
            protected void updateItem(Integer cantidad, boolean empty) {
                super.updateItem(cantidad, empty);
                if (empty || cantidad == null) {
                    setGraphic(null);
                    return;
                }

                String nivel;
                String texto;
                if (cantidad == 0) {
                    nivel = "stock-agotado";
                    texto = "Agotado · 0";
                } else if (cantidad <= 20) {
                    nivel = "stock-bajo";
                    texto = "Bajo · " + cantidad;
                } else if (cantidad <= 80) {
                    nivel = "stock-medio";
                    texto = "Medio · " + cantidad;
                } else {
                    nivel = "stock-alto";
                    texto = "Alto · " + cantidad;
                }

                indicador.getStyleClass().setAll("stock-indicador", nivel);
                indicador.setText(texto);
                setGraphic(indicador);
            }
        });

        tipoProd.setItems(FXCollections.observableArrayList("No Perecible", "Perecible"));
        tipoProd.setOnAction(e -> mostrarVencimiento("Perecible".equals(tipoProd.getValue())));

        estados.setItems(FXCollections.observableArrayList(Estado.values()));
        stock.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 999, 0));
        stock.setEditable(true);
        proveedores.setConverter(new StringConverter<Proveedor>() {
            @Override
            public String toString(Proveedor p) {
                return p == null ? "" : p.getNombre();
            }

            @Override
            public Proveedor fromString(String texto) {
                return null;
            }
        });

        try {
            proveedores.setItems(FXCollections.observableArrayList(proveedorDao.obtenerProveedor()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }

        // doble clic en una fila: entra en modo modificar
        tabla.setOnMouseClicked(e -> {
            Producto p = tabla.getSelectionModel().getSelectedItem();
            if (e.getClickCount() == 2 && p != null) {
                cargarFormulario(p);
                modoModificar();
            }
        });

        // se filtra al escribir y también al presionar Enter
        busqueda_prod.textProperty().addListener((obs, viejo, texto) -> filtrar(texto));
        busqueda_prod.setOnAction(e -> onBuscar());

        modoAgregar();
        mostrarVencimiento(false);
        recargar();
    }

    // Guarda el usuario que inició sesión

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        username.setText(usuario.nombreCompleto());
    }

    // ===== búsqueda =====

    @FXML
    private void onBuscar() {
        filtrar(busqueda_prod.getText());
    }

    @FXML
    private void onBorrarFiltro() {
        busqueda_prod.clear();
        recargar();
    }

    // cerrar seccion
    @FXML
    private void onCerrarSesion(ActionEvent event) {
        LoginController.cerrarSesion((Node) event.getSource());
    }

    @FXML
    private void onFiltro() {
        mostrarAviso("Próxima actualización");
    }

    // muestra solo los productos cuyo código, nombre o marca contiene el texto
    private void filtrar(String texto) {
        String buscando = texto.trim().toLowerCase();
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : consultarProductos()) {
            if (p.getCodigo().toLowerCase().contains(buscando)
                    || p.getNombre().toLowerCase().contains(buscando)
                    || p.getMarca().toLowerCase().contains(buscando)) {
                resultado.add(p);
            }
        }
        cargarTabla(resultado);
    }

    // ===== modos y visibilidad =====

    private void modoAgregar() {
        mostrar(estados, false);
        mostrar(lblEstado, false);
        mostrar(btn_Agregar, true);
        mostrar(btn_Modificar, false);
        mostrar(btn_Eliminar, false);
        habilitarClave(true);
    }

    private void modoModificar() {
        mostrar(estados, true);
        mostrar(lblEstado, true);
        mostrar(btn_Agregar, false);
        mostrar(btn_Modificar, true);
        mostrar(btn_Eliminar, true);
        habilitarClave(false);
        venProd.setVisible(true);
    }

    // muestra u oculta la fecha de vencimiento según el tipo de producto
    public void mostrarVencimiento(boolean perecible) {
        esPerecible = perecible;
        mostrar(fech_venc, perecible);
        mostrar(lblVencimiento, perecible);
        if (!perecible) {
            fech_venc.setValue(null);
        }
    }

    private void mostrar(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    // al elegir un producto, código, proveedor y tipo no se pueden cambiar
    private void habilitarClave(boolean libre) {
        codigo.setDisable(!libre);
        proveedores.setDisable(!libre);
        tipoProd.setDisable(!libre);
    }

    // ===== botones del formulario =====

    @FXML
    private void onMostrarFormulario() {
        if (venProd.isVisible()) {
            venProd.setVisible(false);
            return;
        }
        onLimpiar();
        venProd.setVisible(true);
    }

    @FXML
    private void onLimpiar() {
        codigo.clear();
        nom_prod.clear();
        marca.clear();
        precioV.clear();
        precioC.clear();
        stock.getValueFactory().setValue(0);
        proveedores.setValue(null);
        estados.setValue(null);
        tipoProd.setValue(null);
        fech_elab.setValue(null);
        mostrarVencimiento(false);
        tabla.getSelectionModel().clearSelection();
        modoAgregar();
    }

    @FXML
    private void onAgregar() {
        try {
            dao.ingresarProducto(crearDesdeFormulario());
            onLimpiar();
            recargar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onModificar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla.");
            return;
        }
        try {
            Producto cambiado = crearDesdeFormulario();
            cambiado.setEstado(estados.getValue() != null ? estados.getValue() : seleccionado.getEstado());
            dao.actualizarProducto(cambiado);
            onLimpiar();
            recargar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla.");
            return;
        }
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar " + seleccionado.getNombre() + " (" + seleccionado.getCodigo() + ")?",
                ButtonType.YES, ButtonType.NO);
        if (confirmar.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        try {
            dao.eliminarProducto(seleccionado);
            onLimpiar();
            recargar();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ===== ayudas =====

    // lee el formulario y crea el tipo de producto correcto
    private Producto crearDesdeFormulario() {
        // confirma el número escrito con el teclado en el stock
        stock.increment(0);

        if (tipoProd.getValue() == null) {
            throw new IllegalArgumentException("Elige el tipo de producto.");
        }
        Proveedor proveedor = proveedores.getValue();
        LocalDate fechaElab = fech_elab.getValue();
        if (proveedor == null) {
            throw new IllegalArgumentException("Elige un proveedor.");
        }
        if (fechaElab == null) {
            throw new IllegalArgumentException("Elige la fecha de elaboración.");
        }

        String cod = codigo.getText().trim();
        String nombre = nom_prod.getText().trim();
        String marcaTxt = marca.getText().trim();
        int cantidad = stock.getValue();
        double venta = leerPrecio(precioV, "precio de venta");
        double compra = leerPrecio(precioC, "precio de compra");

        if (esPerecible) {
            LocalDate vence = fech_venc.getValue();
            if (vence == null) {
                throw new IllegalArgumentException("Elige la fecha de vencimiento.");
            }
            return new Perecible(cod, nombre, marcaTxt, cantidad, venta, compra,
                    fechaElab, proveedor.getNombre(), vence);
        }
        return new NoPerecible(cod, nombre, marcaTxt, cantidad, venta, compra,
                fechaElab, proveedor.getNombre());
    }

    private double leerPrecio(TextField campo, String nombre) {
        try {
            return Double.parseDouble(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El " + nombre + " debe ser un número.");
        }
    }

    private void cargarFormulario(Producto p) {
        codigo.setText(p.getCodigo());
        nom_prod.setText(p.getNombre());
        marca.setText(p.getMarca());
        precioV.setText(String.valueOf(p.getPrecioVenta()));
        precioC.setText(String.valueOf(p.getPrecioCompra()));
        stock.getValueFactory().setValue(p.getStock());
        estados.setValue(p.getEstado());
        fech_elab.setValue(p.getFecha_elab());
        tipoProd.setValue(p instanceof Perecible ? "Perecible" : "No Perecible");
        mostrarVencimiento(p instanceof Perecible);
        fech_venc.setValue(vencimientoDe(p));
        for (Proveedor pr : proveedores.getItems()) {
            if (pr.getNombre().equals(p.getProveedor())) {
                proveedores.setValue(pr);
                break;
            }
        }
    }

    private LocalDate vencimientoDe(Producto p) {
        return p instanceof Perecible per ? per.getFechaVencimiento() : null;
    }

    private List<Producto> consultarProductos() {
        try {
            return dao.obtenerProducto();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
            return new ArrayList<>();
        }
    }

    private void cargarTabla(List<Producto> productos) {
        tabla.setItems(FXCollections.observableArrayList(productos));
    }

    // vuelve a cargar la tabla respetando lo que hay escrito en la búsqueda
    private void recargar() {
        filtrar(busqueda_prod.getText());
    }

    // ventana de error simple: solo el mensaje
    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje, ButtonType.OK);
        alerta.setTitle("Aviso");
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    // aviso simple de información
    private void mostrarAviso(String mensaje) {
        Alert aviso = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK);
        aviso.setTitle("Aviso");
        aviso.setHeaderText(null);
        aviso.showAndWait();
    }

}