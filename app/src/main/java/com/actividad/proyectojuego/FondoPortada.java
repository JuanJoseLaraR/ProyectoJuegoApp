package com.actividad.proyectojuego;

// Dibuja el fondo azul de la portada y la pantalla de carga.

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.io.InputStream;

/** Fondo compartido: encuadre centrado, sin deformar el arte pixelado. */
public final class FondoPortada extends View {
    private final Bitmap fondo;
    private final Paint p=new Paint();
    public FondoPortada(Context c){super(c);
        try(InputStream in=c.getAssets().open("portada_laboratorio.png")){
            BitmapFactory.Options o=new BitmapFactory.Options();o.inScaled=false;
            fondo=BitmapFactory.decodeStream(in,null,o);
        }catch(Exception e){throw new IllegalStateException("Falta la portada del laboratorio",e);}
        p.setFilterBitmap(false);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    // Dibuja la escena en la pantalla.
    @Override protected void onDraw(Canvas c){super.onDraw(c);
        float escala=Math.max(getWidth()/(float)fondo.getWidth(),getHeight()/(float)fondo.getHeight());
        float w=fondo.getWidth()*escala,h=fondo.getHeight()*escala;
        c.drawBitmap(fondo,null,new RectF((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2),p);
        p.setColor(0x220A2045);c.drawRect(0,0,getWidth(),getHeight(),p);
    }
}
