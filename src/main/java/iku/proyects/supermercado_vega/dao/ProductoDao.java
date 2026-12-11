package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Productos.Producto;

import java.util.List;

public interface ProductoDao {

    List<Producto> obtenerProducto() throws PersistenciaException;

    void ingresarProducto(Producto producto) throws PersistenciaException;

    void actualizarProducto(Producto producto) throws PersistenciaException;

    void eliminarProducto(Producto producto) throws PersistenciaException;
}