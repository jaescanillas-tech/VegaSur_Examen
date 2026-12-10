package iku.proyects.supermercado_vega.model.proveedor;

public class Proveedor {
    private int id;
    private String nombre;
    private Comuna comuna;

    public Proveedor(String nombre, Comuna comuna) {
        this.nombre = nombre;
        this.comuna = comuna;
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
        if (nombre == null || nombre.isBlank() || nombre.length() > 25) {
            throw new IllegalArgumentException("El nombre del proveedor no puede quedar vacio y debe ser de maximo 25 caracteres.");
        }
        this.nombre = nombre;
    }

    public Comuna getComuna() {
        return comuna;
    }

    public void setComuna(Comuna comuna) {
        if (comuna == null) {
            throw new IllegalArgumentException("El proveedor debe tener una comuna.");
        }
        this.comuna = comuna;
    }
}