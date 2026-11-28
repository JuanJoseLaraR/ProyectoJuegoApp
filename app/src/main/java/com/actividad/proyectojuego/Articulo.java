package com.actividad.proyectojuego;

// Define el nombre, precio, tipo y efecto de un objeto de la tienda.

public final class Articulo {
    public enum Tipo { ALIMENTO, CUIDADO, INGREDIENTE, DECORACION }
    public enum Lugar {
        PARED("Pared",false), MESA("Mesa de trabajo",false), SUELO("Suelo",false),
        // Espacios que sólo existen en el dormitorio (zona 0).
        TECHO("Techo del dormitorio",true), REPISA("Repisa del dormitorio",true), ALFOMBRA("Alfombra del dormitorio",true);
        public final String nombre;
        public final boolean soloDormitorio;
        Lugar(String nombre,boolean soloDormitorio) { this.nombre = nombre; this.soloDormitorio = soloDormitorio; }
        /** Si este espacio existe en la zona indicada (0 es el dormitorio). */
        public boolean cabeEn(int zona) { return !soloDormitorio || zona==0; }
    }
    public final String id, nombre, descripcion;
    public final Tipo tipo;
    public final int precio, nivel;
    public final Lugar lugar;
    Articulo(String id, String nombre, String descripcion, Tipo tipo, int precio, int nivel, Lugar lugar) {
        this.id=id; this.nombre=nombre; this.descripcion=descripcion; this.tipo=tipo;
        this.precio=precio; this.nivel=nivel; this.lugar=lugar;
    }
    public boolean decoracion() { return tipo==Tipo.DECORACION; }
}
