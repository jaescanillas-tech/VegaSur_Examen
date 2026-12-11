package iku.proyects.supermercado_vega.model.Users;

import iku.proyects.supermercado_vega.model.Boletas.Boleta;
import iku.proyects.supermercado_vega.model.Boletas.DetalleBoleta;
import iku.proyects.supermercado_vega.model.Productos.Inventario;
import iku.proyects.supermercado_vega.model.Productos.Producto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Cajero extends Usuario {

    private List<DetalleBoleta> compra = new ArrayList<>();

    public Cajero(String run, String fNombre, String sNombre, String fApellido, String sApellido, String fono, String password) {
        super(run, fNombre, sNombre, fApellido, sApellido, fono, password);
    }

    @Override
    public String getRol() {
        return "Cajero";
    }

    public List<Producto> buscarProductoCodigo(Inventario inventario, String codigo) {
        List<Producto> productos = inventario.buscarPorCodigo(codigo);
        List<Producto> resultado = new ArrayList<>();
        List<Producto> noDispo = new ArrayList<>();

        if (productos.isEmpty()) {
            throw new IllegalArgumentException("No se han encontrado productos con el codigo: " + codigo);
        }
        for (Producto p : productos) {
            if (p.isDisponibleVenta()) {
                resultado.add(p);
            } else {
                noDispo.add(p);
            }
        }
        inventario.getAvisoNodispo(noDispo);
        return resultado;
    }

    public void registrarCompra(Producto producto, int cantidad) {
        if (!producto.isDisponibleVenta()) {
            throw new IllegalArgumentException("El producto " + producto.getCodigo() + " no está disponible para vender.");
        }
        if (cantidad > producto.getStock()) {
            throw new IllegalArgumentException("Solo hay " + producto.getStock() + " unidades de " + producto.getNombre() + ".");
        }
        compra.add(new DetalleBoleta(producto, cantidad));
    }

    public double calcularTotal() {
        double total = 0;
        for (DetalleBoleta d : compra) {
            total += d.subtotal();
        }
        return total;
    }

    public Boleta generarBoleta() {
        if (compra.isEmpty()) {
            throw new IllegalArgumentException("No se puede generar la boleta, no hay productos en la compra.");
        }
        // el precio de venta incluye IVA: el neto se saca dividiendo por 1.19
        double total = calcularTotal();
        double neto = total / 1.19;

        Boleta boleta = new Boleta(LocalDate.now(), this, neto, total);
        for (DetalleBoleta d : compra) {
            boleta.agregarDetalle(d);
        }

        // limpia la compra para el siguiente cliente
        compra = new ArrayList<>();
        return boleta;
    }
}