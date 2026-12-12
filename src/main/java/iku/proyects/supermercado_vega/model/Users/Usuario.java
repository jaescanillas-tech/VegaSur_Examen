package iku.proyects.supermercado_vega.model.Users;

import java.util.List;

public abstract class Usuario {
    protected String run;
    protected String fNombre;
    protected String sNombre;
    protected String fApellido;
    protected String sApellido;
    protected String fono;
    protected String password;

    public Usuario(String run, String fNombre, String sNombre, String fApellido, String sApellido, String fono, String password) {
        setRun(run);
        setfNombre(fNombre);
        if (sNombre != null) {
            setsNombre(sNombre);
        }
        setfApellido(fApellido);
        if (sApellido != null) {
            setsApellido(sApellido);
        }
        setFono(fono);
        setPassword(password);
    }

    // getters y setters

    public void setPassword(String password) {
        if (password.length() < 8 || password.isBlank()){
            throw new IllegalArgumentException("La contraseña debe ser de min 8 caracteres.");
        }
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public String getRun() {
        return run;
    }

    public void setRun(String run) {
        if (run.length() != 9) {
            throw new IllegalArgumentException("El run debe ser integrando solo numeros y con digito verificador (Digitos o K).");
        }
        this.run = run;
    }

    public String getfNombre() {
        return fNombre;
    }

    public void setfNombre(String fNombre) {
        if (fNombre.length() > 20 || fNombre.isBlank()) {
            throw new IllegalArgumentException("Tu nombre solo debe contener letras, sin simbolos ni numeros.");
        }
        this.fNombre = fNombre;
    }

    public String getsNombre() {
        return sNombre;
    }

    public void setsNombre(String sNombre) {
        if (sNombre == null || sNombre.isBlank()) {
            this.sNombre = null;
            return;
        }
        if (sNombre.length() > 20) {
            throw new IllegalArgumentException("El segundo nombre no puede superar 20 caracteres.");
        }
        this.sNombre = sNombre;
    }

    public String getfApellido() {
        return fApellido;
    }

    public void setfApellido(String fApellido) {
        if (fApellido.length() >= 20 || fApellido.isBlank()){
        throw new IllegalArgumentException("Tu apellido solo debe contener letras, sin simbolos ni numeros.");
        }
        this.fApellido = fApellido;
    }

    public String getsApellido() {
        return sApellido;
    }

    public void setsApellido(String sApellido) {
        if (sApellido == null || sApellido.isBlank()) {
            this.sApellido = null;
            return;
        }
        if (sApellido.length() > 20) {
            throw new IllegalArgumentException("El segundo apellido no puede superar 20 caracteres.");
        }
        this.sApellido = sApellido;
    }

    public String getFono() {
        return this.fono;
    }

    public void setFono(String fono) {
        if (fono.length() < 9 || fono.length() > 9 || fono.isBlank()) {
            throw new IllegalArgumentException("El fono tiene que ser de 9 digitos");
        }
        this.fono = fono;
    }

    // metodos

    public String nombreCompleto() {
        String nomCompleto = fNombre;
        if (sNombre != null ) {
            nomCompleto += " " + sNombre;
        }
        nomCompleto += " " + fApellido;
        if (sApellido != null) {
            nomCompleto += " " + sApellido;
        }
        return nomCompleto;
    }


    public abstract String getRol();

    public boolean verificarContrasena(String intento){
        return this.password.equals(intento);
    }
}
