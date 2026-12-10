package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Productos.Producto;

import java.util.List;

public class SQLSupermercadoDAO {
    private static final String SELECT_PRODUCTO = "SELECT * FROM PRODUCTO";

    public List<Producto> obtenerProducto() throws PersistenciaException {


        return List.of();
    }
}
