package iku.proyects.supermercado_vega.model.Users;

import iku.proyects.supermercado_vega.model.Boletas.Boleta;
import iku.proyects.supermercado_vega.model.Boletas.DetalleBoleta;
import iku.proyects.supermercado_vega.model.Productos.Inventario;
import iku.proyects.supermercado_vega.model.Productos.Producto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Cajero extends Usuario{

    private List<DetalleBoleta> compra = new ArrayList<>();

    public Cajero(String run, String fNombre, String sNombre, String fApellido, String sApellido, String fono, String password) {
        super(run, fNombre, sNombre, fApellido, sApellido, fono, password);
    }

    @Override
    public String getRol() {
        return "Cajero";
    }

    public List<Producto> buscarProductoCodigo(Inventario inventario, String codigo){
        List<Producto> productos = inventario.buscarPorCodigo(codigo);
        List<Producto> resultado = new ArrayList<>();
        List<Producto> noDispo = new ArrayList<>();

        if (productos.isEmpty()) {
            throw new IllegalArgumentException("No se han encontrado productos con el codigo: "+codigo);
        }
        for (Producto p : productos){
            if (p.isDisponibleVenta()) {
                resultado.add(p);
            }else {
                noDispo.add(p);
            }
        }
        inventario.getAvisoNodispo(noDispo);
        return resultado;
    }

    public void registrarCompra(Producto producto, int cantidad){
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
        for (DetalleBoleta d : compra){
            total += d.subtotal();
        }
        return total;
    }

    public Boleta generarBoleta() {
        Boleta b = null;
        double iva = b.getIva();
        if (compra.isEmpty()) {
            throw new IllegalArgumentException("No se puede generar la boleta, no hay productos en la compra.");
        }
        double total = calcularTotal();
        double total_Iva = total * iva;

        Boleta boleta = new Boleta(LocalDate.now(), this, total, total_Iva);

        return boleta;
    }
}
