package iku.proyects.supermercado_vega.model.Productos;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Inventario {
    private List<Producto> productos = new ArrayList<>();

    public void agregarProductos(Producto producto){
        if (contProdActivos(producto.getTipo()) >= producto.obtenerCapacidadMaxima() ) {
            throw new IllegalArgumentException("No hay espacio para mas productos sel siguiente tipo: " + producto.getTipo());
        }
        productos.add(producto);
    }

    public int contProdActivos(String tipo) {
        int activos = 0;
        for (Producto p : productos) {
            if (p.getTipo().equals(tipo) && p.getEstado() != Estado.Agotado) {
                activos++;
            }
        }
        return activos;
    }

    public List<Producto> buscarPorCodigo (String codigo) {
        List<Producto> encontrado = new ArrayList<>();

        for (Producto p : productos) {
            String parte1 = p.getCodigo().substring(0, 3);
            if (parte1.equalsIgnoreCase(codigo)) {
                encontrado.add(p);
            }
        }
        for (Producto p : productos) {
            String parte2 = p.getCodigo().substring(3, 6);
            if (parte2.equalsIgnoreCase(codigo)) {
                encontrado.add(p);
            }
        }
        for (Producto p : productos) {
            String parte3 = p.getCodigo().substring(6, 9);
            if (parte3.equalsIgnoreCase(codigo)) {
                encontrado.add(p);
            }
        }
        return encontrado;
    }

    public List<Producto> buscarPorNombre(String nombre){
        List<Producto> encontrado = new ArrayList<>();

        String buscando = nombre.trim().toLowerCase();
        for (Producto p : productos) {
            if (p.getNombre().toLowerCase().contains(buscando)) {
                encontrado.add(p);
            }
        }
        return encontrado;
    }

    public List<Producto> buscarPorProveedor(String proveedor){
        List<Producto> encontrado = new ArrayList<>();

        String buscando = proveedor.trim().toLowerCase();
        for (Producto p : productos) {
            if (p.getProveedor().toLowerCase().contains(proveedor)) {
                encontrado.add(p);
            }
        }
        return encontrado;
    }

    public List<Producto> buscarPorMarca(String marca){
        List<Producto> encontrado = new ArrayList<>();

        String buscando = marca.trim().toLowerCase();
        for (Producto p : productos) {
            if (p.getMarca().toLowerCase().contains(marca)) {
                encontrado.add(p);
            }
        }
        return encontrado;
    }

    public List<Producto> getAvisoNodispo(List<Producto> noDispo) {
        return noDispo;
    }


    public List<Producto> listar() {
        return new ArrayList<>(productos);
    }

    public void agregarProducto(Producto producto) {
        if(contProdActivos(producto.getTipo()) >= producto.obtenerCapacidadMaxima()) {
            throw new IllegalArgumentException("No hay espacio para más productos de tipo " + producto.getTipo() );
        }
        int prov = 0;

        for (Producto p : productos) {
            if (p.getProveedor().equalsIgnoreCase(producto.getProveedor()) ) {
                prov++;
            }
        }
        if ( prov >= 4) {
            throw new IllegalArgumentException("El proveedor " + producto.getProveedor() + " ya tiene 4 productos.");
        }

        productos.add(producto);

    }

}
