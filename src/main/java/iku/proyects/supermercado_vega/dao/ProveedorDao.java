package iku.proyects.supermercado_vega.dao;
import iku.proyects.supermercado_vega.model.proveedor.Proveedor;

import java.util.List;

public interface ProveedorDao {

    List<Proveedor> obtenerProveedor() throws PersistenciaException;

    void ingresarProveedor() throws PersistenciaException;

    void actualizarProveedor() throws PersistenciaException;

    void eliminarProveedor() throws PersistenciaException;

}
