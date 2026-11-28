package com.actividad.proyectojuego;

// Carga y dibuja las imágenes de los compañeros del laboratorio.
import android.content.Context;
import android.graphics.*;
import java.io.*;

final class SpritesCompaneros {
 private static Bitmap timmy,monkey;
 private final Paint p=new Paint();
 SpritesCompaneros(Context c){
  if(timmy==null)timmy=leer(c,"companeros_movimiento.png");
  if(monkey==null)monkey=leer(c,"monkey_ojos.png");
  p.setFilterBitmap(false);p.setAntiAlias(false);
 }
 private static Bitmap leer(Context c,String nombre){try(InputStream in=c.getAssets().open(nombre)){
  BitmapFactory.Options o=new BitmapFactory.Options();o.inScaled=false;o.inSampleSize=2;
  Bitmap b=BitmapFactory.decodeStream(in,null,o);if(b==null)throw new IOException(nombre);return b;
 }catch(IOException e){throw new IllegalStateException(nombre,e);}}
 void dibujar(Canvas c,int id,RectF destino,boolean activo,long tiempo){
  Bitmap b=id==8?timmy:monkey;
  int n=id==8?(activo?SecuenciaCompaneros.timmy(tiempo):0):SecuenciaCompaneros.monkey(tiempo,activo);
  // Una caja idéntica por pose: la escala no cambia al extender manos o cola.
  Rect src=id==8?new Rect(n*b.getWidth()/4,0,(n+1)*b.getWidth()/4,b.getHeight()/2):
   new Rect(n*b.getWidth()/4,(int)(b.getHeight()*.20f),(n+1)*b.getWidth()/4,(int)(b.getHeight()*.86f));
  float escala=Math.min(destino.width()/src.width(),destino.height()/src.height());
  float w=src.width()*escala,h=src.height()*escala;
  c.drawBitmap(b,src,new RectF(destino.centerX()-w/2,destino.bottom-h,destino.centerX()+w/2,destino.bottom),p);
 }
}
