package iku.proyects.supermercado_vega.model.Productos;

import java.time.LocalDate;

public class NoPerecible extends Producto{

    public NoPerecible(String codigo, String nombre, String marca, int stock, double precioVenta, double precioCompra, LocalDate fecha_elab, String proveedor) {
        super(codigo, nombre, marca, stock, precioVenta, precioCompra, fecha_elab, proveedor);
    }

    @Override
    public String getTipo() {
        return "No Perecible";
    }

    @Override
    public int obtenerCapacidadMaxima() {
        return 20;
    }

    @Override
    public double calcularPrecioFinal() {
        return 0;
    }

}
