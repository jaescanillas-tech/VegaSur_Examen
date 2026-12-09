package iku.proyects.supermercado_vega.model.Users;

import java.util.ArrayList;
import java.util.List;

public class Cajero extends Usuario{
    private String rol;

    public Cajero(String run, String fNombre, String sNombre, String fApellido, String sApellido, String fono, String password, String rol) {
        super(run, fNombre, sNombre, fApellido, sApellido, fono, password);
        this.rol = "Cajero";
    }

    @Override
    public String getRol() {
        return rol;
    }

    @Override
    public void obtenerPermiso() {
        List<Permisos> permisos = new ArrayList<>();
        permisos.add(Permisos.Caja);
        this.setPermisos(permisos);
    }

    public void registrarCompra(){
    }

    public void generarBoleta(){
    }

    public void recibirPago(){
    }

}
