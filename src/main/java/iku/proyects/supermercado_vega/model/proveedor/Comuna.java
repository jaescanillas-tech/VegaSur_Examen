package iku.proyects.supermercado_vega.model.proveedor;

public class Comuna {
    private int id;
    private String nombre;
    private Ciudad ciudad;

    public Comuna(String nombre, Ciudad ciudad) {
        setNombre(nombre);
        setCiudad(ciudad);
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
            throw new IllegalArgumentException("El nombre de la comuna no puede quedar vacio y debe ser de maximo 35 caracteres.");
        }
        this.nombre = nombre;
    }

    public Ciudad getCiudad() {
        return ciudad;
    }

    public void setCiudad(Ciudad ciudad) {
        if (ciudad == null) {
            throw new IllegalArgumentException("La comuna debe tener una ciudad.");
        }
        this.ciudad = ciudad;
    }
}
