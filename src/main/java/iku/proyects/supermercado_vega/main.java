package iku.proyects.supermercado_vega;

import iku.proyects.supermercado_vega.dao.SQLSupermercadoDAO;
import iku.proyects.supermercado_vega.model.Productos.Inventario;
import iku.proyects.supermercado_vega.model.Productos.NoPerecible;
import iku.proyects.supermercado_vega.model.Productos.Producto;
import iku.proyects.supermercado_vega.model.Users.Administracion;
import iku.proyects.supermercado_vega.model.Users.Cajero;
import iku.proyects.supermercado_vega.model.Users.Usuario;

import java.time.LocalDate;

public class main {
    public static void main(String[] args) {

        Cajero caj = new Cajero("219183844", "Javier", null, "Escanilla", null, "972911972", "prueba123");
        Producto p1 = new NoPerecible("PASCAR001", "Pasta Tallarines", "Carozzi", 2, 1200, 1000, LocalDate.now(), "Carozzi");

        System.out.println(caj.nombreCompleto());
        Inventario inv = new Inventario();
        inv.agregarProductos(p1);
        p1.avanzarEstado();
        p1.isDisponibleVenta();
        caj.registrarCompra(p1, 1);

        System.out.println(caj.generarBoleta());

    }
}
