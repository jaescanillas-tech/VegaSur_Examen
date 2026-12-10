package iku.proyects.supermercado_vega.model.proveedor;

public class Ciudad {
    private int id;
    private String nombre;

    public Ciudad(String nombre) {
        setNombre(nombre);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.length() > 35) {
            throw new IllegalArgumentException("El nombre de la ciudad no puede quedar vacio y debe ser de maximo 35 caracteres.");
        }
        this.nombre = nombre;
    }
}
