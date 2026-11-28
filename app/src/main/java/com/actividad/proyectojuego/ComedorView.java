package com.actividad.proyectojuego;

// Dibuja el comedor y a Dexter comiendo o bebiendo.

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Mesa interactiva con el mismo vestuario y los suministros comprados. */
public final class ComedorView extends View {
    private final Paint p=new Paint();private final SpriteRopa ropa;private Partida partida;
    private final Runnable fotograma=new Runnable(){public void run(){invalidate();if(isAttachedToWindow()&&isShown()&&partida!=null&&partida.comerHasta>System.currentTimeMillis())postDelayed(this,60);}};
    public ComedorView(Context c,Runnable tocar){super(c);ropa=new SpriteRopa(c);SpriteSuministros.cargar(c);setClickable(true);setFocusable(true);setContentDescription("Mesa del comedor. Toca para elegir un alimento comprado.");setOnClickListener(v->tocar.run());}
    public void mostrar(Partida valor){partida=valor;removeCallbacks(fotograma);invalidate();if(isShown())post(fotograma);}
    private void r(Canvas c,int color,float x,float y,float w,float h){p.setColor(color);c.drawRect(x,y,x+w,y+h,p);}
    // Dibuja la escena en la pantalla.
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);if(partida==null)return;float e=Math.min(getWidth()/256f,getHeight()/176f);c.save();c.translate((getWidth()-256*e)/2,(getHeight()-176*e)/2);c.scale(e,e);
        r(c,0xFF93939A,0,0,256,117);
        for(int y=0;y<4;y++)for(int x=0;x<8;x++)r(c,(x+y)%2==0?0xFFE9C95B:0xFFD49055,x*32,116+y*16,32,16);
        for(int x=0;x<200;x+=40){r(c,0xFFC7C9CD,x,76,39,41);r(c,0xFFEEF0EF,x+2,79,35,35);r(c,0xFFB5BAC1,x+2,88,35,1);r(c,0xFFE3B54E,x+28,94,3,4);}
        r(c,0xFFFAF8F0,0,72,206,5);
        for(int x=0;x<68;x+=34){r(c,0xFFDFE2E3,x,0,32,34);r(c,0xFFADB3B9,x+2,2,28,1);r(c,0xFFE8BA51,x+24,24,3,3);}
        r(c,0xFFDFE2E3,154,0,47,35);r(c,0xFFADB3B9,177,0,1,35);r(c,0xFFE8BA51,172,24,3,3);
        r(c,0xFF774F49,77,2,69,53);r(c,0xFFC4E3EA,81,5,61,46);r(c,0xFF986258,109,5,4,46);r(c,0xFF986258,81,27,61,4);
        r(c,0xFFB45059,73,0,14,57);r(c,0xFFB45059,137,0,14,57);
        for(int y=8;y<54;y+=17)for(int x:new int[]{76,140}){r(c,0xFFE9C864,x,y,7,3);r(c,0xFFE9C864,x+2,y-2,3,7);}
        r(c,0xFF777F88,97,73,28,3);r(c,0xFFCED5DC,110,60,3,13);r(c,0xFFCED5DC,110,60,10,3);
        r(c,0xFF7DB36A,89,65,5,7);r(c,0xFF9EC6D7,157,61,9,12);
        r(c,0xFF939CA7,204,5,49,115);r(c,0xFFF2F2ED,207,7,44,111);r(c,0xFFBCC3C8,207,45,44,3);r(c,0xFF9EA7AF,211,28,3,12);r(c,0xFF9EA7AF,211,58,3,21);
        r(c,0xFF794D4D,105,64,48,73);r(c,0xFFBF8772,109,68,40,65);
        boolean comer=partida.comerHasta>System.currentTimeMillis();long t=4000-(partida.comerHasta-System.currentTimeMillis());
        float rebote=comer?(float)Math.sin(t/130.0)*1.3f:0;
        ropa.dibujarEstado(c,new RectF(91,49+rebote,167,125+rebote),partida,System.currentTimeMillis());
        r(c,0xFF68413F,48,115,164,11);r(c,0xFFC68E65,45,109,170,12);r(c,0xFFE2B98D,49,109,162,3);
        r(c,0xFF775047,58,126,8,40);r(c,0xFF775047,195,126,8,40);
        p.setColor(0xFFE5EAE4);c.drawOval(111,112,151,122,p);p.setColor(0xFF97C6C0);c.drawOval(116,114,146,120,p);
        r(c,0xFFD9E2DF,100,112,2,10);r(c,0xFFD9E2DF,158,112,2,10);r(c,0xFFFAF0D6,169,113,15,7);
        if(comer){
            float avance=AnimacionComida.acercamiento(t);boolean bebida=AnimacionComida.bebida(partida.comidaActiva);
            float x=125+7*avance,y=107-28*avance;
            // Brazo y producto siguen la misma trayectoria; conserva la ropa elegida.
            p.setColor(0xFF302339);p.setStrokeWidth(6);c.drawLine(151,110,x+9,y+14,p);p.setStrokeWidth(3);p.setColor(0xFF9560B5);c.drawLine(151,110,x+9,y+14,p);
            int bocados=AnimacionComida.bocados(t);c.save();c.rotate(bebida?-22*avance:0,x+12,y+12);
            c.clipRect(x,y,x+24-(bebida?0:bocados*4),y+24);
            ProductoPixel.dibujar(c,partida.comidaActiva,new RectF(x,y,x+24,y+24),bocados);c.restore();
            r(c,0xFF9760B7,x+16,y+14,6,5);
            if(avance>.85f){p.setColor(0xFF3B2832);c.drawOval(140,92,145,94+(t/100%2)*2,p);if(!bebida){r(c,0xFFE8C57D,139,99,2,2);r(c,0xFFE8C57D,146,102,2,2);}}
            if(t>3400){p.setColor(0xFF7FE7BA);p.setTextSize(8);c.drawText("¡QUÉ RICO!",109,45,p);}
        }
        p.setTypeface(Typeface.MONOSPACE);p.setTextSize(7);p.setColor(0xFFF8EAC9);c.drawText(comer?"BUEN PROVECHO":"TOCA LA MESA",94,158,p);c.restore();
    }
    @Override protected void onDetachedFromWindow(){removeCallbacks(fotograma);super.onDetachedFromWindow();}
    @Override public void onVisibilityAggregated(boolean v){super.onVisibilityAggregated(v);if(fotograma!=null){removeCallbacks(fotograma);if(v)post(fotograma);}}
}
