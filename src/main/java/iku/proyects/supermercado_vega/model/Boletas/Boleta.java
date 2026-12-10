package iku.proyects.supermercado_vega.model.Boletas;

import iku.proyects.supermercado_vega.model.Users.Cajero;
import iku.proyects.supermercado_vega.model.Users.Usuario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Boleta {
    private int id;
    private String nombreEmpresa;
    private LocalDate date_Boleta;
    private String rutEmpresa;
    private Usuario usuarioCaja;
    private double monto_neto;
    private double iva;
    private double total;
    private List<DetalleBoleta> detalles = new ArrayList<>();

    public Boleta(LocalDate date_Boleta, Usuario usuarioCaja, double monto_neto, double total) {
        this.date_Boleta = date_Boleta;
        this.usuarioCaja = usuarioCaja;
        this.monto_neto = monto_neto;
        this.total = total;

        this.nombreEmpresa = "Super Vega";
        this.rutEmpresa = "76.543.210-3";
        this.iva = 0.19;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public LocalDate getDate_Boleta() {
        return date_Boleta;
    }

    private void setDate_Boleta(LocalDate date_Boleta) {
        this.date_Boleta = date_Boleta;
    }

    public String getRutEmpresa() {
        return rutEmpresa;
    }

    public void setRutEmpresa(String rutEmpresa) {
        this.rutEmpresa = rutEmpresa;
    }

    public Usuario getUsuarioCaja() {
        return usuarioCaja;
    }

    public void setUsuarioCaja(Usuario usuarioCaja) {
        if ( usuarioCaja == null) {
            throw new IllegalArgumentException("Usuario invalido, favor ingresar bien un usuario para la boleta.");
        }
        this.usuarioCaja = usuarioCaja;
    }

    public double getMonto_neto() {
        return monto_neto;
    }

    public void setMonto_neto(double monto_neto) {
        this.monto_neto = monto_neto;
    }

    public double getIva() {
        return iva;
    }

    public void setIva(double iva) {
        this.iva = iva;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public void agregarDetalle(DetalleBoleta detalle) {
        detalles.add(detalle);
    }

}
