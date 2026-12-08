package iku.proyects.supermercado_vega.model.Users;


import java.util.ArrayList;
import java.util.List;

public class Administracion extends Usuario{
    private String rol;

    public Administracion(String run, String fNombre, String sNombre, String fApellido, String sApellido, String fono, String password) {
        super(run, fNombre, sNombre, fApellido, sApellido, fono, password);
        this.rol = "Administracion";
    }
    @Override
    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }


    @Override
    public void obtenerPermiso() {
        List<Permisos> permisos = new ArrayList<>();
        permisos.add(Permisos.Inventario);
        permisos.add(Permisos.SistemaUsuarios);
        permisos.add(Permisos.VerProveedores);
        permisos.add(Permisos.VerVentas);

        this.setPermisos(permisos);
    }

}
