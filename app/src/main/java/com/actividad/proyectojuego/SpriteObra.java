package com.actividad.proyectojuego;

// Dibuja las poses de Dexter trabajando en la construcción.

import android.content.Context;
import android.graphics.*;
import java.io.*;

/** Ilustración propia de la obra; no reutiliza el sprite del invento acabado. */
final class SpriteObra {
 private static Bitmap imagen;
 private final Paint pintura=new Paint();
 SpriteObra(Context contexto){
  if(imagen==null)try(InputStream entrada=contexto.getAssets().open("obra_laboratorio.png")){
   BitmapFactory.Options opciones=new BitmapFactory.Options();opciones.inScaled=false;opciones.inSampleSize=2;
   imagen=BitmapFactory.decodeStream(entrada,null,opciones);
   if(imagen==null)throw new IOException("Imagen ilegible");
  }catch(IOException e){throw new IllegalStateException("Falta el sprite de construcción",e);}
  pintura.setFilterBitmap(false);
 }
 void dibujar(Canvas lienzo,RectF sitio){
  float ancho=Math.min(180,Math.max(110,sitio.width()*.75f));
  float alto=ancho*imagen.getHeight()/imagen.getWidth();
  lienzo.drawBitmap(imagen,null,new RectF(sitio.centerX()-ancho/2,sitio.bottom-alto,sitio.centerX()+ancho/2,sitio.bottom),pintura);
 }
}
