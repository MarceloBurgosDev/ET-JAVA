package com.proyect.modules;

import javafx.scene.control.Alert;

public class Cliente {
    private String rut;
    private String nombres;
    private String apellidos;
    private String email;
    private String telefono;

    public Cliente(String rut, String nombres, String apellidos, String email, String telefono) {
        setRut(rut);
        setNombres(nombres);
        setApellidos(apellidos);
        setEmail(email);
        setTelefono(telefono);
    }

    public Cliente() {}

    public String getRut() {
        return rut;
    }
    public void setRut(String rut) {
        if (rut == null || !rut.matches("[0-9]{7,8}-[0-9kK]")) {
            throw new IllegalArgumentException("El formato del RUT es inválido. Ejemplo: 9999999-9 o 7584158-K");
        }
        this.rut = rut.toUpperCase();
    }

    public String getNombres() {
        return nombres;
    }
    public void setNombres(String nombres) {
        if (nombres == null || nombres.isBlank()) {
            throw new IllegalArgumentException("Los nombres no pueden estar en blanco.\nIntenta de nuevo.");
        }
        else if(!nombres.trim().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")){
            throw new IllegalArgumentException("Los nombres no pueden contener numeros.\nIntenta de nuevo.");
        }
        this.nombres = nombres.trim();
    }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) {
        if (apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException("Los apellidos no pueden estar en blanco.\nIntenta de nuevo.");
        }
        else if(!apellidos.trim().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")){
            throw new IllegalArgumentException("Los apellidos solo pueden tener letras, no se admiten numeros ni simbolos.\nIntenta de nuevo.");
        }
        this.apellidos = apellidos.trim();
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        if (email == null || !email.matches("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z]{2,}")) {
            throw new IllegalArgumentException("El email es inválido. Ejemplo: nombre@correo.cl");
        }
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }
    public void setTelefono(String telefono) {
        if (!telefono.matches("\\+569[0-9]{8}") && (telefono.length() != 12)) {
            throw new IllegalArgumentException("El teléfono solo debe contener números con un total de 12 caracteres.");
        }
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("");
        sb.append(nombres).append(' ');
        sb.append(apellidos);
        return sb.toString();
    }
}
