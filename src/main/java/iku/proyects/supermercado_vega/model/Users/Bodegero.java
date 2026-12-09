package iku.proyects.supermercado_vega.model.Users;

import java.util.ArrayList;
import java.util.List;

public class Bodegero extends Usuario {
    private String rol;

    public Bodegero(String run, String fNombre, String sNombre, String fApellido, String sApellido, String fono, String password, String rol) {
        super(run, fNombre, sNombre, fApellido, sApellido, fono, password);
        this.rol = "Bodegero";
    }

    @Override
    public String getRol() {
        return rol;
    }

    @Override
    public void obtenerPermiso() {
        List<Permisos> permisos = new ArrayList<>();
        permisos.add(Permisos.Inventario);
        this.setPermisos(permisos);
    }

    public void recibirInventarioProveedores(){
    }

    public void ordenarInventario() {
    }

    public void manejarInventarioTotalBodega(){
    }
}
