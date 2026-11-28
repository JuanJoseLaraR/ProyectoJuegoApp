package com.actividad.proyectojuego;

// Calcula la comida, ánimo, energía, higiene y salud de Dexter.

public class Necesidades {
    public double alimentacion = 80, felicidad = 80, energia = 85, higiene = 90, salud = 100;
    private double limitar(double n) { return Math.max(0, Math.min(100, n)); }
    // Suma o resta valores sin salir del rango permitido.
    public void cambiar(double a, double f, double e, double h, double s) {
        alimentacion = limitar(alimentacion + a); felicidad = limitar(felicidad + f);
        energia = limitar(energia + e); higiene = limitar(higiene + h); salud = limitar(salud + s);
    }
    // Cambia las necesidades según el tiempo y el descanso.
    public void transcurrir(double horas, boolean duerme) {
        double malasHoras = Math.max(0, horas - Math.max(0, (alimentacion - 20) / 4));
        cambiar(-4 * horas, -2 * horas, (duerme ? 20 : -3) * horas, -2 * horas, -5 * malasHoras);
    }
    // Devuelve las cinco necesidades para mostrarlas en pantalla.
    public double[] valores() { return new double[]{alimentacion, felicidad, energia, higiene, salud}; }
}
