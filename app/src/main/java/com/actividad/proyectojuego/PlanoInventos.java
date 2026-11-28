package com.actividad.proyectojuego;

// Define el lugar y tamaño de cada invento en el laboratorio.
/** Puntos fijos de la ampliación; conservan el recorrido y objetos anteriores. */
public final class PlanoInventos {
 private PlanoInventos(){}
 public static final int ANCHO=2000;
 public static float[] lugar(int id){switch(id){
  case 0:case 1:case 2:case 3:return new float[]{0,0,280,255};
  case 4:return new float[]{230,100,345,230};
  case 5:return new float[]{325,0,605,245};
  case 6:return new float[]{635,0,930,250};
  case 7:return new float[]{335,56,606,245};
  case 8:return new float[]{1074,198,1092,216};
  case 9:return new float[]{1580,74,1870,255};
  case 10:return new float[]{1140,61,1410,250};
  case 11:return new float[]{1010,109,1170,260};
  case 12:return new float[]{1140,103,1260,220};
  case 13:return new float[]{1190,12,1400,218};
  case 14:return new float[]{1430,68,1640,250};
  case 15:return new float[]{1710,62,1960,255};
  case 16:return new float[]{1420,159,1500,232};
  default:throw new IllegalArgumentException("Punto desconocido.");
 }}
 public static float[] plataforma(int indice){
  switch(indice){
   case 0:return new float[]{350,218};
   case 1:return new float[]{520,286};
   case 2:return new float[]{700,228};
   case 3:return new float[]{850,291};
   default:throw new IllegalArgumentException("Plataforma desconocida.");
  }
 }
 public static int tocarPlataforma(int zona,float x,float y){
  for(int i=3;i>=0;i--){if(zona==5||zona==3&&i<2)continue;float[] p=plataforma(i);
   if(x>=p[0]-65&&x<=p[0]+65&&y>=p[1]-115&&y<=p[1]+15)return i;
  }return -1;
 }
 public static int tocar(int zona,float x,float y){
  int elegido=-1;float delante=-1;
  for(int id=0;id<=16;id++)if(CatalogoInventos.ZONAS[id]==zona){
   float[] r=lugar(id);float margen=id==8?45:id==16?20:0;
   float centro=(r[0]+r[2])/2;
   boolean boton=Math.abs(x-centro)<=24&&y>=r[3]-48&&y<=r[3]+12;
   boolean mesa=id==8&&Math.abs(x-centro)<=78&&y>=r[3]-110&&y<=r[3]+58;
   if((boton||mesa||x>=r[0]-margen&&x<=r[2]+margen&&y>=r[1]-margen&&y<=r[3]+margen)&&r[3]>delante){elegido=id;delante=r[3];}
  }return elegido;
 }
 public static int[] orden(int zona){
  java.util.ArrayList<Integer> ids=new java.util.ArrayList<>();
  for(int id=0;id<=16;id++)if(CatalogoInventos.ZONAS[id]==zona)ids.add(id);
  ids.sort((a,b)->Float.compare(lugar(a)[3],lugar(b)[3]));
  int[] salida=new int[ids.size()];for(int i=0;i<salida.length;i++)salida[i]=ids.get(i);return salida;
 }
}
