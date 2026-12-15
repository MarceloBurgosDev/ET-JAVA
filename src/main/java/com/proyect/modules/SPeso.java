package com.proyect.modules;

import java.time.LocalDate;

public class SPeso extends Servicio implements ICalculos{
    private double peso;
    private double valorBase;
    private double descuento;
    private double recargoExpress;

    // Variables locales
    private double total;
    private static final double DESCUENTO = 0.1;
    private static final double RECARGO = 0.2;

    // Constructores
    public SPeso(){}
    public SPeso(String codigo, LocalDate fechaIngreso, ETipoServicio servicio, EModalidad modalidad,
                 EEstado estado, Cliente cliente, double peso) throws IllegalAccessException {
        super(codigo, fechaIngreso, servicio, modalidad, estado, cliente);
        setPeso(peso);
        setValorBase();
        calculoValorFinal();
    }

    // Getters y Setters
    public double getPeso() { return peso; }
    public void setPeso(double peso) throws IllegalArgumentException {
        if (peso>= 1){
            this.peso = peso;
        }
        else {
            throw new IllegalArgumentException("El peso no puede ser menor a 1kg");
        }
    }

    public double getValorBase() { return valorBase; }
    public void setValorBase() { this.valorBase = getPeso() * 3500; }

    public double getDescuento() { return descuento; }
    public void setDescuento(double descuento) { this.descuento = descuento; }

    public double getRecargoExpress() { return recargoExpress; }
    public void setRecargoExpress(double recargoExpress) { this.recargoExpress = recargoExpress; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getDESCUENTO() { return DESCUENTO; }
    public double getRECARGO() { return RECARGO; }

    // Metodos de Interfaz
    @Override
    public double calculoDescuento() {
        if(getValorBase() >= 30000){
            return getValorBase() * getDESCUENTO();
        }
        return 0;
    }

    @Override
    public double calculoRecargo() {
        if(getModalidad().equals(EModalidad.EXPRESS)){
            return getValorBase() * getRECARGO();
        }
        return 0;
    }

    @Override
    public void calculoValorFinal() {
        double desc = calculoDescuento();
        double recargo = calculoRecargo();
       setTotal(getValorBase() - desc + recargo);
    }

    public double calculoRecargo(EModalidad modalidad, double totalParcial) {
        if(modalidad.equals(EModalidad.EXPRESS)){
            return totalParcial * getRECARGO();
        }
        return 0;
    }

    public double calculoDescuento(double totalParcial) {
        if(totalParcial >= 30000){
            return totalParcial * getDESCUENTO();
        }
        return 0;
    }



    public double calculoValorFinal(double totalParcial, EModalidad modalidad) {
        double desc = calculoDescuento(totalParcial);
        double recargo = calculoRecargo(modalidad, totalParcial);
        return totalParcial - desc + recargo;
    }
}
