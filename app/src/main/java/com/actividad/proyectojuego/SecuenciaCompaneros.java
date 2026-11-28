package com.actividad.proyectojuego;

// Elige las poses animadas de Timmy y Monkey.

/** Reloj de poses, sin efectos sobre monedas, comida o el guardado. */
public final class SecuenciaCompaneros {
 private SecuenciaCompaneros(){}
 public static int timmy(long tiempo){int t=(int)(Math.max(0,tiempo)%2400);return t<900?0:t<1150?1:t<1450?2:t<1750?3:0;}
 public static int monkey(long tiempo,boolean activo){
  if(!activo)return 0;
  int[] poses={1,2,1,2,3,1};return poses[(int)(Math.max(0,tiempo)/240%poses.length)];
 }
}
