package com.actividad.proyectojuego;

// Dibuja monstruos, Monkey y robots dañados durante el combate.

import android.content.Context;
import android.graphics.*;
import java.io.*;

/** Sprites nuevos; escalado nearest-neighbor para conservar el pixel art. */
final class SpritesDefensa {
    private static Bitmap personajes,averias;
    private final Paint p=new Paint();
    SpritesDefensa(Context c){if(personajes==null)personajes=leer(c,"defensa_personajes.png");if(averias==null)averias=leer(c,"robots_averiados.png");p.setFilterBitmap(false);}
    private static Bitmap leer(Context c,String nombre){try(InputStream in=c.getAssets().open(nombre)){BitmapFactory.Options o=new BitmapFactory.Options();o.inScaled=false;Bitmap b=BitmapFactory.decodeStream(in,null,o);if(b==null)throw new IOException(nombre);return b;}catch(IOException e){throw new IllegalStateException("Falta el sprite "+nombre,e);}}
    private void celda(Canvas c,Bitmap b,int n,int columnas,int filas,RectF d){Rect s=new Rect(n%columnas*b.getWidth()/columnas,n/columnas*b.getHeight()/filas,(n%columnas+1)*b.getWidth()/columnas,(n/columnas+1)*b.getHeight()/filas);float escala=Math.min(d.width()/s.width(),d.height()/s.height());float w=s.width()*escala,h=s.height()*escala;c.drawBitmap(b,s,new RectF(d.centerX()-w/2,d.bottom-h,d.centerX()+w/2,d.bottom),p);}
    void monstruo(Canvas c,int id,RectF d){celda(c,personajes,id,3,2,d);}
    void monkey(Canvas c,int pose,RectF d){celda(c,personajes,3+pose,3,2,d);}
    void averia(Canvas c,int id,RectF d){celda(c,averias,DefensaCiudad.indice(id),4,1,d);}
}
