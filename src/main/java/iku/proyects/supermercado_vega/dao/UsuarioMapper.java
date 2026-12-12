package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Users.Administracion;
import iku.proyects.supermercado_vega.model.Users.Bodegero;
import iku.proyects.supermercado_vega.model.Users.Cajero;
import iku.proyects.supermercado_vega.model.Users.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;

// Convierte una fila de USUARIO según el nombre del tipo, no según su ID.
public class UsuarioMapper {

    public Usuario mapear(ResultSet rs) throws SQLException {
        String run = rs.getString("run");
        String fNombre = rs.getString("prim_nom_user");
        String sNombre = rs.getString("seg_nom_user");
        String fApellido = rs.getString("prim_apellido_user");
        String sApellido = rs.getString("seg_apellido_user");
        String fono = rs.getString("fono");
        String password = rs.getString("password");
        String tipo = rs.getString("tipo_user_nombre");
        if (tipo == null) {
            throw new SQLException("El usuario no tiene un tipo asignado.");
        }

        return switch (tipo.trim().toUpperCase(java.util.Locale.ROOT)) {
            case "ADMIN", "ADMINISTRACION", "ADMINISTRACIÓN" ->
                    new Administracion(run, fNombre, sNombre, fApellido, sApellido, fono, password);
            case "BODEGUERO", "BODEGERO" ->
                    new Bodegero(run, fNombre, sNombre, fApellido, sApellido, fono, password);
            case "CAJERO" ->
                    new Cajero(run, fNombre, sNombre, fApellido, sApellido, fono, password);
            default -> throw new SQLException("No se reconoce el tipo de usuario: " + tipo);
        };
    }
}