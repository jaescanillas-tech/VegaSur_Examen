package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.connection.ConexionDB;
import iku.proyects.supermercado_vega.model.Boletas.Boleta;
import iku.proyects.supermercado_vega.model.Boletas.DetalleBoleta;
import iku.proyects.supermercado_vega.model.Productos.Perecible;
import iku.proyects.supermercado_vega.model.Productos.Producto;
import iku.proyects.supermercado_vega.model.Users.Administracion;
import iku.proyects.supermercado_vega.model.Users.Bodegero;
import iku.proyects.supermercado_vega.model.Users.Cajero;
import iku.proyects.supermercado_vega.model.Users.Usuario;
import iku.proyects.supermercado_vega.model.proveedor.Ciudad;
import iku.proyects.supermercado_vega.model.proveedor.Comuna;
import iku.proyects.supermercado_vega.model.proveedor.Proveedor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

// Aquí están todas las consultas SQL. Implementa los DAOs del proyecto.
public class SQLSupermercadoDAO implements ProductoDao, ProveedorDao, UsuarioDao, BoletaDao, ComunaDao {

    // ===== PRODUCTO =====
    private static final String SELECT_PRODUCTO = """
            SELECT p.codigo, p.nom_prod, p.marca, p.stock, p.date_elab, p.date_venc,
                   p.precio_compr, p.precio_venta, p.id_tipoProducto, p.estado, pr.nom_prov
            FROM PRODUCTO p
            JOIN PROVEEDOR pr ON pr.id_prov = p.id_prov
            """;

    private static final String INSERT_PRODUCTO = """
            INSERT INTO PRODUCTO (codigo, nom_prod, marca, stock, date_elab, date_venc,
                                  precio_compr, precio_venta, estado, id_prov, id_tipoProducto)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, (SELECT id_prov FROM PROVEEDOR WHERE nom_prov = ?), ?)
            """;

    private static final String UPDATE_PRODUCTO = """
            UPDATE PRODUCTO
            SET nom_prod = ?, marca = ?, stock = ?, date_venc = ?,
                precio_compr = ?, precio_venta = ?, estado = ?
            WHERE codigo = ? AND id_prov = (SELECT id_prov FROM PROVEEDOR WHERE nom_prov = ?)
            """;

    private static final String DELETE_PRODUCTO = """
            DELETE FROM PRODUCTO
            WHERE codigo = ? AND id_prov = (SELECT id_prov FROM PROVEEDOR WHERE nom_prov = ?)
            """;

    // ===== PROVEEDOR =====
    private static final String SELECT_PROVEEDOR = """
            SELECT pr.id_prov, pr.nom_prov, c.id_com, c.nom_com, ci.id_ciud, ci.nom_ciud
            FROM PROVEEDOR pr
            JOIN COMUNA c ON c.id_com = pr.id_comuna
            JOIN CIUDAD ci ON ci.id_ciud = c.id_ciud
            """;

    private static final String SELECT_COMUNA = """
            SELECT c.id_com, c.nom_com, ci.id_ciud, ci.nom_ciud
            FROM COMUNA c
            JOIN CIUDAD ci ON ci.id_ciud = c.id_ciud
            ORDER BY ci.nom_ciud, c.nom_com
            """;

    private static final String INSERT_PROVEEDOR = "INSERT INTO PROVEEDOR (nom_prov, id_comuna) VALUES (?, ?)";
    private static final String UPDATE_PROVEEDOR = "UPDATE PROVEEDOR SET nom_prov = ?, id_comuna = ? WHERE id_prov = ?";
    private static final String DELETE_PROVEEDOR = "DELETE FROM PROVEEDOR WHERE id_prov = ?";

    // ===== USUARIO =====
    private static final String SELECT_USUARIO = """
            SELECT u.run, u.prim_nom_user, u.seg_nom_user, u.prim_apellido_user,
                   u.seg_apellido_user, u.fono, u.password, tu.nom_tipo_user AS tipo_user_nombre
            FROM USUARIO u
            JOIN TIPO_USER tu ON tu.id_user = u.tipo_user
            """;

    private static final String INSERT_USUARIO = "INSERT INTO USUARIO (run, prim_nom_user, seg_nom_user, prim_apellido_user, seg_apellido_user, password, fono, tipo_user) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_USUARIO = "UPDATE USUARIO SET prim_nom_user = ?, seg_nom_user = ?, prim_apellido_user = ?, seg_apellido_user = ?, password = ?, fono = ?, tipo_user = ? WHERE run = ?";
    private static final String DELETE_USUARIO = "DELETE FROM USUARIO WHERE run = ?";

