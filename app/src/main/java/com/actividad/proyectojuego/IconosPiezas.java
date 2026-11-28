package com.actividad.proyectojuego;

// Dibuja los iconos de las piezas para construir inventos.
/** Reutiliza los sprites existentes como imágenes de las piezas de cada proyecto. */
public final class IconosPiezas {
 private IconosPiezas(){}
 public static int invento(String id){
  if(id.endsWith("_barba"))return 0;
  if(id.endsWith("_dexo"))return 1;
  if(id.endsWith("_dream"))return 2;
  if(id.endsWith("_clone"))return 3;
  if(id.endsWith("_proto"))return 4;
  switch(id){case "casco_2000":return 5;case "nucleo_3000":return 6;case "reloj_temporal":return 7;
   case "terrario_timmy":case "madera":return 8;case "carroceria_oso":return 9;case "alas_nave":return 10;
   case "arnes_ave":return 11;case "pico_loro":return 12;case "sombrero_robot":return 13;
   case "mano_robot":return 14;case "casco_facial":return 15;case "cojin_monkey":return 16;default:return -1;}
 }
}
