package iku.proyects.supermercado_vega.model.Boletas;

import iku.proyects.supermercado_vega.model.Productos.Producto;

public class DetalleBoleta {
    private Producto producto;
    private int cantidad;
    private double precioUnitario;

    // venta nueva: toma el precio actual del producto
    public DetalleBoleta(Producto producto, int cantidad) {
        this(producto, cantidad, producto.getPrecioVenta());
    }

    // carga desde la base de datos: usa el precio guardado en la boleta
    public DetalleBoleta(Producto producto, int cantidad, double precioUnitario) {
        setProducto(producto);
        setCantidad(cantidad);
        this.precioUnitario = precioUnitario;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El detalle debe tener al menos 1 producto.");
        }
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad del producto debe ser mas que cero");
        }
        this.cantidad = cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public double subtotal() {
        return precioUnitario * cantidad;
    }
}