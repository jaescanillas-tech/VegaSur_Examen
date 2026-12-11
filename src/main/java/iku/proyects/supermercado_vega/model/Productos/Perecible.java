package iku.proyects.supermercado_vega.model.Productos;

import java.time.LocalDate;
import java.util.List;

public class Perecible extends Producto {
    private LocalDate fechaVencimiento;

    public Perecible(String codigo, String nombre, String marca, int stock, double precioVenta, double precioCompra, LocalDate fecha_elab, String proveedor, LocalDate fechaVencimiento) {
        super(codigo, nombre, marca, stock, precioVenta, precioCompra, fecha_elab, proveedor);
        setFechaVencimiento(fechaVencimiento);
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        if (LocalDate.now().isAfter(fechaVencimiento) || LocalDate.now().isEqual(fechaVencimiento)){
            throw new IllegalArgumentException("El producto ya esta por vencer o ya vencio, no se puede ingresar.");
        }
        this.fechaVencimiento = fechaVencimiento;
    }

    @Override
    public String getTipo() {
        return "Perecible";
    }

    @Override
    public int obtenerCapacidadMaxima() {
        return 20;
    }

    @Override
    public boolean isVencido() {
        return LocalDate.now().isAfter(fechaVencimiento);
    }
}
