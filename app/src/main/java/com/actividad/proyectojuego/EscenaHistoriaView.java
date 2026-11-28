package com.actividad.proyectojuego;

// Dibuja los escenarios de la introducción del juego.

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

/** Escenario del prólogo: consola, accidente y zona de trabajo superviviente. */
public class EscenaHistoriaView extends View {
    private final Paint pincel=new Paint();
    private final SpriteHistoria dexter;
    private final SpriteHistoria deeDee;
    private final int escena;
    private final long inicio=SystemClock.uptimeMillis();
    private final Runnable animacion=new Runnable() {
        @Override public void run() {
            if(!isAttachedToWindow() || !isShown() || getWindowVisibility()!=VISIBLE) return;
            invalidate(); postDelayed(this,100);
        }
    };
    public EscenaHistoriaView(Context context,int escena) {
        super(context); this.escena=escena; dexter=new SpriteHistoria(context); deeDee=new SpriteHistoria(context,true);
        String[] descripciones={"Dexter prueba una máquina en su laboratorio.","Dee Dee entra de puntillas y pulsa el botón; Dexter intenta detenerla.","Una explosión de energía daña las máquinas. Todos están a salvo.","Quedan máquinas averiadas, humo y piezas en el suelo.","Dexter pide tu ayuda junto a una zona de trabajo que sigue funcionando.","Dexter te saluda: comienza la reconstrucción."};
        setContentDescription(descripciones[escena]);
    }
    private void bloque(Canvas c,int color,float x,float y,float w,float h) { pincel.setColor(color); c.drawRect(x,y,x+w,y+h,pincel); }
    // Dibuja la escena en la pantalla.
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c); c.drawColor(0xFF101B35); c.save();
        float escala=Math.min(getWidth()/160f,getHeight()/100f);
        c.translate((getWidth()-160*escala)/2,(getHeight()-100*escala)/2); c.scale(escala,escala);
        long tiempo=SystemClock.uptimeMillis()-inicio;
        for(int x=0;x<160;x+=20) bloque(c,0xFF203051,x,0,1,78);
        bloque(c,0xFF25385A,0,78,160,22);
        for(int x=0;x<160;x+=16) bloque(c,0xFF35496A,x,78,1,22);
        bloque(c,0xFF40547A,6,45,35,5); bloque(c,0xFF344568,10,50,4,28); bloque(c,0xFF344568,33,50,4,28);
        bloque(c,0xFF081322,10,15,30,21); bloque(c,0xFF63E6C7,13,19,23,3);
        bloque(c,0xFF63E6C7,13,25,15,2);
        boolean averiado=escena>=2;
        bloque(c,0xFF536886,117,14,33,64); bloque(c,0xFF081322,121,19,25,31);
        if(!averiado) {
            bloque(c,0xFF63E6C7,130,24,7,21); bloque(c,0xFF63E6C7,125,31,17,7);
            for(int y=56;y<72;y+=6) bloque(c,0xFF8AA1C3,122,y,22,2);
        } else {
            bloque(c,0xFF6E5364,129,22,3,10); bloque(c,0xFF6E5364,132,30,5,3); bloque(c,0xFF6E5364,136,32,3,15);
            bloque(c,0xFF172238,120,54,27,18);
            for(int i=0;i<5;i++) {
                float y=22-(tiempo/250+i*3)%20;
                bloque(c,0x887C8292,120+(i%3)*8,y,8,7);
            }
            for(int i=0;i<7;i++) bloque(c,i%2==0?0xFF7585A0:0xFFBA8553,105+i*7,86+(i%3)*4,5,3);
        }
        bloque(c,0xFF263654,137,32,23,14); bloque(c,0xFFFF727E,145,35,10,7);
        deeDee.dibujar(c,escena,tiempo);
        dexter.dibujar(c,escena,tiempo);
        if(escena==2) {
            // Una sola expansión de luz cálida, sin destellos repetidos.
            float progreso=Math.min(1,tiempo/1600f);
            int alpha=(int)((1-progreso)*210);
            float radio=10+progreso*38;
            bloque(c,(alpha<<24)|0x00FFB347,126-radio,46-radio,radio*2,radio*2);
            bloque(c,(alpha<<24)|0x00FFE4AA,126-radio/2,46-radio,radio,radio*2);
            for(int i=0;i<8;i++) {
                double angulo=i*Math.PI/4;
                bloque(c,0xFFFFBD69,126+(float)Math.cos(angulo)*radio,46+(float)Math.sin(angulo)*radio,3,3);
            }
        }
        c.restore();
    }
    private void programar() {
        if(animacion==null) return;
        removeCallbacks(animacion);
        if(isAttachedToWindow() && isShown() && getWindowVisibility()==VISIBLE) post(animacion);
    }
    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); programar(); }
    @Override protected void onDetachedFromWindow() { removeCallbacks(animacion); super.onDetachedFromWindow(); }
    @Override protected void onWindowVisibilityChanged(int estado) { super.onWindowVisibilityChanged(estado); programar(); }
    @Override public void onVisibilityAggregated(boolean visible) { super.onVisibilityAggregated(visible); programar(); }
}
