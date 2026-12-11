package iku.proyects.supermercado_vega.dao;

import iku.proyects.supermercado_vega.model.Boletas.Boleta;

import java.util.List;

public interface BoletaDao {

    List<Boleta> obtenerBoleta() throws PersistenciaException;

    void ingresarBoleta(Boleta boleta) throws PersistenciaException;
}