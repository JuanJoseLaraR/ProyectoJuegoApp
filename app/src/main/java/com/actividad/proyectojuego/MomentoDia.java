package com.actividad.proyectojuego;

// Decide si la ventana del dormitorio muestra día, atardecer o noche.

/** Momento del día según la hora del teléfono y el descanso de Dexter. */
public final class MomentoDia {
    private MomentoDia() { }
    public static final int DIA=0, ATARDECER=1, NOCHE=2;
    /** Atardecer de 18:00 a 18:59; noche de 19:00 a 6:59. Si Dexter duerme siempre es de noche. */
    public static int momento(int hora,boolean duerme) {
        if(duerme || hora>=19 || hora<7) return NOCHE;
        return hora==18 ? ATARDECER : DIA;
    }
}
