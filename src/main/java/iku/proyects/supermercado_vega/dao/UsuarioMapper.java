package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Users.Administracion;
import iku.proyects.supermercado_vega.model.Users.Bodegero;
import iku.proyects.supermercado_vega.model.Users.Cajero;
import iku.proyects.supermercado_vega.model.Users.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;

// convierte una fila de USUARIO en Administracion, Bodegero o Cajero según TIPO_USER
public class UsuarioMapper {

    public Usuario mapear(ResultSet rs) throws SQLException {
        String run = rs.getString("run");
        String fNombre = rs.getString("prim_nom_user");
        String sNombre = rs.getString("seg_nom_user");
        String fApellido = rs.getString("prim_apellido_user");
        String sApellido = rs.getString("seg_apellido_user");
        String fono = rs.getString("fono");
        String password = rs.getString("password");
        int tipo = rs.getInt("tipo_user_id");

        // ids según la tabla TIPO_USER: 2 = Administracion, 3 = Bodegero, 4 = Cajero
        if (tipo == 2) {
            return new Administracion(run, fNombre, sNombre, fApellido, sApellido, fono, password);
        } else if (tipo == 3) {
            return new Bodegero(run, fNombre, sNombre, fApellido, sApellido, fono, password);
        } else if (tipo == 4) {
            return new Cajero(run, fNombre, sNombre, fApellido, sApellido, fono, password);
        }
        throw new SQLException("No se encontro este tipo de usuario: " + tipo);
    }
}