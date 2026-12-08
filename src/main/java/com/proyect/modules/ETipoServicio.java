package com.proyect.modules;

public enum ETipoServicio {
    PESO(1), SECO(2);
    private final int id_Tipo;

    ETipoServicio(int id_Tipo) {
        this.id_Tipo = id_Tipo;
    }

    public int getId_Tipo() {
        return id_Tipo;
    }
}
