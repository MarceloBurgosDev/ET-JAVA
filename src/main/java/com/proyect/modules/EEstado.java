package com.proyect.modules;

public enum EEstado {
    PENDIENTE(1), ENTREGADO(2);

    private final int id_Estado;
    EEstado(int id_Estado) {
        this.id_Estado = id_Estado;
    }

    public int getId_Estado() {
        return id_Estado;
    }
}
