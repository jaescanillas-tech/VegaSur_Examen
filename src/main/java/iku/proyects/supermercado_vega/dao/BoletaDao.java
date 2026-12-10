package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Boletas.Boleta;
import iku.proyects.supermercado_vega.model.Productos.Producto;

import java.util.List;

public interface BoletaDao {

    List<Boleta> obtenerBoleta() throws PersistenciaException;

    void ingresarBoleta() throws PersistenciaException;

    void actualizarBoleta() throws PersistenciaException;

    void eliminarBoleta() throws PersistenciaException;

}
