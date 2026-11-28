package com.actividad.proyectojuego;

// Dibuja las barras y números de las necesidades.

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** HUD compacto: valor, color e icono, sin depender sólo del color. */
public final class PanelNecesidades extends View {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private double[] valores={100,100,100,100,100};
 private final String[] nombres={"Comida","Ánimo","Energía","Higiene","Salud"};
 private final String[] iconos={"●","♥","ϟ","✦","+"};
 private final int[] colores={0xFFFFC468,0xFFCBA6FF,0xFF65E5BA,0xFF78CEFF,0xFFFF8EA6};
 public PanelNecesidades(Context c){super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
 public void mostrar(Partida partida){valores=partida.personaje.necesidades.valores();StringBuilder s=new StringBuilder("Necesidades. ");for(int i=0;i<5;i++)s.append(nombres[i]).append(' ').append(Math.round(valores[i])).append(" de 100. ");setContentDescription(s);invalidate();}
 // Dibuja la escena en la pantalla.
 @Override protected void onDraw(Canvas c){super.onDraw(c);float d=getResources().getDisplayMetrics().density,w=getWidth(),h=getHeight();float gap=6*d,cw=(w-gap*2)/3,ch=(h-gap)/2;
  for(int i=0;i<5;i++){float x=(i%3)*(cw+gap),y=(i/3)*(ch+gap);p.setShader(null);p.setColor(0xFFE8D9F1);c.drawRoundRect(x,y,x+cw,y+ch,4*d,4*d,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2*d);p.setColor(0xFF68428B);c.drawRoundRect(x+d,y+d,x+cw-d,y+ch-d,4*d,4*d,p);p.setStyle(Paint.Style.FILL);p.setColor(colores[i]);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setTextSize(16*d);c.drawText(iconos[i],x+9*d,y+21*d,p);p.setTextSize(11*d);p.setColor(0xFF302439);c.drawText(nombres[i],x+27*d,y+20*d,p);p.setTextSize(13*d);c.drawText(Math.round(valores[i])+"",x+10*d,y+39*d,p);
   float l=x+35*d,r=x+cw-10*d,t=y+31*d;p.setColor(0xFFBFB0CA);c.drawRoundRect(l,t,r,t+8*d,4*d,4*d,p);float end=l+(r-l)*(float)Math.max(0,Math.min(100,valores[i]))/100;
   if(end>l){p.setShader(new LinearGradient(l,t,r,t,colores[i],0xFFFFF4D8,Shader.TileMode.CLAMP));c.drawRoundRect(l,t,end,t+8*d,4*d,4*d,p);p.setShader(null);}
  }
  float x=2*(cw+gap),y=ch+gap;p.setColor(0xFF68428B);p.setTextSize(11*d);p.setTypeface(Typeface.DEFAULT);c.drawText("TU PEQUEÑO",x+6*d,y+20*d,p);c.drawText("GENIO",x+6*d,y+37*d,p);
 }
}
