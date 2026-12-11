package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.proveedor.Ciudad;
import iku.proyects.supermercado_vega.model.proveedor.Comuna;
import iku.proyects.supermercado_vega.model.proveedor.Proveedor;

import java.sql.ResultSet;
import java.sql.SQLException;

// convierte una fila de PROVEEDOR (con su COMUNA y CIUDAD) en un objeto Proveedor
public class ProveedorMapper {

    public Proveedor mapear(ResultSet rs) throws SQLException {
        Ciudad ciudad = new Ciudad(rs.getString("nom_ciud"));
        ciudad.setId(rs.getInt("id_ciud"));

        Comuna comuna = new Comuna(rs.getString("nom_com"), ciudad);
        comuna.setId(rs.getInt("id_com"));

        Proveedor proveedor = new Proveedor(rs.getString("nom_prov"), comuna);
        proveedor.setId(rs.getInt("id_prov"));
        return proveedor;
    }
}