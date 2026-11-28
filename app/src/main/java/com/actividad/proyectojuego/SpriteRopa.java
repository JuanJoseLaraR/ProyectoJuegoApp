package com.actividad.proyectojuego;

// Dibuja a Dexter con su ropa, expresión, barba o cara elegida.

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import java.io.InputStream;
import java.io.IOException;

public final class SpriteRopa {
    private static Bitmap atlas,caras,atlasBarbaCompleta,atlasBigote,atlasPerilla;
    private final Paint p=new Paint();
    private final Rect origen=new Rect();
    private final Context contexto;
    private static final Bitmap[] necesidades=new Bitmap[5];
    public SpriteRopa(Context c) {
        contexto=c.getApplicationContext();
        cargar(c);
        if(caras==null)caras=leer(c,"transformaciones_pixel.png");
        if(atlasBarbaCompleta==null)atlasBarbaCompleta=leer(c,"dexter_barba_completa.png");
        if(atlasBigote==null)atlasBigote=leer(c,"dexter_bigote_limpio.png");
        if(atlasPerilla==null)atlasPerilla=leer(c,"dexter_perilla.png");
        p.setFilterBitmap(false);p.setAntiAlias(false);
    }
    private static synchronized void cargar(Context c) {
        if(atlas!=null) return;
        try(InputStream in=c.getAssets().open("dexter_ropa.png")) {
            BitmapFactory.Options o=new BitmapFactory.Options(); o.inScaled=false;
            atlas=BitmapFactory.decodeStream(in,null,o);
            if(atlas==null) throw new IllegalStateException("No se pudo leer la ropa de Dexter.");
        } catch(IOException e) { throw new IllegalStateException("Falta el atlas de ropa.",e); }
    }
    private static Bitmap leer(Context c,String archivo){try(InputStream in=c.getAssets().open(archivo)){BitmapFactory.Options o=new BitmapFactory.Options();o.inScaled=false;o.inSampleSize=2;Bitmap b=BitmapFactory.decodeStream(in,null,o);if(b==null)throw new IOException(archivo);return b;}catch(IOException e){throw new IllegalStateException(archivo,e);}}
    public void dibujar(Canvas c,int cuadro,RectF destino,int barba) {dibujar(c,cuadro,destino,barba,false);}
    // Elige la expresión sin reemplazar las barbas ni la cara transformada.
    public void dibujarEstado(Canvas c,RectF destino,Partida partida,long ahora){
        int estado=EstadoVisualDexter.seleccionar(partida.personaje.necesidades);
        if(estado>=0&&!partida.dormido(ahora)&&!partida.ocupado(ahora)
                &&partida.barbatron.estilo()==0&&!partida.proyectos.caraTransformada()){
            int ropa=partida.vestuario.elegido();
            if(necesidades[ropa]==null)necesidades[ropa]=leer(contexto,new String[]{
                    "necesidades_bata.png","necesidades_pijama.png","necesidades_mecanico.png",
                    "necesidades_proteccion.png","necesidades_espacial.png"}[ropa]);
            Bitmap expresion=necesidades[ropa];
            int cuadro=estado+1;
            // Con sueño, alterna los ojos cerrados con un bostezo breve.
            if(estado==0&&ahora%4000>=1100)cuadro=6;
            int col=cuadro%4,fila=cuadro/4;
            origen.set(col*expresion.getWidth()/4,fila*expresion.getHeight()/2,
                    (col+1)*expresion.getWidth()/4,(fila+1)*expresion.getHeight()/2);
            c.drawBitmap(expresion,origen,destino,p);return;
        }
        dibujar(c,partida.vestuario.cuadro(partida.dormido(ahora)),destino,partida.barbatron.estilo(),partida.proyectos.caraTransformada());
    }
    public void dibujar(Canvas c,int cuadro,RectF d,int barba,boolean cara) {
        if(cara){
            // Conservar hombros, mangas y cuerpo del vestuario. El borde sigue
            // la mandíbula, en lugar de cortar horizontalmente toda la ropa.
            c.save();c.clipPath(contorno(d,0,.58f,.30f,.58f,.56f,.67f,.72f,.59f,1,.59f,1,1,0,1));dibujar(c,cuadro,d);c.restore();
            Rect cabeza=new Rect(caras.getWidth()*3/4,0,caras.getWidth(),caras.getHeight());
            c.save();c.clipPath(contorno(d,.12f,0,1,0,1,.54f,.80f,.56f,.73f,.59f,.40f,.70f,.15f,.70f));
            c.drawBitmap(caras,cabeza,d,p);c.restore();
            return;
        }
        if(barba>=1&&barba<=3){
            // Personaje completo, sin capas de barba ni recortes de guantes.
            Bitmap aspecto=barba==1?atlasBigote:barba==2?atlasPerilla:atlasBarbaCompleta;
            int col=cuadro%4,fila=cuadro/4;
            origen.set(col*aspecto.getWidth()/4,fila*aspecto.getHeight()/2,(col+1)*aspecto.getWidth()/4,(fila+1)*aspecto.getHeight()/2);
            c.drawBitmap(aspecto,origen,d,p);return;
        }
        dibujar(c,cuadro,d);
    }
    private Path contorno(RectF d,float... puntos){
        Path ruta=new Path();ruta.moveTo(d.left+puntos[0]*d.width(),d.top+puntos[1]*d.height());
        for(int i=2;i<puntos.length;i+=2)ruta.lineTo(d.left+puntos[i]*d.width(),d.top+puntos[i+1]*d.height());ruta.close();return ruta;
    }
    public void dibujar(Canvas c,int cuadro,RectF destino) {
        int col=cuadro%4,fila=cuadro/4;
        origen.set(col*atlas.getWidth()/4,fila*atlas.getHeight()/2,(col+1)*atlas.getWidth()/4,(fila+1)*atlas.getHeight()/2);
        c.drawBitmap(atlas,origen,destino,p);
    }
}
