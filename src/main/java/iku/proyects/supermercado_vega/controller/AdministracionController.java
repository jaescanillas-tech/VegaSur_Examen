package iku.proyects.supermercado_vega.controller;

import iku.proyects.supermercado_vega.dao.BoletaDao;
import iku.proyects.supermercado_vega.dao.ComunaDao;
import iku.proyects.supermercado_vega.dao.PersistenciaException;
import iku.proyects.supermercado_vega.dao.ProveedorDao;
import iku.proyects.supermercado_vega.dao.SQLSupermercadoDAO;
import iku.proyects.supermercado_vega.dao.UsuarioDao;
import iku.proyects.supermercado_vega.model.Boletas.Boleta;
import iku.proyects.supermercado_vega.model.Boletas.DetalleBoleta;
import iku.proyects.supermercado_vega.model.Users.Administracion;
import iku.proyects.supermercado_vega.model.Users.Bodegero;
import iku.proyects.supermercado_vega.model.Users.Cajero;
import iku.proyects.supermercado_vega.model.Users.Usuario;
import iku.proyects.supermercado_vega.model.proveedor.Comuna;
import iku.proyects.supermercado_vega.model.proveedor.Proveedor;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class AdministracionController {

    // Un solo objeto implementa todos los DAO
    private final SQLSupermercadoDAO dao = new SQLSupermercadoDAO();
    private final BoletaDao boletaDao = dao;
    private final ProveedorDao proveedorDao = dao;
    private final UsuarioDao usuarioDao = dao;
    private final ComunaDao comunaDao = dao;

    private Administracion administracion;
    private Usuario usuario;
    private List<Comuna> comunas = List.of();

    // ---- Indicadores ----
    @FXML private Label VentasHoy;
    @FXML private Label VentaSemanal;
    @FXML private Label VentaMensual;
    @FXML private Label PromedioVenta;
    @FXML private Label ProductosVendidosHoy;
    @FXML private Label ProdVendSemanal;

    // ---- Gráfico: total de boletas por día (últimos 7 días) ----
    @FXML private BarChart<String, Number> tablaVentaSemanal;

    // ---- Tabla de productos más vendidos ----
    @FXML private TableColumn<FilaProducto, String> tablaProdAdm;
    @FXML private TableColumn<FilaProducto, Integer> tablaCanAdm;
    @FXML private TableColumn<FilaProducto, String> tablaPrecioAdm;
    @FXML private TableColumn<FilaProducto, String> tablaTotalAdm;
    @FXML private TableColumn<FilaProducto, String> tablaProvAdm;

    // ---- Proveedores ----
    @FXML private TextField nomProv;
    @FXML private ChoiceBox<String> ciudad;
    @FXML private ChoiceBox<String> comuna;
    @FXML private TableView<Proveedor> tablaProveedores;
    @FXML private TableColumn<Proveedor, String> colNombreProv;
    @FXML private TableColumn<Proveedor, String> colComunaProv;
    @FXML private TableColumn<Proveedor, String> colCiudadProv;
    @FXML private Label lblEstadoProv;
    @FXML private AnchorPane menuProveedorCrear;
    @FXML private Button btn_menuUser;

    // ---- Usuarios ----
    @FXML private TextField runUser;
    @FXML private TextField nomUser;
    @FXML private TextField segNomUser;
    @FXML private TextField apeUser;
    @FXML private TextField segApeUser;
    @FXML private TextField fonoUser;
    @FXML private PasswordField passUser;
    @FXML private ChoiceBox<String> tipoUser;
    @FXML private TableView<Usuario> tablaUsuarios;
    @FXML private TableColumn<Usuario, String> colRunUser;
    @FXML private TableColumn<Usuario, String> colNombreUser;
    @FXML private TableColumn<Usuario, String> colRolUser;
    @FXML private TableColumn<Usuario, String> colFonoUser;
    @FXML private Label lblEstadoUser;
    @FXML private AnchorPane menuUsuarioCrear;
    @FXML private AnchorPane menuBoletas;
    @FXML private TableView<FilaBoleta> tablaBoletas;
    @FXML private TableColumn<FilaBoleta, String> colNumeroBoleta;
    @FXML private TableColumn<FilaBoleta, String> colFechaBoleta;
    @FXML private TableColumn<FilaBoleta, String> colCajeroBoleta;
    @FXML private TableColumn<FilaBoleta, String> colDetalleBoleta;
    @FXML private TableColumn<FilaBoleta, String> colNetoBoleta;
    @FXML private TableColumn<FilaBoleta, String> colTotalBoleta;
    @FXML private Label lblEstadoBoletas;
    @FXML private Label username;

    // Una fila de la tabla de productos más vendidos
    public record FilaProducto(String producto, int cantidad, String precioUnitario, String total, String proveedor) {}
    public record FilaBoleta(String numero, String fecha, String cajero, String detalle, String neto, String total) {}

    // Se llama solo al cargar la pantalla
    @FXML
    private void initialize() {
        tablaProdAdm.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().producto()));
        tablaCanAdm.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().cantidad()));
        tablaPrecioAdm.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().precioUnitario()));
        tablaTotalAdm.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().total()));
        tablaProvAdm.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().proveedor()));

        colNombreProv.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colComunaProv.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getComuna().getNombre()));
        colCiudadProv.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getComuna().getCiudad().getNombre()));
        tablaProveedores.setOnMouseClicked(e -> cargarProveedorSeleccionado());

        colRunUser.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRun()));
        colNombreUser.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().nombreCompleto()));
        colRolUser.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRol()));
        colFonoUser.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFono()));
        tablaUsuarios.setOnMouseClicked(e -> cargarUsuarioSeleccionado());

        colNumeroBoleta.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().numero()));
        colFechaBoleta.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().fecha()));
        colCajeroBoleta.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().cajero()));
        colDetalleBoleta.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().detalle()));
        colDetalleBoleta.setCellFactory(column -> new TableCell<>() {
            private final Text detalle = new Text();

            {
                detalle.wrappingWidthProperty().bind(widthProperty().subtract(12));
                setGraphic(detalle);
            }

            @Override
            protected void updateItem(String valor, boolean empty) {
                super.updateItem(valor, empty);
                detalle.setText(empty || valor == null ? "" : valor);
                setGraphic(empty ? null : detalle);
            }
        });
        colNetoBoleta.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().neto()));
        colTotalBoleta.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().total()));

        // ventana invisible
        menuProveedorCrear.setVisible(false);
        menuUsuarioCrear.setVisible(false);
        menuBoletas.setVisible(false);
        menuBoletas.setManaged(false);

        // Al elegir ciudad, se muestran solo sus comunas
        ciudad.setOnAction(e -> mostrarComunasDeCiudad());

        tipoUser.getItems().setAll("Administración", "Bodeguero", "Cajero");
        tipoUser.getSelectionModel().clearSelection();

        lblEstadoProv.setText("Seleccione una acción.");
        lblEstadoUser.setText("Seleccione una acción.");

        cargarComunas();
    }

    // Ventanas abrir
    @FXML
    public void onAbrirMenuProv(){
        if (menuProveedorCrear.isVisible()) {
            cerrarMenus();
            return;
        }
        cerrarMenus();
        menuProveedorCrear.setVisible(true);
        menuProveedorCrear.setManaged(true);
        onListarProveedores();
    }

    // Guarda el usuario que inició sesión

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        username.setText(usuario.nombreCompleto());
        if (usuario instanceof Administracion admin) {
            administracion = admin;
            actualizar();
        }
    }

    @FXML
    public void onAbrirMenuUser(){
        if (menuUsuarioCrear.isVisible()) {
            cerrarMenus();
            return;
        }
        cerrarMenus();
        menuUsuarioCrear.setVisible(true);
        menuUsuarioCrear.setManaged(true);
        onListarUsuarios();
    }

    @FXML
    private void onAbrirMenuBoletas() {
        if (menuBoletas.isVisible()) {
            cerrarMenus();
            return;
        }
        cerrarMenus();
        menuBoletas.setVisible(true);
        menuBoletas.setManaged(true);
        onListarBoletas();
        actualizar();
    }

    private void cerrarMenus() {
        menuProveedorCrear.setVisible(false);
        menuProveedorCrear.setManaged(false);
        menuUsuarioCrear.setVisible(false);
        menuUsuarioCrear.setManaged(false);
        menuBoletas.setVisible(false);
        menuBoletas.setManaged(false);
    }


    @FXML
    private void onActualizar() {
        actualizar();
    }

    @FXML
    private void onListarBoletas() {
        try {
            List<FilaBoleta> filas = boletaDao.obtenerBoleta().stream()
                    .sorted(Comparator.comparingInt(Boleta::getId).reversed())
                    .map(boleta -> {
                        String detalle = boleta.getDetalles().stream()
                                .map(d -> "%s — %s × %d (%s c/u; %s)".formatted(
                                        d.getProducto().getCodigo(),
                                        d.getProducto().getNombre(),
                                        d.getCantidad(),
                                        pesos(d.getPrecioUnitario()),
                                        pesos(d.subtotal())))
                                .collect(Collectors.joining("\n"));
                        return new FilaBoleta(
                                String.valueOf(boleta.getId()),
                                boleta.getDate_Boleta().toString(),
                                boleta.getUsuarioCaja().nombreCompleto(),
                                detalle,
                                pesos(boleta.getMonto_neto()),
                                pesos(boleta.getTotal()));
                    })
                    .toList();
            tablaBoletas.setItems(FXCollections.observableArrayList(filas));
            lblEstadoBoletas.setText(filas.size() + (filas.size() == 1
                    ? " boleta registrada." : " boletas registradas."));
        } catch (PersistenciaException e) {
            lblEstadoBoletas.setText("No se pudieron cargar las boletas: " + e.getMessage());
        }
    }

    // Cerrar Seccion

    @FXML
    private void onCerrarSesion(ActionEvent event) {
        LoginController.cerrarSesion((Node) event.getSource());
    }


    // ================= VENTAS =================

    // Calcula todo con las boletas que hay en la base
    private void actualizar() {
        if (administracion == null) {
            mostrarError("No hay un administrador cargado.");
            return;
        }
        try {
            List<Boleta> boletas = boletaDao.obtenerBoleta();
            LocalDate hoy = LocalDate.now();
            LocalDate inicioSemana = hoy.minusDays(6); // hoy y 6 días atrás = 7 días
            LocalDate inicioMes = hoy.withDayOfMonth(1);

            List<Boleta> deHoy = filtrar(boletas, hoy, hoy);
            List<Boleta> deLaSemana = filtrar(boletas, inicioSemana, hoy);
            List<Boleta> deEsteMes = filtrar(boletas, inicioMes, hoy);

            VentasHoy.setText(pesos(sumarTotales(deHoy)));
            VentaSemanal.setText(pesos(sumarTotales(deLaSemana)));
            VentaMensual.setText(pesos(sumarTotales(deEsteMes)));
            PromedioVenta.setText(pesos(sumarTotales(deLaSemana) / 7)); // promedio diario de la semana

            ProductosVendidosHoy.setText(String.valueOf(unidades(deHoy)));
            ProdVendSemanal.setText(String.valueOf(unidades(deLaSemana)));

            cargarGrafico(boletas, inicioSemana, hoy);
            cargarTopProductos(boletas);
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // Deja solo las boletas entre dos fechas (ambas incluidas)
    private List<Boleta> filtrar(List<Boleta> boletas, LocalDate desde, LocalDate hasta) {
        return boletas.stream()
                .filter(b -> !b.getDate_Boleta().isBefore(desde) && !b.getDate_Boleta().isAfter(hasta))
                .toList();
    }

    private double sumarTotales(List<Boleta> boletas) {
        return boletas.stream().mapToDouble(Boleta::getTotal).sum();
    }

    // Suma las unidades de todos los detalles de las boletas
    private int unidades(List<Boleta> boletas) {
        return boletas.stream()
                .flatMap(b -> b.getDetalles().stream())
                .mapToInt(DetalleBoleta::getCantidad)
                .sum();
    }

    // Una barra por día, con el total de las boletas de ese día
    private void cargarGrafico(List<Boleta> boletas, LocalDate desde, LocalDate hasta) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Ventas");

        for (LocalDate dia = desde; !dia.isAfter(hasta); dia = dia.plusDays(1)) {
            double total = sumarTotales(filtrar(boletas, dia, dia));
            String etiqueta = dia.getDayOfMonth() + "/" + dia.getMonthValue();
            serie.getData().add(new XYChart.Data<>(etiqueta, total));
        }

        tablaVentaSemanal.getData().setAll(serie);
    }

    // Agrupa los detalles por código de producto y los ordena por cantidad vendida
    private void cargarTopProductos(List<Boleta> boletas) {
        Map<String, List<DetalleBoleta>> porCodigo = boletas.stream()
                .flatMap(b -> b.getDetalles().stream())
                .collect(Collectors.groupingBy(d -> d.getProducto().getCodigo()));

        List<FilaProducto> filas = porCodigo.values().stream()
                .map(grupo -> {
                    DetalleBoleta primero = grupo.get(0);
                    int cantidad = grupo.stream().mapToInt(DetalleBoleta::getCantidad).sum();
                    double total = grupo.stream()
                            .mapToDouble(d -> d.getCantidad() * d.getPrecioUnitario())
                            .sum();
                    return new FilaProducto(
                            primero.getProducto().getNombre(),
                            cantidad,
                            pesos(primero.getPrecioUnitario()),
                            pesos(total),
                            primero.getProducto().getProveedor());
                })
                .sorted(Comparator.comparingInt(FilaProducto::cantidad).reversed())
                .toList();

        tablaProdAdm.getTableView().setItems(FXCollections.observableArrayList(filas));
    }

    // ================= PROVEEDORES =================

    // Carga las comunas desde la base y llena el ChoiceBox de ciudades
    private void cargarComunas() {
        try {
            comunas = comunaDao.obtenerComunas();
            ciudad.getItems().setAll(comunas.stream()
                    .map(c -> c.getCiudad().getNombre())
                    .distinct()
                    .sorted()
                    .toList());
            comuna.getItems().clear();
        } catch (PersistenciaException e) {
            mostrarEstadoProv(e.getMessage());
        }
    }

    // Muestra solo las comunas de la ciudad elegida
    private void mostrarComunasDeCiudad() {
        String ciudadElegida = ciudad.getValue();
        comuna.getItems().setAll(comunas.stream()
                .filter(c -> c.getCiudad().getNombre().equals(ciudadElegida))
                .map(Comuna::getNombre)
                .toList());
        comuna.getSelectionModel().clearSelection();
    }

    // Devuelve la comuna completa (con su id de la base) que está elegida en los ChoiceBox
    private Optional<Comuna> comunaSeleccionada() {
        String ciudadElegida = ciudad.getValue();
        String comunaElegida = comuna.getValue();
        if (ciudadElegida == null || comunaElegida == null) {
            return Optional.empty();
        }
        return comunas.stream()
                .filter(c -> c.getCiudad().getNombre().equals(ciudadElegida)
                        && c.getNombre().equals(comunaElegida))
                .findFirst();
    }

    // Busca un proveedor por nombre, sin importar mayúsculas
    private Optional<Proveedor> buscarProveedor(String nombre) throws PersistenciaException {
        return proveedorDao.obtenerProveedor().stream()
                .filter(p -> p.getNombre().equalsIgnoreCase(nombre))
                .findFirst();
    }

    @FXML
    private void onAgregarProveedor() {
        try {
            String nombre = nomProv.getText().trim();
            Comuna elegida = comunaSeleccionada()
                    .orElseThrow(() -> new IllegalArgumentException("Elija una ciudad y una comuna."));
            if (buscarProveedor(nombre).isPresent()) {
                throw new IllegalArgumentException("Ya existe un proveedor con ese nombre.");
            }
            Proveedor nuevo = new Proveedor(nombre, elegida);
            nuevo.setNombre(nombre); // valida el nombre: no vacío y máximo 25 caracteres
            proveedorDao.ingresarProveedor(nuevo);
            tablaProveedores.getSelectionModel().clearSelection();
            mostrarEstadoProv("Proveedor agregado.");
            onListarProveedores();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarEstadoProv(e.getMessage());
        }
    }

    @FXML
    private void onListarProveedores() {
        try {
            List<Proveedor> lista = proveedorDao.obtenerProveedor();
            tablaProveedores.setItems(FXCollections.observableArrayList(lista));
            mostrarEstadoProv("Listado actualizado.");
        } catch (PersistenciaException e) {
            mostrarEstadoProv(e.getMessage());
        }
    }

    private void cargarProveedorSeleccionado() {
        Proveedor seleccionado = tablaProveedores.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        nomProv.setText(seleccionado.getNombre());
        ciudad.setValue(seleccionado.getComuna().getCiudad().getNombre());
        comuna.setValue(seleccionado.getComuna().getNombre());
    }

    @FXML
    private void onModificarProveedor() {
        try {
            Proveedor proveedor = tablaProveedores.getSelectionModel().getSelectedItem();
            if (proveedor == null) {
                throw new IllegalArgumentException("Selecciona un proveedor de la tabla.");
            }
            String nombre = nomProv.getText().trim();
            boolean nombreDuplicado = proveedorDao.obtenerProveedor().stream()
                    .anyMatch(p -> p.getId() != proveedor.getId() && p.getNombre().equalsIgnoreCase(nombre));
            if (nombreDuplicado) {
                throw new IllegalArgumentException("Ya existe un proveedor con ese nombre.");
            }
            Comuna nueva = comunaSeleccionada()
                    .orElseThrow(() -> new IllegalArgumentException("Elija una ciudad y una comuna."));
            proveedor.setNombre(nombre);
            proveedor.setComuna(nueva);
            proveedorDao.actualizarProveedor(proveedor);
            mostrarEstadoProv("Proveedor actualizado.");
            tablaProveedores.getSelectionModel().clearSelection();
            onListarProveedores();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarEstadoProv(e.getMessage());
        }
    }

    @FXML
    private void onEliminarProveedor() {
        try {
            Proveedor proveedor = tablaProveedores.getSelectionModel().getSelectedItem();
            if (proveedor == null) {
                throw new IllegalArgumentException("Selecciona un proveedor de la tabla.");
            }
            if (!confirmar("¿Eliminar el proveedor " + proveedor.getNombre() + "?")) {
                return;
            }
            proveedorDao.eliminarProveedor(proveedor);
            tablaProveedores.getSelectionModel().clearSelection();
            mostrarEstadoProv("Proveedor eliminado.");
            onListarProveedores();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarEstadoProv(e.getMessage());
        }
    }

    // ================= USUARIOS =================

    @FXML
    private void onAgregarUsuario() {
        try {
            Usuario nuevo = crearUsuario(
                    tipoUser.getValue(),
                    runUser.getText().trim(),
                    nomUser.getText().trim(),
                    textoOpcional(segNomUser.getText()),
                    apeUser.getText().trim(),
                    textoOpcional(segApeUser.getText()),
                    fonoUser.getText().trim(),
                    passUser.getText());
            if (usuarioDao.obtenerUsuarioPorRun(nuevo.getRun()) != null) {
                throw new IllegalArgumentException("Ya existe un usuario con ese RUN.");
            }
            usuarioDao.ingresarUsuario(nuevo);
            tipoUser.getSelectionModel().clearSelection();
            tablaUsuarios.getSelectionModel().clearSelection();
            mostrarEstadoUser("Usuario agregado.");
            onListarUsuarios();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarEstadoUser(e.getMessage());
        }
    }

    @FXML
    private void onListarUsuarios() {
        try {
            List<Usuario> lista = usuarioDao.obtenerUsuario();
            tablaUsuarios.setItems(FXCollections.observableArrayList(lista));
            mostrarEstadoUser("Listado actualizado.");
        } catch (PersistenciaException e) {
            mostrarEstadoUser(e.getMessage());
        }
    }

    private void cargarUsuarioSeleccionado() {
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        runUser.setText(seleccionado.getRun());
        nomUser.setText(seleccionado.getfNombre());
        segNomUser.setText(seleccionado.getsNombre() == null ? "" : seleccionado.getsNombre());
        apeUser.setText(seleccionado.getfApellido());
        segApeUser.setText(seleccionado.getsApellido() == null ? "" : seleccionado.getsApellido());
        fonoUser.setText(seleccionado.getFono());
        passUser.clear();
        tipoUser.getSelectionModel().clearSelection();
    }

    @FXML
    private void onModificarUsuario() {
        try {
            Usuario u = tablaUsuarios.getSelectionModel().getSelectedItem();
            if (u == null) {
                throw new IllegalArgumentException("Selecciona un usuario de la tabla.");
            }
            if (!nomUser.getText().isBlank()) {
                u.setfNombre(nomUser.getText().trim());
            }
            u.setsNombre(textoOpcional(segNomUser.getText()));
            if (!apeUser.getText().isBlank()) {
                u.setfApellido(apeUser.getText().trim());
            }
            u.setsApellido(textoOpcional(segApeUser.getText()));
            if (!fonoUser.getText().isBlank()) {
                u.setFono(fonoUser.getText().trim());
            }
            if (!passUser.getText().isBlank()) {
                u.setPassword(passUser.getText());
            }
            Usuario actualizado = tipoUser.getValue() == null
                    ? u
                    : cambiarTipoUsuario(u, tipoUser.getValue());
            usuarioDao.actualizarUsuario(actualizado);
            tipoUser.getSelectionModel().clearSelection();
            tablaUsuarios.getSelectionModel().clearSelection();
            mostrarEstadoUser("Usuario modificado.");
            onListarUsuarios();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarEstadoUser(e.getMessage());
        }
    }

    private Usuario cambiarTipoUsuario(Usuario usuario, String tipo) {
        return switch (tipo) {
            case "Administración" -> new Administracion(
                    usuario.getRun(), usuario.getfNombre(), usuario.getsNombre(),
                    usuario.getfApellido(), usuario.getsApellido(), usuario.getFono(), usuario.getPassword());
            case "Bodeguero" -> new Bodegero(
                    usuario.getRun(), usuario.getfNombre(), usuario.getsNombre(),
                    usuario.getfApellido(), usuario.getsApellido(), usuario.getFono(), usuario.getPassword());
            case "Cajero" -> new Cajero(
                    usuario.getRun(), usuario.getfNombre(), usuario.getsNombre(),
                    usuario.getfApellido(), usuario.getsApellido(), usuario.getFono(), usuario.getPassword());
            default -> throw new IllegalArgumentException("Tipo de usuario no válido.");
        };
    }

    private String textoOpcional(String texto) {
        String valor = texto.trim();
        return valor.isEmpty() ? null : valor;
    }

    @FXML
    private void onEliminarUsuario() {
        try {
            Usuario u = tablaUsuarios.getSelectionModel().getSelectedItem();
            if (u == null) {
                throw new IllegalArgumentException("Selecciona un usuario de la tabla.");
            }
            if (usuario != null && u.getRun().equals(usuario.getRun())) {
                throw new IllegalArgumentException("No puede eliminar el usuario con el que inició sesión.");
            }
            if (!confirmar("¿Eliminar al usuario " + u.getRun() + "?")) {
                return;
            }
            usuarioDao.eliminarUsuario(u);
            tablaUsuarios.getSelectionModel().clearSelection();
            mostrarEstadoUser("Usuario eliminado.");
            onListarUsuarios();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarEstadoUser(e.getMessage());
        }
    }

    // Crea el tipo de usuario que está elegido en el ChoiceBox
    private Usuario crearUsuario(String tipo, String run, String nombre, String segundoNombre,
                                 String apellido, String segundoApellido, String fono, String clave) {
        if (tipo == null) {
            throw new IllegalArgumentException("Elija un tipo de usuario.");
        }
        return switch (tipo) {
            case "Administración" -> new Administracion(run, nombre, segundoNombre, apellido, segundoApellido, fono, clave);
            case "Bodeguero" -> new Bodegero(run, nombre, segundoNombre, apellido, segundoApellido, fono, clave);
            case "Cajero" -> new Cajero(run, nombre, segundoNombre, apellido, segundoApellido, fono, clave);
            default -> throw new IllegalArgumentException("Tipo de usuario no válido.");
        };
    }

    // ================= AYUDAS =================

    private boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(null);
        return alerta.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    private void mostrarEstadoProv(String texto) {
        lblEstadoProv.setText(texto);
    }

    private void mostrarEstadoUser(String texto) {
        lblEstadoUser.setText(texto);
    }

    // Formato de pesos chilenos, por ejemplo $1.990
    private String pesos(double valor) {
        return String.format("$%,.0f", valor);
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje, ButtonType.OK);
        alerta.setTitle("Aviso");
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}