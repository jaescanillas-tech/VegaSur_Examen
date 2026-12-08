package iku.proyects.supermercado_vega.model.Users;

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
    }

    public void registrarCompra(){
    }

    public void generarBoleta(){
    }

    public void recibirPago(){
    }

}
