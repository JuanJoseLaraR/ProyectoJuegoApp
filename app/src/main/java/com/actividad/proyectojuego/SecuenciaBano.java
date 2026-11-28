package com.actividad.proyectojuego;

// Calcula los pasos y tiempos de la animación del baño.

/** Cronología absoluta: una recreación de pantalla no reinicia ni cobra otra vez. */
public final class SecuenciaBano {
    public static final long DURACION=14000;
    public enum Fase { LISTO, ENTRANDO, DUCHA, SECANDO, VISTIENDO, SALIENDO }
    private SecuenciaBano() { }
    public static long transcurrido(long hasta,long ahora){return Math.max(0,DURACION-(hasta-ahora));}
    public static int cuadroDucha(long hasta,long ahora){
        if(fase(hasta,ahora)!=Fase.DUCHA)return -1;
        long t=transcurrido(hasta,ahora)-2000;
        if(t<2000)return (int)(t/500);
        if(t<4000)return 4+(int)((t-2000)/250)%4;
        return 8+(int)((t-4000)/500);
    }
    public static Fase fase(long hasta,long ahora){
        if(hasta<=ahora)return Fase.LISTO;
        long t=transcurrido(hasta,ahora);
        return t<2000?Fase.ENTRANDO:t<8000?Fase.DUCHA:t<10500?Fase.SECANDO:t<12500?Fase.VISTIENDO:Fase.SALIENDO;
    }
    public static String mensaje(long hasta,long ahora){
        switch(fase(hasta,ahora)){
            case ENTRANDO:return "Dexter entra a la ducha y cierra la cortina…";
            case DUCHA:int cuadro=cuadroDucha(hasta,ahora);return cuadro<4?"Dexter se está enjabonando…":cuadro<8?"¡Dexter baila entre la espuma!":"Dexter se está enjuagando…";
            case SECANDO:return "La máquina lo está secando…";
            case VISTIENDO:return "El cambiador prepara su ropa elegida…";
            case SALIENDO:return "¡Listo! Dexter sale limpio y vestido.";
            default:return "Toca la bañera para ducharte.";
        }
    }
}
