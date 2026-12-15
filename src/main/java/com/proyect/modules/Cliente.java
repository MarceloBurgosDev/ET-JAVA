package com.proyect.modules;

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
        if (rut != null && !rut.isEmpty() && !rut.contains(" ") && (rut.length() == 9 || rut.length() == 10)) {
            if(rut.contains("-") && !rut.contains(".")){
                this.rut = rut;
            }
            else {throw new IllegalArgumentException("El formato del run es invalido."); }
        } else {
            throw new IllegalArgumentException("El rut no debe tener espacios ni estar vacío, y debe tener 9 o 10 caracteres");
        }
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        if(nombres != null && !nombres.isEmpty()){
            this.nombres = nombres;
        } else {
            throw new IllegalArgumentException("Los nombres no puede estar en blanco.\nIntenta de nuevo.");
        }
    }

    public String getApellidos() { return apellidos; }

    public void setApellidos(String apellidos) {
        if(apellidos!=null && !apellidos.isEmpty()){
            this.apellidos = apellidos;
        }
        else {
            throw new IllegalArgumentException("Los apellidos no pueden estar en blanco.\nIntenta de nuevo.");
        }
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        if(email.contains("@")){
            this.email = email;
        }
        else{
            throw new IllegalArgumentException("El correo ingresado no es valido, por favor ingresa otro");
        }
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if(telefono.length() <= 12 && !telefono.contains(" ")){
            this.telefono = telefono;
        }
        else {
            throw new IllegalArgumentException("El telefono no puede ser mayor a 12 digitos o tener espacios, intenta de nuevo.");
        }
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("");
        sb.append(nombres).append(' ');
        sb.append(apellidos);
        return sb.toString();
    }
}
