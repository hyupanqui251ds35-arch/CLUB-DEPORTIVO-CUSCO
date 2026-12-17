package com.club.deportivo.model;

public class JugadorEquipo {
    public long equipoId;
    public long personaId;
    public int dorsal;
    public String fechaRegistro;

    // Campos auxiliares para la interfaz
    public String jugadorNombre;
    public String jugadorDni;
    public Posicion jugadorPosicion;
    public String jugadorFoto;

    public JugadorEquipo() { }

    public JugadorEquipo(long equipoId, long personaId, int dorsal, String fechaRegistro) {
        this.equipoId = equipoId;
        this.personaId = personaId;
        this.dorsal = dorsal;
        this.fechaRegistro = fechaRegistro;
    }
}
