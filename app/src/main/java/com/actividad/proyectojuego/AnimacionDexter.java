package com.actividad.proyectojuego;

// Elige el cuadro de animación según el estado de Dexter.

/** Selecciona los fotogramas de la hoja de cuatro columnas y dos filas. */
public final class AnimacionDexter {
    public static final long DURACION_SALUDO = 1600;
    private static final int[] SALUDO = {4,5,6,5,6,5,7,0};
    private AnimacionDexter() { }
    public static boolean puedeSaludar(String estado) {
        return !"Dormido".equals(estado);
    }
    public static int cuadro(String estado,long tiempo,long inicioSaludo) {
        if("Dormido".equals(estado)) return 2;
        long saludo=tiempo-inicioSaludo;
        if(puedeSaludar(estado) && inicioSaludo>=0 && saludo>=0 && saludo<DURACION_SALUDO)
            return SALUDO[(int)(saludo/200)];
        long fase=Math.floorMod(tiempo,4400);
        if(fase>=3900 && fase<4100) return 2;
        return fase<2200 ? 0 : (fase<3200 ? 1 : 3);
    }
}
