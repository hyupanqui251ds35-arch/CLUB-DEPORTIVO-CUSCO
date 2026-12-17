package com.club.deportivo.model;

public class Campeonato {
    public long id;
    public String denominacion;
    public String temporada;
    public int anio;
    public String fechaInicio;
    public String fechaFin;
    public int puntosVictoria = 3;
    public int puntosEmpate = 1;
    public EstadoCampeonato estado = EstadoCampeonato.ABIERTO;

    // Campo auxiliar para la vista
    public int totalEquiposInscritos;

    public Campeonato() { }

    public String tituloCompleto() {
        if (temporada != null && !temporada.isEmpty()) {
            return denominacion + " - " + temporada + " (" + anio + ")";
        }
        return denominacion + " (" + anio + ")";
    }
}
