package com.actividad.proyectojuego;

// Dibuja los cuadros de diálogo sobre las escenas.

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.widget.LinearLayout;
import android.widget.TextView;

public class GloboDialogo extends LinearLayout {
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    // Colores de cada voz. El narrador usa un pergamino cálido con borde para destacar sobre el fondo crema.
    static final int NARRADOR_FONDO=0xFFFFE19A, NARRADOR_BORDE=0xFF9A5B12, NARRADOR_NOMBRE=0xFF8A4300, NARRADOR_TEXTO=0xFF3A2405;
    static final int OBJETIVO_FONDO=0xFFD3F4EA, OBJETIVO_BORDE=0xFF23876F, OBJETIVO_NOMBRE=0xFF136650, OBJETIVO_TEXTO=0xFF0F2E27;
    public GloboDialogo(Context context,Historia.Dialogo dialogo) {
        super(context); setOrientation(VERTICAL);
        boolean derecha=dialogo.voz==Historia.Voz.DEE_DEE;
        boolean personaje=derecha || dialogo.voz==Historia.Voz.DEXTER;
        boolean narrador=dialogo.voz==Historia.Voz.NARRADOR;
        int fondo=derecha?0xFFF6D8ED:personaje?0xFFDDEAF4:narrador?NARRADOR_FONDO:OBJETIVO_FONDO;
        int borde=personaje?0:narrador?NARRADOR_BORDE:OBJETIVO_BORDE;
        int texto=personaje?0xFF132039:narrador?NARRADOR_TEXTO:OBJETIVO_TEXTO;
        int colorNombre=derecha?0xFF7D2D65:personaje?0xFF205B77:narrador?NARRADOR_NOMBRE:OBJETIVO_NOMBRE;
        setBackground(new Fondo(fondo,borde,derecha,personaje));
        setPadding(dp(14),dp(10),dp(14),dp(personaje?22:12));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(dp(derecha?28:0),dp(8),dp(personaje&&!derecha?28:0),dp(2)); setLayoutParams(lp);
        TextView nombre=new TextView(context); nombre.setText(dialogo.voz.nombre); nombre.setTextSize(14);
        nombre.setTypeface(null,Typeface.BOLD); nombre.setTextColor(colorNombre); addView(nombre);
        TextView contenido=new TextView(context); contenido.setText(dialogo.texto); contenido.setTextSize(17); contenido.setTextColor(texto);
        contenido.setPadding(0,dp(5),0,0); contenido.setLineSpacing(dp(3),1); addView(contenido);
        // InterfazActivity no debe repintar estos textos: cada voz conserva sus propios colores.
        nombre.setTag(R.id.color_propio,true); contenido.setTag(R.id.color_propio,true);
    }
    private class Fondo extends Drawable {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG), trazo=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean derecha,cola;
        Fondo(int color,int borde,boolean derecha,boolean cola) {
            paint.setColor(color); this.derecha=derecha; this.cola=cola;
            trazo.setStyle(Paint.Style.STROKE); trazo.setStrokeWidth(dp(2)); trazo.setColor(borde);
        }
        @Override public void draw(Canvas c) {
            float w=getBounds().width(),h=getBounds().height(),base=h-(cola?dp(10):0);
            c.drawRoundRect(new RectF(0,0,w,base),dp(12),dp(12),paint);
            if(trazo.getColor()!=0) { float m=dp(1); c.drawRoundRect(new RectF(m,m,w-m,base-m),dp(11),dp(11),trazo); }
            if(cola) {
                float x=derecha?w-dp(22):dp(22); Path p=new Path();
                p.moveTo(x,base-dp(2)); p.lineTo(x,h); p.lineTo(x+(derecha?-dp(15):dp(15)),base-dp(2)); p.close(); c.drawPath(p,paint);
            }
        }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); trazo.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter f) { paint.setColorFilter(f); trazo.setColorFilter(f); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
