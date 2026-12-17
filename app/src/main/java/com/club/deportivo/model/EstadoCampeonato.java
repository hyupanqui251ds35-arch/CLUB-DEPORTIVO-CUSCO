package com.club.deportivo.model;

import com.club.deportivo.R;

public enum EstadoCampeonato {
    ABIERTO(R.string.estado_abierto),
    EN_CURSO(R.string.estado_en_curso),
    FINALIZADO(R.string.estado_finalizado);

    public final int etiqueta;

    EstadoCampeonato(int etiqueta) {
        this.etiqueta = etiqueta;
    }

    public static EstadoCampeonato desdeBd(String s) {
        if (s == null) return ABIERTO;
        try {
            return valueOf(s.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ABIERTO;
        }
    }
}
