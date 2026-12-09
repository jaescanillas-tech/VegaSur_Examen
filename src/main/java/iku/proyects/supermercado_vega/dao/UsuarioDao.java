package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Users.Usuario;

import java.util.List;

public interface UsuarioDao {

    List<Usuario> obtenerUsuario() throws PersistenciaException;

    void ingresarUsuario() throws PersistenciaException;

    void actualizarUsuario() throws PersistenciaException;

    void eliminarUsuario() throws PersistenciaException;
}
