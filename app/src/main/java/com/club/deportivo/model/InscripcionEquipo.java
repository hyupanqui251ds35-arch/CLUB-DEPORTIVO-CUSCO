package com.club.deportivo.model;

public class InscripcionEquipo {
    public long campeonatoId;
    public long equipoId;
    public String fechaInscripcion;
    public long registradoPor;

    // Campos auxiliares para mostrar en la interfaz
    public String campeonatoNombre;
    public String equipoNombre;
    public String registradoPorEmail;
    public String delegadoNombre;

    public InscripcionEquipo() { }

    public InscripcionEquipo(long campeonatoId, long equipoId, String fechaInscripcion, long registradoPor) {
        this.campeonatoId = campeonatoId;
        this.equipoId = equipoId;
        this.fechaInscripcion = fechaInscripcion;
        this.registradoPor = registradoPor;
    }
}
