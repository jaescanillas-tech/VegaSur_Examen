package iku.proyects.supermercado_vega.model.Productos;


import java.time.LocalDate;
import java.util.List;


public abstract class Producto implements Vendible {
    protected String codigo;
    protected String nombre;
    private String marca;
    protected int stock;
    protected double precioVenta;
    protected double precioCompra;
    protected LocalDate fecha_elab;
    private String proveedor;
    private Estado estado;

    public Producto(String codigo, String nombre, String marca, int stock, double precioVenta, double precioCompra, LocalDate fecha_elab, String proveedor) {
        this.codigo = validarCodigo(codigo);
        setNombre(nombre);
        setMarca(marca);
        setStock(stock);
        setPrecioVenta(precioVenta);
        setPrecioCompra(precioCompra);
        setFecha_elab(fecha_elab);
        setProveedor(proveedor);
        this.estado = Estado.EnBodega;
    }

    public void setProveedor(String proveedor) {
        if (proveedor.isBlank()) {
            throw new IllegalArgumentException("Proveedor inexistente o vacio, favor ingresar proovedor valido.");
        }
        this.proveedor = proveedor;
    }

    private String validarCodigo(String codigo){
        if (codigo == null || !codigo.matches("[A-Z]{3}[A-Z]{3}[0-9]{3}")) {
            throw new IllegalArgumentException("El codigo debe tener el siguiente formato: 'AAABBB123' ");
        }
        return codigo;
    }
    public void setNombre(String nombre) {
        if (nombre.length() > 25 || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede superar los 25 caracteres ni quedar en blanco. ");
        }
        this.nombre = nombre;
    }

    public void setMarca(String marca) {
        if (marca.length() > 25 || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede superar los 25 caracteres ni quedar en blanco. ");
        }
        this.marca = marca;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        this.stock = stock;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public void setPrecioVenta(double precioVenta) {
        if (precioVenta <= 0){
            throw new IllegalArgumentException("El precio de venta no puede ser 0.");
        }
        this.precioVenta = precioVenta;
    }

    public void setPrecioCompra(double precioCompra) {
        if (precioCompra <= 0){
            throw new IllegalArgumentException("El precio de compra no puede ser 0.");
        }
        this.precioCompra = precioCompra;
    }

    public void setFecha_elab(LocalDate fecha_elab) {
        if ( fecha_elab == null || fecha_elab.now().isAfter(LocalDate.now()) ) {
            throw new IllegalArgumentException("La fecha de elaboracion no puede quedar vacia o ser despues de la fecha de hoy. fecha hoy: " + LocalDate.now());
        }
        this.fecha_elab = fecha_elab;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getMarca() {
        return marca;
    }

    public int getStock() {
        return stock;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public double getPrecioCompra() {
        return precioCompra;
    }

    public LocalDate getFecha_elab() {
        return fecha_elab;
    }

    public String getProveedor() {
        return proveedor;
    }

    public Estado getEstado() {
        return estado;
    }

    // metodos

    public abstract String getTipo();
    public abstract int obtenerCapacidadMaxima();

    public void avanzarEstado() {
        if (estado == Estado.EnBodega) {
            this.estado = Estado.EnGondola;
        } else if (estado == Estado.EnGondola) {
            estado = Estado.Agotado;
        } else {
            throw new IllegalArgumentException("El producto esta agotado, no se pudo cambiar el estado.");
        }
    }

    @Override
    public boolean isDisponibleVenta() {
        return estado == Estado.EnGondola && stock > 0;
    }

    public boolean isVencido() {
        return false;
    }
}

