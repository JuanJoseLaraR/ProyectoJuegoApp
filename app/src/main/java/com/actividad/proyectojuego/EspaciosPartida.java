package com.actividad.proyectojuego;

// Valida los espacios donde se guardan las partidas.

public final class EspaciosPartida {
    public static final int TOTAL=3;
    private EspaciosPartida() { }
    public static int validar(int espacio) {
        if(espacio<1 || espacio>TOTAL) throw new IllegalArgumentException("Elige un espacio entre 1 y 3.");
        return espacio;
    }
}
