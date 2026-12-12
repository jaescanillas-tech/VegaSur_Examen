package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.proveedor.Comuna;

import java.util.List;

public interface ComunaDao {

    List<Comuna> obtenerComunas() throws PersistenciaException;
}