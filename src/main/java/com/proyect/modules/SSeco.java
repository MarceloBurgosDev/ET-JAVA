package com.proyect.modules;

import java.time.LocalDate;

public class SSeco extends Servicio implements ICalculos {

    // Variables
    private int valorCategoria; // Valor fijo de categoria
    private int cantidad; // Cantidad de veces que se multiplica al valor de la categoria

    private double valorBase; // Nace de valorCategoria x cantidad.

    // Variables locales
    private double total;
    private static final double DESCUENTO = 0.1;
    private static final double RECARGO = 0.2;

    // Constructor
    public SSeco() {}
    public SSeco(String codigo, LocalDate fechaIngreso, ETipoServicio servicio, EModalidad modalidad, EEstado estado, Cliente cliente, int cantidad, int valorCategoria) throws IllegalArgumentException {
        super(codigo, fechaIngreso, servicio, modalidad, estado, cliente);
        setValorCategoria(valorCategoria);
        setCantidad(cantidad);

        setValorBase();
        calculoValorFinal();
    }

    // Getters y Setters
    public int getValorCategoria() { return valorCategoria; }
    public void setValorCategoria(int valorCategoria) {
        if (valorCategoria != 2500 && valorCategoria != 3000 && valorCategoria != 5000 && valorCategoria != 7000) {
            throw new IllegalArgumentException("Debe seleccionar una categoría válida.");
        }
        else {
            this.valorCategoria = valorCategoria;
        }
    }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) {
        if(cantidad == 0 ){
            throw new IllegalArgumentException("Debe ingresar una cantidad válida superior a 0.");
        }
        this.cantidad = cantidad;
    }


    public double getValorBase() { return valorBase; }
    public void setValorBase() {
        this.valorBase = getValorCategoria() * getCantidad();
    }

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



    public double calculoDescuento(double totalParcial) {
        if(totalParcial >= 30000){
            return totalParcial * getDESCUENTO();
        }
        return 0;
    }

    public double calculoRecargo(EModalidad modalidad, double totalParcial) {
        if(modalidad.equals(EModalidad.EXPRESS)){
            return totalParcial * getRECARGO();
        }
        return 0;
    }

   public double calculoValorFinal(double totalParcial,EModalidad modalidad) {
        double desc = calculoDescuento(totalParcial);
        double recargo = calculoRecargo(modalidad, totalParcial);
        return totalParcial - desc + recargo;
    }


}