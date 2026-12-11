package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Users.Usuario;

import java.util.List;

public interface UsuarioDao {

    List<Usuario> obtenerUsuario() throws PersistenciaException;

    Usuario obtenerUsuarioPorRun(String run) throws PersistenciaException;

    void ingresarUsuario(Usuario usuario) throws PersistenciaException;

    void actualizarUsuario(Usuario usuario) throws PersistenciaException;

    void eliminarUsuario(Usuario usuario) throws PersistenciaException;
}