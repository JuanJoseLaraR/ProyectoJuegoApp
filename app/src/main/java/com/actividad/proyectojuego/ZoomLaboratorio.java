package com.actividad.proyectojuego;

// Calcula el tamaño y la posición del laboratorio al usar el zoom.
/** Límites compartidos por los controles y la restauración de la cámara. */
public final class ZoomLaboratorio {
 private ZoomLaboratorio(){}
 public static int limitar(int porcentaje){return Math.max(50,Math.min(200,porcentaje));}
 public static int alto(int base,int porcentaje){return Math.max(1,Math.round(base*limitar(porcentaje)/100f));}
 public static int ancho(int base,int porcentaje){return Math.max(1,Math.round(alto(base,porcentaje)*PlanoInventos.ANCHO/320f));}
 public static int centrar(int desplazamiento,int ventana,int anterior,int nuevo){if(anterior<=0)return 0;return Math.max(0,Math.min(Math.max(0,nuevo-ventana),Math.round((desplazamiento+ventana/2f)*nuevo/anterior-ventana/2f)));}
}
