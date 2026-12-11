package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Productos.Estado;
import iku.proyects.supermercado_vega.model.Productos.NoPerecible;
import iku.proyects.supermercado_vega.model.Productos.Perecible;
import iku.proyects.supermercado_vega.model.Productos.Producto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ProductoMapper {
    public Producto mapear(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nom_prod");
        String marca = rs.getString("marca");
        int stock = rs.getInt("stock");
        double precioVenta = rs.getDouble("precio_venta");
        double precioCompra = rs.getDouble("precio_compr");
        LocalDate fechaElab = rs.getDate("date_elab").toLocalDate();
        String proveedor = rs.getString("nom_prov");
        int idTipo = rs.getInt("id_tipoProducto");
        Estado estado = Estado.valueOf(rs.getString("estado"));

        Producto producto;
        if (idTipo == 1) {
            producto = new NoPerecible(codigo, nombre, marca, stock,
                    precioVenta, precioCompra, fechaElab, proveedor);
        } else if (idTipo == 2) {
            LocalDate fechaVenc = rs.getDate("date_venc").toLocalDate();
            producto = new Perecible(codigo, nombre, marca, stock,
                    precioVenta, precioCompra, fechaElab, proveedor, fechaVenc);
        } else {
            throw new SQLException("Tipo de producto desconocido: " + idTipo);
        }

        producto.setEstado(estado);
        return producto;
    }
}