    // ===== BOLETA =====
    private static final String SELECT_BOLETA = "SELECT id_boleta, date_boleta, run_cajero, monto_neto, total FROM Boleta ORDER BY id_boleta";
    private static final String INSERT_BOLETA = "INSERT INTO Boleta (nom_empresa, date_boleta, rut, run_cajero, monto_neto, total) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_DETALLE = "SELECT codigo_producto, id_proveedor, cantidad, precio_unit FROM DETALLE_BOLETA WHERE Boleta_id_boleta = ?";
    private static final String INSERT_DETALLE = "INSERT INTO DETALLE_BOLETA (codigo_producto, id_proveedor, cantidad, precio_unit, Boleta_id_boleta) VALUES (?, (SELECT id_prov FROM PROVEEDOR WHERE nom_prov = ?), ?, ?, ?)";

    // ================= PRODUCTO =================

    @Override
    public List<Producto> obtenerProducto() throws PersistenciaException {
        List<Producto> productos = new ArrayList<>();
        ProductoMapper mapper = new ProductoMapper();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_PRODUCTO);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(mapper.mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los productos: " + e.getMessage(), e);
        }
        return productos;
    }

    @Override
    public void ingresarProducto(Producto p) throws PersistenciaException {
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_PRODUCTO)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getMarca());
            ps.setInt(4, p.getStock());
            ps.setDate(5, Date.valueOf(p.getFecha_elab()));
            setFechaVenc(ps, 6, p);
            ps.setDouble(7, p.getPrecioCompra());
            ps.setDouble(8, p.getPrecioVenta());
            ps.setString(9, p.getEstado().name());
            ps.setString(10, p.getProveedor());
            ps.setInt(11, tipoProductoId(p));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo ingresar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarProducto(Producto p) throws PersistenciaException {
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_PRODUCTO)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getMarca());
            ps.setInt(3, p.getStock());
            setFechaVenc(ps, 4, p);
            ps.setDouble(5, p.getPrecioCompra());
            ps.setDouble(6, p.getPrecioVenta());
            ps.setString(7, p.getEstado().name());
            ps.setString(8, p.getCodigo());
            ps.setString(9, p.getProveedor());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarProducto(Producto p) throws PersistenciaException {
        try (Connection con = ConexionDB.getConnection()) {
            int referencias = contarReferencias(con,
                    "SELECT COUNT(*) FROM DETALLE_BOLETA WHERE codigo_producto = ? "
                            + "AND id_proveedor = (SELECT id_prov FROM PROVEEDOR WHERE nom_prov = ?)",
                    p.getCodigo(), p.getProveedor());
            if (referencias > 0) {
                throw new PersistenciaException("No se puede eliminar el producto " + p.getCodigo()
                        + " porque aparece en " + referencias + " detalle(s) de boleta. "
                        + "Se conserva para no alterar el historial de ventas.");
            }
            try (PreparedStatement ps = con.prepareStatement(DELETE_PRODUCTO)) {
                ps.setString(1, p.getCodigo());
                ps.setString(2, p.getProveedor());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el producto para eliminar.");
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 2292) {
                throw new PersistenciaException("No se puede eliminar el producto porque está asociado "
                        + "a registros del historial de ventas.", e);
            }
            throw new PersistenciaException("No se pudo eliminar el producto: " + e.getMessage(), e);
        }
    }

    private void setFechaVenc(PreparedStatement ps, int indice, Producto p) throws SQLException {
        if (p instanceof Perecible per) {
            ps.setDate(indice, Date.valueOf(per.getFechaVencimiento()));
        } else {
            ps.setNull(indice, Types.DATE);
        }
    }

    // 1 = No Perecible   -   2 = Perecible (tabla TIPO_PRODUCTO)
    private int tipoProductoId(Producto p) {
        return p instanceof Perecible ? 2 : 1;
    }

    // ================= PROVEEDOR =================

    @Override
    public List<Proveedor> obtenerProveedor() throws PersistenciaException {
        List<Proveedor> proveedores = new ArrayList<>();
        ProveedorMapper mapper = new ProveedorMapper();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_PROVEEDOR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                proveedores.add(mapper.mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los proveedores: " + e.getMessage(), e);
        }
        return proveedores;
    }

    @Override
    public void ingresarProveedor(Proveedor proveedor) throws PersistenciaException {
        if (proveedor.getComuna().getId() == 0) {
            throw new PersistenciaException("La comuna del proveedor no existe en la base de datos.");
        }
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_PROVEEDOR, new String[]{"ID_PROV"})) {
            ps.setString(1, proveedor.getNombre());
            ps.setInt(2, proveedor.getComuna().getId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    proveedor.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo ingresar el proveedor: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarProveedor(Proveedor proveedor) throws PersistenciaException {
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_PROVEEDOR)) {
            ps.setString(1, proveedor.getNombre());
            ps.setInt(2, proveedor.getComuna().getId());
            ps.setInt(3, proveedor.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el proveedor: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarProveedor(Proveedor proveedor) throws PersistenciaException {
        try (Connection con = ConexionDB.getConnection()) {
            int productos = contarReferencias(con,
                    "SELECT COUNT(*) FROM PRODUCTO WHERE id_prov = ?", proveedor.getId());
            if (productos > 0) {
                throw new PersistenciaException("No se puede eliminar el proveedor "
                        + proveedor.getNombre() + " porque tiene " + productos
                        + " producto(s) asociado(s). Elimina primero los productos que no tengan historial "
                        + "de ventas; los productos vendidos deben conservarse.");
            }
            try (PreparedStatement ps = con.prepareStatement(DELETE_PROVEEDOR)) {
                ps.setInt(1, proveedor.getId());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el proveedor para eliminar.");
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 2292) {
                throw new PersistenciaException("No se puede eliminar el proveedor porque todavía tiene "
                        + "productos asociados.", e);
            }
            throw new PersistenciaException("No se pudo eliminar el proveedor: " + e.getMessage(), e);
        }
    }

    private int contarReferencias(Connection con, String consulta, Object... parametros) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(consulta)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("La consulta de referencias no devolvió resultados.");
                }
                return rs.getInt(1);
            }
        }
    }

    // ================= COMUNA =================

    @Override
    public List<Comuna> obtenerComunas() throws PersistenciaException {
        List<Comuna> comunas = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_COMUNA);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Ciudad ciudad = new Ciudad(rs.getString("nom_ciud"));
                ciudad.setId(rs.getInt("id_ciud"));
                Comuna comuna = new Comuna(rs.getString("nom_com"), ciudad);
                comuna.setId(rs.getInt("id_com"));
                comunas.add(comuna);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar las comunas: " + e.getMessage(), e);
        }
        return comunas;
    }

    // ================= USUARIO =================

    @Override
    public List<Usuario> obtenerUsuario() throws PersistenciaException {
        List<Usuario> usuarios = new ArrayList<>();
        UsuarioMapper mapper = new UsuarioMapper();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_USUARIO);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapper.mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los usuarios: " + e.getMessage(), e);
        }
        return usuarios;
    }

    @Override
    public Usuario obtenerUsuarioPorRun(String run) throws PersistenciaException {
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_USUARIO + " WHERE u.run = ?")) {
            ps.setString(1, run);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new UsuarioMapper().mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public void ingresarUsuario(Usuario u) throws PersistenciaException {
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_USUARIO)) {
            ps.setString(1, u.getRun());
            ps.setString(2, u.getfNombre());
            ps.setString(3, u.getsNombre());
            ps.setString(4, u.getfApellido());
            ps.setString(5, u.getsApellido());
            ps.setString(6, u.getPassword());
            ps.setString(7, u.getFono());
            ps.setInt(8, tipoUsuarioId(con, u));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo ingresar el usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarUsuario(Usuario u) throws PersistenciaException {
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_USUARIO)) {
            ps.setString(1, u.getfNombre());
            ps.setString(2, u.getsNombre());
            ps.setString(3, u.getfApellido());
            ps.setString(4, u.getsApellido());
            ps.setString(5, u.getPassword());
            ps.setString(6, u.getFono());
            ps.setInt(7, tipoUsuarioId(con, u));
            ps.setString(8, u.getRun());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarUsuario(Usuario u) throws PersistenciaException {
        try (Connection con = ConexionDB.getConnection()) {
            int boletas = contarReferencias(con,
                    "SELECT COUNT(*) FROM BOLETA WHERE run_cajero = ?", u.getRun());
            if (boletas > 0) {
                throw new PersistenciaException("No se puede eliminar al usuario " + u.getRun()
                        + " porque está asociado a " + boletas + " boleta(s). "
                        + "Se conserva para proteger el historial de ventas.");
            }
            try (PreparedStatement ps = con.prepareStatement(DELETE_USUARIO)) {
                ps.setString(1, u.getRun());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el usuario para eliminar.");
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 2292) {
                throw new PersistenciaException("No se puede eliminar al usuario porque está asociado "
                        + "a boletas del historial.", e);
            }
            throw new PersistenciaException("No se pudo eliminar el usuario: " + e.getMessage(), e);
        }
    }

    private int tipoUsuarioId(Connection con, Usuario u) throws SQLException {
        String[] nombresTipo;
        if (u instanceof Administracion) {
            nombresTipo = new String[]{"ADMINISTRACION", "ADMINISTRACIÓN", "ADMIN"};
        } else if (u instanceof Bodegero) {
            nombresTipo = new String[]{"BODEGUERO", "BODEGERO"};
        } else if (u instanceof Cajero) {
            nombresTipo = new String[]{"CAJERO"};
        } else {
            throw new IllegalArgumentException("Este tipo de usuario no tiene id en la base de datos.");
        }

        String consulta = "SELECT id_user FROM TIPO_USER WHERE UPPER(nom_tipo_user) = ?";
        for (String nombreTipo : nombresTipo) {
            try (PreparedStatement ps = con.prepareStatement(consulta)) {
                ps.setString(1, nombreTipo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id_user");
                    }
                }
            }
        }
        throw new SQLException("No se encontró el tipo de usuario en TIPO_USER: "
                + String.join("/", nombresTipo));
    }

    // ================= BOLETA =================

    @Override
    public List<Boleta> obtenerBoleta() throws PersistenciaException {
        List<Boleta> boletas = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BOLETA);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario cajero = obtenerUsuarioPorRun(rs.getString("run_cajero"));
                Boleta b = new Boleta(rs.getDate("date_boleta").toLocalDate(), cajero,
                        rs.getDouble("monto_neto"), rs.getDouble("total"));
                b.setId(rs.getInt("id_boleta"));
                cargarDetalles(con, b);
                boletas.add(b);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar las boletas: " + e.getMessage(), e);
        }
        return boletas;
    }

    @Override
    public void ingresarBoleta(Boleta boleta) throws PersistenciaException {
        if (boleta.getDetalles().isEmpty()) {
            throw new PersistenciaException("No se puede registrar una boleta sin productos.");
        }
        try (Connection con = ConexionDB.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement psStock = con.prepareStatement("""
                        UPDATE PRODUCTO
                        SET stock = stock - ?
                        WHERE codigo = ?
                          AND id_prov = (SELECT id_prov FROM PROVEEDOR WHERE nom_prov = ?)
                          AND stock >= ?
                          AND estado = 'EnGondola'
                          AND (date_venc IS NULL OR date_venc > TRUNC(SYSDATE))
                        """)) {
                    for (DetalleBoleta detalle : boleta.getDetalles()) {
                        psStock.setInt(1, detalle.getCantidad());
                        psStock.setString(2, detalle.getProducto().getCodigo());
                        psStock.setString(3, detalle.getProducto().getProveedor());
                        psStock.setInt(4, detalle.getCantidad());
                        if (psStock.executeUpdate() != 1) {
                            throw new SQLException("Stock insuficiente o producto no disponible en góndola: "
                                    + detalle.getProducto().getCodigo());
                        }
                    }
                }

                try (PreparedStatement psB = con.prepareStatement(INSERT_BOLETA, new String[]{"ID_BOLETA"})) {
                    psB.setString(1, boleta.getNombreEmpresa());
                    psB.setDate(2, Date.valueOf(boleta.getDate_Boleta()));
                    psB.setString(3, boleta.getRutEmpresa());
                    psB.setString(4, boleta.getUsuarioCaja().getRun());
                    psB.setDouble(5, boleta.getMonto_neto());
                    psB.setDouble(6, boleta.getTotal());
                    psB.executeUpdate();
                    try (ResultSet keys = psB.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No se pudo obtener el folio de la boleta.");
                        }
                        boleta.setId(keys.getInt(1));
                    }
                }
                try (PreparedStatement psD = con.prepareStatement(INSERT_DETALLE)) {
                    for (DetalleBoleta d : boleta.getDetalles()) {
                        psD.setString(1, d.getProducto().getCodigo());
                        psD.setString(2, d.getProducto().getProveedor());
                        psD.setInt(3, d.getCantidad());
                        psD.setDouble(4, d.getPrecioUnitario());
                        psD.setInt(5, boleta.getId());
                        psD.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo ingresar la boleta: " + e.getMessage(), e);
        }
    }

    private void cargarDetalles(Connection con, Boleta boleta) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_DETALLE)) {
            ps.setInt(1, boleta.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto producto = buscarProducto(con, rs.getString("codigo_producto"), rs.getInt("id_proveedor"));
                    int cantidad = rs.getInt("cantidad");
                    double precio = rs.getDouble("precio_unit");
                    boleta.agregarDetalle(new DetalleBoleta(producto, cantidad, precio));
                }
            }
        }
    }

    private Producto buscarProducto(Connection con, String codigo, int idProv) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_PRODUCTO + " WHERE p.codigo = ? AND p.id_prov = ?")) {
            ps.setString(1, codigo);
            ps.setInt(2, idProv);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ProductoMapper().mapear(rs);
                }
            }
        }
        throw new SQLException("No se encontró el producto " + codigo + " de la boleta.");
    }
}