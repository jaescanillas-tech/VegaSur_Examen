package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.proveedor.Proveedor;

import java.util.List;

public interface ProveedorDao {

    List<Proveedor> obtenerProveedor() throws PersistenciaException;

    void ingresarProveedor(Proveedor proveedor) throws PersistenciaException;

    void actualizarProveedor(Proveedor proveedor) throws PersistenciaException;

    void eliminarProveedor(Proveedor proveedor) throws PersistenciaException;
}