package com.actividad.proyectojuego;

// Dibuja el baño y la animación de la ducha.

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.io.*;

/** Escenario aprobado con animación por cuadros del atlas de la ducha. */
public final class BanoView extends View {
    private final Bitmap fondo;
    private final SpriteRopa ropa;
    private final SpriteDucha ducha;
    private final RectF destinoDucha=new RectF();
    private Vestuario vestuario;private int barba;private boolean cara;
    private Partida partidaActual;
    private final Paint p=new Paint();
    private long hasta;
    private final Runnable fotograma=new Runnable(){public void run(){invalidate();if(isAttachedToWindow()&&isShown()&&hasta>System.currentTimeMillis())postDelayed(this,40);}};
    public BanoView(Context c,Runnable tocar){
        super(c);
        ropa=new SpriteRopa(c);
        ducha=new SpriteDucha(c);
        try(InputStream in=c.getAssets().open("bano_aprobado.png")){BitmapFactory.Options o=new BitmapFactory.Options();o.inScaled=false;fondo=BitmapFactory.decodeStream(in,null,o);}
        catch(IOException e){throw new IllegalStateException("Falta la escena aprobada del baño.",e);}
        if(fondo==null)throw new IllegalStateException("No se pudo leer el baño.");
        p.setFilterBitmap(false);setClickable(true);setFocusable(true);setContentDescription("Tina de Dexter. Toca para bañarlo con un jabón del inventario.");setOnClickListener(v->tocar.run());
    }
    public void mostrar(Partida partida){partidaActual=partida;barba=partida.barbatron.estilo();cara=partida.proyectos.caraTransformada();hasta=partida.banoHasta;vestuario=partida.vestuario;removeCallbacks(fotograma);invalidate();if(isShown())post(fotograma);}
    // Dibuja la escena en la pantalla.
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);float escala=Math.min(getWidth()/(float)fondo.getWidth(),getHeight()/(float)fondo.getHeight());
        c.save();c.translate((getWidth()-fondo.getWidth()*escala)/2,(getHeight()-fondo.getHeight()*escala)/2);c.scale(escala,escala);
        p.setAlpha(255);
        long ahora=System.currentTimeMillis();SecuenciaBano.Fase fase=SecuenciaBano.fase(hasta,ahora);double t=SecuenciaBano.transcurrido(hasta,ahora)/1000.0;
        if(fase!=SecuenciaBano.Fase.DUCHA){c.drawBitmap(fondo,0,0,p);fueraDeDucha(c,fase,ahora);}
        else{
            float w=fondo.getWidth(),h=fondo.getHeight();
            c.drawBitmap(fondo,0,0,p);
            // Oculta el personaje pintado en el fondo antes de dibujar el sprite.
            // La tina y sus objetos permanecen en su lugar; no se deforman con el personaje.
            c.save();c.clipRect(w*.345f,h*.30f,w*.625f,h*.60f);cortina(c,w,h);c.restore();
            float lado=w*.33f;
            destinoDucha.set(w*.326f,h*.26f,w*.326f+lado,h*.26f+lado);
            ducha.dibujar(c,SecuenciaBano.cuadroDucha(hasta,ahora),destinoDucha);
            // La espuma frontal y el borde de la tina tapan la base de cada cuadro.
            c.save();c.clipRect(0,h*.59f,w,h);p.setAlpha(255);c.drawBitmap(fondo,0,0,p);c.restore();
            p.setColor(0xCCCAEFFF);
            for(int i=0;i<16;i++){
                float x=w*(.49f+(i%5)*.017f),y=h*(.19f+((float)(t*.35+i*.043)%1)*.36f);
                c.drawRect(x,y,x+w*.0025f,y+h*.012f,p);
            }
            p.setColor(0xEEFFFFFF);
            for(int i=0;i<8;i++){
                float x=w*(.29f+i*.058f),y=h*(.62f-(float)((t*.12+i*.019)% .12));
                c.drawCircle(x,y,w*.005f,p);
            }
        }
        c.restore();
    }
    private void rect(Canvas c,int color,float x,float y,float w,float h){p.setColor(color);c.drawRect(x,y,x+w,y+h,p);}
    private void cortina(Canvas c,float w,float h){
        rect(c,0xFF47305C,.253f*w,.279f*h,.481f*w,.477f*h);
        rect(c,0xFF9961C6,.258f*w,.286f*h,.471f*w,.462f*h);
        for(int i=0;i<13;i++){
            float x=(.26f+i*.036f)*w;
            rect(c,0xFF7542A4,x,.29f*h,.007f*w,.449f*h);
            rect(c,0xFFAE75D7,x+.008f*w,.30f*h,.012f*w,.438f*h);
        }
        rect(c,0xFF5E388C,.258f*w,.738f*h,.471f*w,.01f*h);
    }
    private void fueraDeDucha(Canvas c,SecuenciaBano.Fase fase,long ahora){
        float w=fondo.getWidth(),h=fondo.getHeight();long t=SecuenciaBano.transcurrido(hasta,ahora);cortina(c,w,h);
        int cuadro=vestuario==null?4:vestuario.cuadro(false);
        if(fase==SecuenciaBano.Fase.ENTRANDO){
            float avance=Math.min(1,t/1700f),x=(.78f-.28f*avance)*w,y=(.66f-.16f*avance)*h;
            float paso=(float)Math.sin(t/90.0)*h*.006f;
            c.save();c.rotate((float)Math.sin(t/150.0)*3,x+w*.10f,y+h*.26f);
            ropa.dibujar(c,cuadro,new RectF(x,y+paso,x+w*.20f,y+h*.27f+paso),barba,cara);c.restore();
            if(avance>.7f)cortina(c,w,h);
            return;
        }
        // Fuera de la ducha también muestra hambre, sueño, suciedad o enfermedad.
        RectF lugar=new RectF(w*.76f,h*.65f,w*.96f,h*.92f);
        if(fase==SecuenciaBano.Fase.LISTO&&partidaActual!=null)ropa.dibujarEstado(c,lugar,partidaActual,ahora);
        else ropa.dibujar(c,cuadro,lugar,barba,cara);
        if(fase==SecuenciaBano.Fase.LISTO)return;
        float subida=fase==SecuenciaBano.Fase.SALIENDO?Math.min(1,(t-12500)/1300f):0;
        float y=h*(.52f-.95f*subida);
        rect(c,0xFF657A95,w*.735f,y,w*.24f,h*.42f);
        rect(c,0xFF263B56,w*.745f,y+h*.014f,w*.22f,h*.39f);
        rect(c,0xFFADBED0,w*.852f,0,w*.013f,Math.max(0,y));
        rect(c,0xFF62D7C5,w*.745f,y+h*.38f,w*.22f,h*.012f);
        boolean secando=fase==SecuenciaBano.Fase.SECANDO;
        int color=secando?0xFFFFD17A:0xFFB69BEE;
        for(int i=0;i<5;i++)rect(c,color,w*(.767f+i*.037f),y+h*(.12f+(ahora/140+i)%3*.018f),w*.014f,h*.10f);
        p.setTypeface(Typeface.MONOSPACE);p.setTextSize(w*.013f);p.setColor(Color.WHITE);
        c.drawText(secando?"SECANDO":"VISTIENDO",w*.79f,y+h*.32f,p);
        if(secando){for(int i=0;i<4;i++)rect(c,0xCCDCF0EF,w*(.76f+i*.05f),y-h*((ahora/90+i*5)%18)/100f,w*.012f,h*.018f);}
    }
    @Override protected void onDetachedFromWindow(){removeCallbacks(fotograma);super.onDetachedFromWindow();}
    @Override public void onVisibilityAggregated(boolean visible){super.onVisibilityAggregated(visible);if(fotograma!=null){removeCallbacks(fotograma);if(visible)post(fotograma);}}
}
