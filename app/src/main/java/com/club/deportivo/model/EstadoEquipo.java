package com.club.deportivo.model;

import com.club.deportivo.R;

public enum EstadoEquipo {
    ACTIVO(R.string.estado_activo),
    INACTIVO(R.string.estado_inactivo);

    public final int etiqueta;

    EstadoEquipo(int etiqueta) {
        this.etiqueta = etiqueta;
    }

    public static EstadoEquipo desdeBd(String s) {
        if (s == null) return ACTIVO;
        try {
            return valueOf(s.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ACTIVO;
        }
    }
}
