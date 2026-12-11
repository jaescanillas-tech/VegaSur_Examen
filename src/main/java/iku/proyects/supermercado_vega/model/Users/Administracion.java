package iku.proyects.supermercado_vega.model.Users;


import iku.proyects.supermercado_vega.model.Boletas.Boleta;
import iku.proyects.supermercado_vega.model.Boletas.DetalleBoleta;
import iku.proyects.supermercado_vega.model.Productos.Inventario;
import iku.proyects.supermercado_vega.model.Productos.Producto;
import iku.proyects.supermercado_vega.model.proveedor.Proveedor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Administracion extends Usuario{

    public Administracion(String run, String fNombre, String sNombre, String fApellido, String sApellido, String fono, String password) {
        super(run, fNombre, sNombre, fApellido, sApellido, fono, password);
    }

    @Override
    public String getRol() {
        return "Administracion";
    }

    public double verVentasTotales(List<Boleta> boletas) {
        double total = 0;
        for (Boleta b : boletas) {
            total += b.getTotal();
        }
        return total;
    }

    public double verGanancias(List<Boleta> boletas) {
        double ganancia = 0;
        for (Boleta b : boletas) {
            for (DetalleBoleta d : b.getDetalles()) {
                double neto = d.subtotal() / 1.19;
                double costo = d.getProducto().getPrecioCompra() * d.getCantidad();
                ganancia += neto - costo;
            }
        }
        return ganancia;
    }

    public Map<String, Integer> productosVendidos(List<Boleta> boletas) {
        Map<String, Integer> unidades = new HashMap<>();
        for (Boleta b : boletas) {
            for (DetalleBoleta d : b.getDetalles()) {
                unidades.merge(d.getProducto().getCodigo(), d.getCantidad(), Integer::sum);
            }
        }
        return unidades;
    }

    public void agregarProveedor(List<Proveedor> proveedores, Proveedor nuevo) {
        for (Proveedor p : proveedores) {
            if (p.getNombre().equalsIgnoreCase(nuevo.getNombre())) {
                throw new IllegalArgumentException("Ya existe un proveedor con el nombre " + nuevo.getNombre() + ".");
            }
        }
        proveedores.add(nuevo);
    }

    public List<Producto> verInventario(Inventario inventario) {
        return inventario.listar();
    }

}
