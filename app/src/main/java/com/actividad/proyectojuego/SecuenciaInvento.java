package com.actividad.proyectojuego;

// Calcula cuánto dura un invento activo y en qué fase va.
/** Reloj visual derivado del guardado: dibujar nunca concede premios ni reinicia usos. */
public final class SecuenciaInvento {
 private SecuenciaInvento(){}
 public static long duracion(int id){return id==0||id==1?3000:id==3?20000:id==4||id==8||id==12||id==14||id==16?30000:12000;}
 public static long fin(Partida p,int id){switch(id){case 0:return p.barbatron.hasta();case 1:return p.dexo.hasta();case 2:return p.dream.hasta();case 3:return p.clone.hasta();case 4:return p.protocore.hasta();default:return p.proyectos.hasta(id);}}
 public static float progreso(long fin,long duracion,long ahora){if(fin<=0||ahora>=fin)return -1;return Math.max(0,Math.min(1,1-(fin-ahora)/(float)duracion));}
 public static boolean colocado(Partida p,int id){switch(id){case 0:return p.barbatron.colocado();case 1:return p.dexo.colocado();case 2:return p.dream.colocado();case 3:return p.clone.colocado();case 4:return p.protocore.colocado();default:return p.proyectos.colocado(id);}}
 public static float progreso(Partida p,int id,long ahora){return colocado(p,id)?progreso(fin(p,id),duracion(id),ahora):-1;}
 public static String fase(float t){return t<0?"EN REPOSO":t<.2f?"PREPARANDO":t<.78f?"EN FUNCIONAMIENTO":"FINALIZANDO";}
 public static boolean piloto(int id){return id==0||id==1||id==2||id==3||id==5||id==6||id==7||id==9||id==10||id==11||id==13||id==15;}
 public static boolean dexterEnMaquina(Partida p,long ahora){for(int i=0;i<17;i++)if(piloto(i)&&CatalogoInventos.ZONAS[i]==p.reconstruccion.zona()&&progreso(p,i,ahora)>=0)return true;return false;}
}
