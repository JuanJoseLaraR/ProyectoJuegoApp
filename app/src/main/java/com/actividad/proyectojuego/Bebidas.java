package com.actividad.proyectojuego;

// Guarda las recetas y prepara bebidas con los ingredientes disponibles.
/** Recetas ficticias. Todas las validaciones preceden al consumo. */
public final class Bebidas {
 public static final String[] IDS={"chispa","nutribatido","total"};
 public static final String[] INGREDIENTES={"fruta","esencia","vitaminas"};
 public static final int[][] RECETAS={{1,1,0},{2,0,1},{2,2,2}};
 public static String preparar(Partida p,int receta,long ahora){
  if(receta<0||receta>=IDS.length)throw new IllegalArgumentException("Receta desconocida.");
  p.actualizar(ahora);
  if(p.ocupado(ahora)||p.dormido(ahora))throw new IllegalStateException("Dexter debe estar despierto y libre.");
  if(p.reconstruccion.zona()!=3||!p.quimica.instalada()||p.reconstruccion.restos(3)>0)throw new IllegalStateException("Usa la mesa instalada de Energía y química.");
  if(p.personaje.necesidades.energia<4)throw new IllegalStateException("Necesitas 4 de energía.");
  if(p.inventario.cantidad(IDS[receta])>=99)throw new IllegalStateException("No queda espacio para otra bebida.");
  for(int i=0;i<3;i++)if(p.inventario.cantidad(INGREDIENTES[i])<RECETAS[receta][i])throw new IllegalStateException("Faltan ingredientes. Cómpralos en la PC.");
  for(int i=0;i<3;i++)for(int n=0;n<RECETAS[receta][i];n++)p.inventario.consumir(INGREDIENTES[i]);
  p.inventario.agregar(IDS[receta],1);p.personaje.necesidades.cambiar(0,0,-4,0,0);p.experiencia+=5;
  return "Bebida guardada. Sírvela en la cocina. -4 energía, +5 XP.";
 }
 public static String descripcion(int r){StringBuilder s=new StringBuilder();for(int i=0;i<3;i++)if(RECETAS[r][i]>0)s.append(RECETAS[r][i]).append(" × ").append(Tienda.articulo(INGREDIENTES[i]).nombre).append("\n");return s+"4 energía · "+Tienda.articulo(IDS[r]).descripcion;}
}
