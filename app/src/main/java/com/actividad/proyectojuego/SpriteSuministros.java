package com.actividad.proyectojuego;

// Dibuja los suministros que aparecen en el juego.

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.io.*;

/** Usa únicamente la fila superior de suministros del atlas. */
public final class SpriteSuministros extends View {
    private static Bitmap atlas;
    private final int cuadro;private final String id;
    private static final Paint pintura=new Paint();
    public SpriteSuministros(Context c,String id){super(c);this.id=id;cargar(c);cuadro="sandwich".equals(id)?0:"batido".equals(id)?1:"jabon".equals(id)?2:3;setContentDescription(Tienda.articulo(id).nombre);}
    public static synchronized void cargar(Context c){
        if(atlas!=null)return;
        try(InputStream in=c.getAssets().open("suministros_bano.png")){BitmapFactory.Options o=new BitmapFactory.Options();o.inScaled=false;atlas=BitmapFactory.decodeStream(in,null,o);}
        catch(IOException e){throw new IllegalStateException("Falta el atlas de suministros y baño.",e);}
        if(atlas==null)throw new IllegalStateException("El atlas de suministros no es válido.");
        pintura.setFilterBitmap(false);
    }
    public static void dibujar(Canvas c,int cuadro,RectF destino){
        if(cuadro<0 || cuadro>3)throw new IllegalArgumentException("Sólo se usan los iconos de suministros.");
        int x=cuadro%4,y=cuadro/4;
        Rect origen=new Rect(x*atlas.getWidth()/4,y*atlas.getHeight()/2,(x+1)*atlas.getWidth()/4,(y+1)*atlas.getHeight()/2);
        c.drawBitmap(atlas,origen,destino,pintura);
    }
    // Dibuja la escena en la pantalla.
    @Override protected void onDraw(Canvas c){super.onDraw(c);float lado=Math.min(getWidth(),getHeight());if(IconoArticulo.dibujar(c,id,new RectF((getWidth()-lado)/2,0,(getWidth()+lado)/2,lado),pintura))return;if(ProductoPixel.nuevo(id))ProductoPixel.dibujar(c,id,new RectF((getWidth()-lado)/2,0,(getWidth()+lado)/2,lado),0);else dibujar(c,cuadro,new RectF((getWidth()-lado)/2,0,(getWidth()+lado)/2,lado));}
}
