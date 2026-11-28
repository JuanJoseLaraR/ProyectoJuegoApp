package com.actividad.proyectojuego;

// Carga y dibuja los cuadros del sprite de Dexter.

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import java.io.IOException;
import java.io.InputStream;

/** Renderiza el PNG original como atlas; no interpola los píxeles. */
public final class SpriteDexter {
    private static Bitmap hoja;
    private final Paint pincel=new Paint();
    private final Rect origen=new Rect();
    private final RectF destino=new RectF();
    private final ColorMatrixColorFilter enfermo=new ColorMatrixColorFilter(new ColorMatrix(new float[]{
        0.70f,0,0,0,8, 0,0.92f,0,0,12, 0,0,0.68f,0,0, 0,0,0,1,0
    }));
    public SpriteDexter(Context context) {
        cargar(context); pincel.setAntiAlias(false); pincel.setFilterBitmap(false); pincel.setDither(false);
    }
    private static synchronized void cargar(Context context) {
        if(hoja!=null) return;
        try(InputStream stream=context.getAssets().open("dexter_sprites.png")) {
            BitmapFactory.Options opciones=new BitmapFactory.Options(); opciones.inScaled=false;
            hoja=BitmapFactory.decodeStream(stream,null,opciones);
            if(hoja==null) throw new IllegalStateException("No se pudo leer el sprite de Dexter.");
        } catch(IOException e) { throw new IllegalStateException("No se encontró el sprite de Dexter.",e); }
    }
    public void dibujar(Canvas canvas,int cuadro,String estado,long tiempo) {
        int col=cuadro%4,fila=cuadro/4;
        origen.set(col*hoja.getWidth()/4,fila*hoja.getHeight()/2,(col+1)*hoja.getWidth()/4,(fila+1)*hoja.getHeight()/2);
        float respiracion=(tiempo/750)%2==0 ? 0 : 1;
        boolean dormido="Dormido".equals(estado), triste="Triste".equals(estado);
        float arriba=14+respiracion+(triste?3:0);
        destino.set(43,arriba,117,88+(triste?2:0));
        pincel.setColorFilter("Enfermo".equals(estado)?enfermo:null);
        canvas.save();
        if(dormido) canvas.rotate(7,80,80);
        else if(triste) canvas.rotate(3,80,80);
        canvas.drawBitmap(hoja,origen,destino,pincel); canvas.restore();
        pincel.setColorFilter(null);
    }
}
