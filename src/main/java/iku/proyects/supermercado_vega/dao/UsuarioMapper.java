package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Users.Administracion;
import iku.proyects.supermercado_vega.model.Users.Bodegero;
import iku.proyects.supermercado_vega.model.Users.Cajero;
import iku.proyects.supermercado_vega.model.Users.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioMapper {

    public Usuario mapear(ResultSet rs) throws SQLException{
        String run = rs.getString("run");
        String fNombre = rs.getString("prim_nom_user");
        String sNombre = rs.getString("seg_nom_user");
        String fApellido = rs.getString("prim_apellido_user");
        String sApellido = rs.getString("seg_apellido_user");
        String fono = rs.getString("fono");
        String password = rs.getString("password");
        int tipoUsuario = rs.getInt("tipo_user_id");

        Usuario usuario;

        if (tipoUsuario == 1) {
            usuario = new Administracion(run, fNombre,sNombre,fApellido,sApellido,fono,password,tipoUsuario);
        } else if(tipoUsuario == 2){
            usuario = new Bodegero(run, fNombre,sNombre,fApellido,sApellido,fono,password,tipoUsuario);
        }else if(tipoUsuario == 3){
            usuario = new Cajero(run, fNombre,sNombre,fApellido,sApellido,fono,password);
        } else {
            throw new SQLException("No se encontro este tipo de usuario: " + tipoUsuario);
        }
        return usuario;
    }

}
