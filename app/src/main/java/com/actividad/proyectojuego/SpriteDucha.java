package com.actividad.proyectojuego;

// Dibuja los cuadros de Dexter durante la ducha.

import android.content.Context;
import android.graphics.*;
import java.io.*;

/** Atlas aprobado: cuatro cuadros de jabón, cuatro de baile y cuatro de enjuague. */
public final class SpriteDucha {
    private static Bitmap atlas;
    private final Paint p=new Paint();
    private final Rect origen=new Rect();
    public SpriteDucha(Context c){cargar(c);p.setFilterBitmap(false);p.setAntiAlias(false);}
    private static synchronized void cargar(Context c){
        if(atlas!=null)return;
        try(InputStream in=c.getAssets().open("dexter_ducha.png")){
            BitmapFactory.Options opciones=new BitmapFactory.Options();opciones.inScaled=false;
            atlas=BitmapFactory.decodeStream(in,null,opciones);
        }catch(IOException e){throw new IllegalStateException("Falta el atlas de la ducha.",e);}
        if(atlas==null)throw new IllegalStateException("No se pudo leer el atlas de la ducha.");
    }
    public void dibujar(Canvas c,int cuadro,RectF destino){
        if(cuadro<0 || cuadro>=12)return;
        int columna=cuadro%4,fila=cuadro/4;
        origen.set(columna*atlas.getWidth()/4,fila*atlas.getHeight()/3,(columna+1)*atlas.getWidth()/4,(fila+1)*atlas.getHeight()/3);
        c.drawBitmap(atlas,origen,destino,p);
    }
}
