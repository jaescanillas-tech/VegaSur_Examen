package iku.proyects.supermercado_vega.model.Productos;

import java.util.ArrayList;
import java.util.List;

public class Inventario {
    private final List<Producto> productos = new ArrayList<>();

    // revisa el límite por tipo y el límite de 4 productos por proveedor
    public void agregarProductos(Producto producto) {
        if (contProdActivos(producto.getTipo()) >= producto.obtenerCapacidadMaxima()) {
            throw new IllegalArgumentException("No hay espacio para más productos del tipo " + producto.getTipo() + ".");
        }
        int porProveedor = 0;
        for (Producto p : productos) {
            if (p.getProveedor().equalsIgnoreCase(producto.getProveedor())) {
                porProveedor++;
            }
        }
        if (porProveedor >= 4) {
            throw new IllegalArgumentException("El proveedor " + producto.getProveedor() + " ya tiene 4 productos.");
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

    public List<Producto> buscarPorCodigo(String codigo) {
        String buscando = codigo.trim().toUpperCase();
        List<Producto> encontrado = new ArrayList<>();
        for (Producto p : productos) {
            if (p.getCodigo().toUpperCase().contains(buscando)) {
                encontrado.add(p);
            }
        }
        return encontrado;
    }

    public List<Producto> buscarPorNombre(String nombre) {
        String buscando = nombre.trim().toLowerCase();
        List<Producto> encontrado = new ArrayList<>();
        for (Producto p : productos) {
            if (p.getNombre().toLowerCase().contains(buscando)) {
                encontrado.add(p);
            }
        }
        return encontrado;
    }

    public List<Producto> buscarPorProveedor(String proveedor) {
        String buscando = proveedor.trim().toLowerCase();
        List<Producto> encontrado = new ArrayList<>();
        for (Producto p : productos) {
            if (p.getProveedor().toLowerCase().contains(buscando)) {
                encontrado.add(p);
            }
        }
        return encontrado;
    }

    public List<Producto> buscarPorMarca(String marca) {
        String buscando = marca.trim().toLowerCase();
        List<Producto> encontrado = new ArrayList<>();
        for (Producto p : productos) {
            if (p.getMarca().toLowerCase().contains(buscando)) {
                encontrado.add(p);
            }
        }
        return encontrado;
    }

    public List<Producto> buscarPorTipo(String tipo) {
        String buscando = tipo.trim().toLowerCase();
        List<Producto> encontrado = new ArrayList<>();
        for (Producto p : productos) {
            if (p.getTipo().toLowerCase().contains(buscando)) {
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
}