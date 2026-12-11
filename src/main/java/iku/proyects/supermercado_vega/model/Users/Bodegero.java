package iku.proyects.supermercado_vega.model.Users;

import iku.proyects.supermercado_vega.model.Productos.Estado;
import iku.proyects.supermercado_vega.model.Productos.Inventario;
import iku.proyects.supermercado_vega.model.Productos.Producto;

import java.util.ArrayList;
import java.util.List;

public class Bodegero extends Usuario {

    public Bodegero(String run, String fNombre, String sNombre, String fApellido, String sApellido, String fono, String password) {
        super(run, fNombre, sNombre, fApellido, sApellido, fono, password);
    }

    @Override
    public String getRol() {
        return "Bodegero";
    }

    public void recibirInventarioProveedores(Inventario inventario, Producto producto) {
        inventario.agregarProductos(producto);
    }

    public void ponerEnGondola(Producto producto) {
        if (producto.getEstado() != Estado.EnBodega) {
            throw new IllegalArgumentException("Solo se puede pasar a góndola un producto que está en bodega.");
        }
        if (producto.isVencido()) {
            throw new IllegalArgumentException("No se puede pasar a gongola un producto vencido.");
        }
        producto.avanzarEstado();
    }

    public void marcarAgotado(Producto producto) {
        if (producto.getEstado() != Estado.EnGondola) {
            throw new IllegalArgumentException("Solo se puede marcar como agotado un producto que está en góndola.");
        }
        producto.avanzarEstado();
    }

    public List<Producto> manejarInventarioTotalBodega(Inventario inventario) {
        List<Producto> enBodega = new ArrayList<>();
        for (Producto p : inventario.listar()) {
            if (p.getEstado() == Estado.EnBodega) {
                enBodega.add(p);
            }
        }
        return enBodega;
    }

}
