package com.actividad.proyectojuego;

// Guarda el nombre, las necesidades y el estado de Dexter.

public class Personaje {
    public String nombre = "Dexter";
    public final Necesidades necesidades = new Necesidades();
    public String estado(boolean dormido) {
        if (dormido) return "Dormido";
        if (necesidades.salud < 40) return "Enfermo";
        if (necesidades.felicidad < 35 || necesidades.alimentacion < 25 || necesidades.energia < 20) return "Triste";
        if (necesidades.felicidad >= 75 && necesidades.alimentacion >= 60) return "Feliz";
        return "Normal";
    }
}
