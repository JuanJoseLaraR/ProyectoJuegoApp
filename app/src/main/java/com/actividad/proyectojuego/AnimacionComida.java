package com.actividad.proyectojuego;

// Calcula los movimientos de Dexter al comer y beber.
/** Cronología independiente del refresco de pantalla. */
public final class AnimacionComida {
 public static boolean bebida(String id){return "batido".equals(id)||"chispa".equals(id)||"nutribatido".equals(id)||"total".equals(id);}
 public static float acercamiento(long transcurrido){if(transcurrido<400||transcurrido>=3400)return 0;double fase=((transcurrido-400)%1000)/1000.0;return (float)(fase<0.35?fase/0.35:fase<0.7?1:1-(fase-0.7)/0.3);}
 public static int bocados(long transcurrido){return (int)Math.max(0,Math.min(3,(transcurrido-400)/1000));}
}
