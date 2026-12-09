package iku.proyects.supermercado_vega.model.proveedor;

import iku.proyects.supermercado_vega.model.Productos.Producto;

import java.util.ArrayList;
import java.util.List;

public class Proveedor {
    private String nombreProveedor;
    private String ciudadDeProveedor;
    private List<Producto> productos = new ArrayList<>();

    public Proveedor(String nombreProveedor, String ciudadDeProveedor, List<Producto> productos) {
        this.nombreProveedor = nombreProveedor;
        this.ciudadDeProveedor = ciudadDeProveedor;
        setProductos(productos);
    }

    public String getNombreProveedor() {
        return nombreProveedor;
    }

    public void setNombreProveedor(String nombreProveedor) {
        this.nombreProveedor = nombreProveedor;
    }

    public String getCiudadDeProveedor() {
        return ciudadDeProveedor;
    }

    public void setCiudadDeProveedor(String ciudadDeProveedor) {
        this.ciudadDeProveedor = ciudadDeProveedor;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public void setProductos(List<Producto> productos) {
        if (productos == null || productos.size() > 4) {
            throw new IllegalArgumentException("Un proveedor puede tener entre 0 y 4 productos.");
        }
        this.productos = productos;
    }

    public void pedirProducto(Producto producto) {
        if (productos.size() >= 4) {
            throw new IllegalArgumentException("Un proveedor no puede tener más de 4 productos.");
        }
        productos.add(producto);
    }


    public void despachoProducto() {
    }

    public void cobrarProductosDespachados() {
    }

    public void listaProductosDespachados() {
    }
}