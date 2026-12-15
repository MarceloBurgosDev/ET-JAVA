package com.proyect.modules;

import com.proyect.dao.DAO;

import java.time.LocalDate;
import java.util.List;

public abstract class Servicio {
    private String codigo;
    private LocalDate fechaIngreso;
    private ETipoServicio servicio;
    private EModalidad modalidad;
    private EEstado estado;
    private Cliente cliente;
    // Constructor
    public Servicio() {}

    public Servicio(String codigo, LocalDate fechaIngreso, ETipoServicio servicio, EModalidad modalidad, EEstado estado, Cliente cliente) throws IllegalAccessException {
        setCodigo(codigo);
        this.fechaIngreso = fechaIngreso;
        setServicio(servicio);
        setModalidad(modalidad);
        this.estado = estado;
        setCliente(cliente);
    }

    // Getters y Setters
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) throws IllegalAccessException {
        if(!codigo.isEmpty() && codigo != null){
            this.codigo = codigo;
        }
        else {
            throw new IllegalAccessException("El codigo no puede ser nulo o vacio, ingresa un codigo.");
        }
    }

    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public ETipoServicio getServicio() { return servicio; }
    public void setServicio(ETipoServicio servicio) {
        if(servicio == ETipoServicio.PESO || servicio == ETipoServicio.SECO){
            this.servicio = servicio;
        }
        else {
            throw new IllegalArgumentException("Debes seleccionar un tipo de servicio para poder crear el servicio.");
        }
    }



    public EModalidad getModalidad() { return modalidad; }
    public void setModalidad(EModalidad modalidad) {
        if(modalidad == EModalidad.NORMAL || modalidad == EModalidad.EXPRESS ){
            this.modalidad = modalidad;
        }
        else {
            throw new IllegalArgumentException("Debes seleccionar una modalidad para poder registrar un servicio.\nIntenta de nuevo.");
        }
    }

    public EEstado getEstado() { return estado; }
    public void setEstado(EEstado estado) { this.estado = estado; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) throws IllegalArgumentException {
        if (cliente != null){
            this.cliente = cliente;
        }
        else{
            throw new IllegalArgumentException("ERROR: Se le debe asignar un cliente para poder registrar un servicio, por favor intenta de nuevo.");
        }
    }

    public String getNombreCliente() {
        return cliente.getNombres() + " " + cliente.getApellidos();
    }
    public abstract double getTotal();
    public abstract double getValorBase();

    // Metodos
    public void cambioEstado(){
        if (getEstado() == EEstado.PENDIENTE){
            setEstado(EEstado.ENTREGADO);
        }
        else {
            throw new IllegalArgumentException("El servicio ya se encuentra Entregado.");
        }
    }
    public boolean confirmEliminar(){
        if(getEstado() != EEstado.ENTREGADO){
            return true;
        }
        return false;
    }


}

