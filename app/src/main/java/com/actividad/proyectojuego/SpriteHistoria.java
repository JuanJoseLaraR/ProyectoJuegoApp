package com.actividad.proyectojuego;

// Dibuja los personajes animados de la historia.

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import java.io.IOException;
import java.io.InputStream;

public final class SpriteHistoria {
    private static final java.util.Map<String,Bitmap> CACHE=new java.util.HashMap<>();
    private final Bitmap hoja;
    private final boolean deeDee;
    private final Paint pincel=new Paint();
    private final Rect origen=new Rect();
    private final RectF destino;
    public SpriteHistoria(Context c) { this(c,false); }
    public SpriteHistoria(Context c,boolean deeDee) {
        this.deeDee=deeDee; hoja=cargar(c,deeDee?"deedee_historia.png":"dexter_historia.png");
        destino=deeDee?new RectF(80,6,160,86):new RectF(24,16,98,90);
        pincel.setFilterBitmap(false); pincel.setAntiAlias(false);
    }
    private static synchronized Bitmap cargar(Context c,String archivo) {
        if(CACHE.containsKey(archivo)) return CACHE.get(archivo);
        try(InputStream entrada=c.getAssets().open(archivo)) {
            BitmapFactory.Options opciones=new BitmapFactory.Options(); opciones.inScaled=false;
            Bitmap imagen=BitmapFactory.decodeStream(entrada,null,opciones);
            if(imagen==null) throw new IllegalStateException("No se pudo leer el sprite de historia.");
            CACHE.put(archivo,imagen); return imagen;
        } catch(IOException e) { throw new IllegalStateException("Falta el sprite de historia.",e); }
    }
    public static int cuadro(int escena,long tiempo) {
        if(escena<0 || escena>Historia.ULTIMA_ESCENA) throw new IllegalArgumentException("Escena desconocida");
        // La petición de ayuda comienza consultando un plano y después gesticula.
        if(escena==4) return tiempo<1800?8:9;
        return escena*2+(int)((Math.max(0,tiempo)/550)%2);
    }
    public void dibujar(Canvas c,int escena,long tiempo) {
        int n=deeDee ? escena*2+(int)((Math.max(0,tiempo)/650)%2) : cuadro(escena,tiempo);
        if(deeDee && escena==5) n=tiempo<1200?10:11;
        int col=n%4,fila=n/4;
        origen.set(col*hoja.getWidth()/4,fila*hoja.getHeight()/3,(col+1)*hoja.getWidth()/4,(fila+1)*hoja.getHeight()/3);
        c.save();
        if(deeDee && escena==0) c.translate(Math.max(0,20-tiempo/100f),0);
        if(deeDee && escena==5) c.translate(Math.max(0,Math.min(85,(tiempo-1200)/35f)),0);
        c.drawBitmap(hoja,origen,destino,pincel); c.restore();
    }
}
