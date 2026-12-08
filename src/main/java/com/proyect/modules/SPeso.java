package com.proyect.modules;

import java.time.LocalDate;

public class SPeso extends Servicio implements ICalculos{
    private double peso;
    private double valorBase;
    private double descuento;
    private double recargoExpress;

    // Constructores
    public SPeso(){}
    public SPeso(String codigo, LocalDate fechaIngreso, ETipoServicio servicio, EModalidad modalidad, EEstado estado, double peso) {
        super(codigo, fechaIngreso, servicio, modalidad, estado);
        setPeso(peso);
    }

    // Getters y Setters
    public double getPeso() { return peso; }
    public void setPeso(double peso) throws IllegalArgumentException {
        if (peso<= 1){
            this.peso = peso;
        }
        else {
            throw new IllegalArgumentException("El peso no puede ser menor a 1kg");
        }
    }

    public double getValorBase() { return valorBase; }
    public void setValorBase() { this.valorBase = this.peso * 3500; }

    public double getDescuento() { return descuento; }
    public void setDescuento(double descuento) { this.descuento = descuento; }

    public double getRecargoExpress() { return recargoExpress; }
    public void setRecargoExpress(double recargoExpress) { this.recargoExpress = recargoExpress; }

    @Override
    public double calculoDescuento() {
        return 0;
    }

    @Override
    public double calculoRecargo() {
        return 0;
    }

    @Override
    public double calculoValorFinal() {
        return 0;
    }
}
