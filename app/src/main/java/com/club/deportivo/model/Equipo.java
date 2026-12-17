package com.club.deportivo.model;

public class Equipo {
    public long id;
    public String dniDelegado;
    public String nombre;
    public String logotipoUrl;
    public EstadoEquipo estado = EstadoEquipo.ACTIVO;

    // Campos auxiliares para la vista
    public String delegadoNombre;

    public Equipo() { }

    public Equipo(long id, String dniDelegado, String nombre, String logotipoUrl, EstadoEquipo estado) {
        this.id = id;
        this.dniDelegado = dniDelegado;
        this.nombre = nombre;
        this.logotipoUrl = logotipoUrl;
        this.estado = estado;
    }
}
