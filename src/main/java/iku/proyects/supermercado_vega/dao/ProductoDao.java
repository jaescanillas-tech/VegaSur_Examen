package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Productos.Producto;

import java.util.List;

public interface ProductoDao {

    // Productos

    List<Producto> obtenerProducto() throws PersistenciaException;

    void ingresarProductos() throws PersistenciaException;

    void actualizarProductos() throws PersistenciaException;

    void eliminarProductos() throws PersistenciaException;



}
