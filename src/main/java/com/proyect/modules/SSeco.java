package com.proyect.modules;

import java.time.LocalDate;

public class SSeco extends Servicio implements ICalculos {

    // Variables
    private int valorCategoria;
    private int cantidad;
    private double valorBase;

    // Variables locales
    private double total;
    private static final double DESCUENTO = 0.1;
    private static final double RECARGO = 0.2;

    // Constructor
    public SSeco(String codigo, LocalDate fechaIngreso, ETipoServicio servicio, EModalidad modalidad, EEstado estado, int valorCategoria, int cantidad, int valorBase) {
        super(codigo, fechaIngreso, servicio, modalidad, estado);
        this.valorCategoria = valorCategoria;
        this.cantidad = cantidad;
        this.valorBase = valorBase;
    }

    // Getters y Setters
    public int getValorCategoria() { return valorCategoria; }
    public void setValorCategoria(int valorCategoria) { this.valorCategoria = valorCategoria; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getValorBase() { return valorBase; }
    public void setValorBase(double valorBase) { this.valorBase = valorBase; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getDESCUENTO() { return DESCUENTO; }
    public double getRECARGO() { return RECARGO; }

    // Metodos de Interfaz
    @Override
    public double calculoDescuento() {
        if(getValorBase() >= 30000){
            return getValorBase() * DESCUENTO;
        }
       return 0;
    }

    @Override
    public double calculoRecargo() {
        if(getModalidad().equals(EModalidad.EXPRESS)){
            return getValorBase() * RECARGO;
        }
        return 0;
    }

    @Override
    public void calculoValorFinal() {
        double desc = calculoDescuento();
        double recargo = calculoRecargo();
        setTotal(getValorBase() - desc + recargo);
    }
}