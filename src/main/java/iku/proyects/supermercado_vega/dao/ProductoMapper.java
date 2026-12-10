package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Productos.NoPerecible;
import iku.proyects.supermercado_vega.model.Productos.Perecible;
import iku.proyects.supermercado_vega.model.Productos.Producto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ProductoMapper {

    public Producto mapear(ResultSet rs) throws SQLException {
        String codigo = rs.getString("Codigo");
        String nom_prod = rs.getString("Nombre del Producto");
        String marca = rs.getString("Marca");
        int stock = rs.getInt("Stock");
        LocalDate date_elab = rs.getDate("date_elab").toLocalDate();
        int precio_compr = rs.getInt("precio_compr");
        int precio_venta = rs.getInt("precio_venta");
        int id_prov = rs.getInt("id_prov");
        String nomProv = rs.getString("nom_prov");
        int id_tipoProducto = rs.getInt("id_tipoProducto");

        Producto producto;

        if (id_tipoProducto == 1) {
            producto = new NoPerecible(
              codigo, nom_prod, marca, stock, precio_venta, precio_compr, date_elab, nomProv
            );
        } else if (id_tipoProducto == 2) {
            LocalDate date_venc = rs.getDate("date_venc").toLocalDate();
            producto = new Perecible(
                    codigo, nom_prod, marca, stock, precio_venta, precio_compr, date_elab, nom_prod, date_venc);
        } else {
            throw new SQLException("Solo debes ingresar 1 (No Perecible) o 2 (Perecible).");
        }

        return producto;

    }

}
