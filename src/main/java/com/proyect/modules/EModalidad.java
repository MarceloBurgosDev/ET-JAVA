package com.proyect.modules;

public enum EModalidad {
    NORMAL(1), EXPRESS(2);
    private final int id_Modalidad;

    EModalidad(int id_Modalidad) {
        this.id_Modalidad = id_Modalidad;
    }

    public int getId_Modalidad() {
        return id_Modalidad;
    }
}
