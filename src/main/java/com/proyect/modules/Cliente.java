package com.proyect.modules;

public class Cliente {
    private String rut;
    private String nombres;
    private String apellidos;
    private String email;
    private String telefono;



    public Cliente(String rut, String nombres, String apellidos, String email, String telefono) {
        setRut(rut);
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
    }

    public Cliente() {
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut != null && !rut.isEmpty() && !rut.contains(" ") && (rut.length() == 9 || rut.length() == 10)) {
            this.rut = rut;
        } else {
            throw new IllegalArgumentException("El rut no debe tener espacios ni estar vacío, y debe tener 9 o 10 caracteres");
        }
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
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
