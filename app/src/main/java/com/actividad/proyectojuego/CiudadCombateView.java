package com.actividad.proyectojuego;

// Dibuja la ciudad, los ataques, el robot destruido y el rescate de Monkey.

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;

final class CiudadCombateView extends View {
    private final Paint p=new Paint();private final SpritesInventos robots;private final SpritesDefensa sprites;
    private static Bitmap fondo;private Partida partida;private long cambio;
    CiudadCombateView(Context c,Partida partida){super(c);if(fondo==null)try(java.io.InputStream in=c.getAssets().open("ciudad_defensa.png")){fondo=BitmapFactory.decodeStream(in);}catch(java.io.IOException e){throw new IllegalStateException("Falta la ciudad pixel art",e);}robots=new SpritesInventos(c);sprites=new SpritesDefensa(c);actualizar(partida);setContentDescription("Campo de batalla de la ciudad: robot de Dexter contra el monstruo");}
    void actualizar(Partida nueva){if(partida==null||partida.defensa.revision!=nueva.defensa.revision)cambio=SystemClock.uptimeMillis();partida=nueva;invalidate();}
    private void rect(Canvas c,float x,float y,float w,float h,int color){p.setColor(color);c.drawRect(x,y,x+w,y+h,p);}
    private void texto(Canvas c,String s,float x,float y,int color){p.setColor(color);p.setTextSize(11);p.setTypeface(Typeface.MONOSPACE);c.drawText(s,x,y,p);}
    // Dibuja la escena en la pantalla.
    @Override protected void onDraw(Canvas c){super.onDraw(c);if(partida==null)return;float escala=Math.min(getWidth()/400f,getHeight()/260f);c.save();c.translate((getWidth()-400*escala)/2,(getHeight()-260*escala)/2);c.scale(escala,escala);
        DefensaCiudad d=partida.defensa;long t=SystemClock.uptimeMillis()-cambio;c.drawBitmap(fondo,null,new RectF(0,0,400,260),p);
        rect(c,0,0,400,30,0xCC142344);
        boolean derrota=d.fase==DefensaCiudad.DERROTA;
        float avance=t<450?(float)Math.sin(t/450f*Math.PI)*26:0;
        RectF robot=new RectF(12,55,185,226),enemigo=new RectF(215,66,392,226);
        if(d.ultimoAtacante==DefensaCiudad.DEXTER&&!derrota)robot.offset(avance,0);
        if(d.ultimoAtacante==DefensaCiudad.MONSTRUO&&!derrota)enemigo.offset(-avance,0);
        if(derrota){
            if(t<650){c.save();c.rotate((float)t/650*20,robot.centerX(),robot.bottom);robots.dibujar(c,d.robot,robot,true,t);c.restore();}
            else sprites.averia(c,d.robot,robot);
            if(t<1200){for(int i=0;i<8;i++){float a=i*.785f;float r=20+t/35f;rect(c,98+(float)Math.cos(a)*r,140+(float)Math.sin(a)*r,7,7,i%2==0?0xFFFFD166:0xFFFF793F);}}
            // Monkey vuela, golpea y celebra; el rival sale del campo tras el impacto.
            if(t<2800)sprites.monstruo(c,d.enemigo,enemigo);
            else if(t<3700){enemigo.offset((t-2800)*.4f,-(t-2800)*.15f);sprites.monstruo(c,d.enemigo,enemigo);}
            if(t>=1200){int pose=t<2400?0:t<3200?1:2;float x=t<2400?-90+(t-1200)*.22f:175;sprites.monkey(c,pose,new RectF(x,35,x+135,165));}
            texto(c,t<1200?"¡Robot averiado!":t<3200?"¡Monkey al rescate!":"Monkey ha salvado la ciudad",12,22,0xFFFFD166);
        }else{
            robots.dibujar(c,d.robot,robot,true,t);
            if(d.fase!=DefensaCiudad.VICTORIA||t<650){if(d.fase==DefensaCiudad.VICTORIA)enemigo.offset(t*.4f,-t*.1f);sprites.monstruo(c,d.enemigo,enemigo);}
            texto(c,d.fase==DefensaCiudad.VICTORIA?"CIUDAD A SALVO":d.fase==DefensaCiudad.SORTEO?"¿Quién atacará primero?":"DEFENSA DE LA CIUDAD",12,22,0xFFE2F1FF);
            if(d.ultimoAtacante!=0&&t<700)texto(c,"-"+(d.ultimoAtacante==DefensaCiudad.DEXTER?d.ataque(d.robot):d.ataqueEnemigo()),d.ultimoAtacante==DefensaCiudad.DEXTER?290:80,75-t/30f,0xFFFFD166);
        }
        c.restore();if(isShown())postInvalidateDelayed(80);
    }
}
