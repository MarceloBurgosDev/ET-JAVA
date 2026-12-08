package com.proyect.modules;

import java.time.LocalDate;

public abstract class Servicio {
    private String codigo;
    private LocalDate fechaIngreso;
    private ETipoServicio servicio;
    private EModalidad modalidad;
    private EEstado estado;

    // Constructor
    public Servicio() {}

    public Servicio(String codigo, LocalDate fechaIngreso, ETipoServicio servicio, EModalidad modalidad, EEstado estado) {
        this.codigo = codigo;
        this.fechaIngreso = fechaIngreso;
        this.servicio = servicio;
        this.modalidad = modalidad;
        this.estado = estado;
    }

    // Getters y Setters
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public ETipoServicio getServicio() { return servicio; }
    public void setServicio(ETipoServicio servicio) { this.servicio = servicio; }

    public EModalidad getModalidad() { return modalidad; }
    public void setModalidad(EModalidad modalidad) { this.modalidad = modalidad; }

    public EEstado getEstado() { return estado; }
    public void setEstado(EEstado estado) { this.estado = estado; }


    // Metodos
    public void cambioEstado(){
        if (getEstado() == EEstado.PENDIENTE){
            setEstado(EEstado.ENTREGADO);
        }
    }
}

