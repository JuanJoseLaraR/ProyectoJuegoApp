package com.actividad.proyectojuego;

// Dibuja el núcleo y los detalles del Neurotomic Protocore.
import android.graphics.*;
public final class ProtocoreArte {
 private static final Paint p=new Paint();
 private static void r(Canvas c,int color,float x,float y,float w,float h){p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawRect(x,y,x+w,y+h,p);}
 public static void dibujar(Canvas c,RectF d,boolean activo,long tiempo){
  c.save();float escala=Math.min(d.width()/160,d.height()/280);c.translate(d.centerX()-80*escala,d.bottom-280*escala);c.scale(escala,escala);
  r(c,0xFF193D5B,21,251,118,19);r(c,0xFF548FAC,27,248,106,10);
  r(c,0xFF244E6D,55,160,50,88);r(c,0xFF68B2C4,62,166,13,77);
  r(c,0xFF244E6D,39,149,82,17);r(c,0xFF8CCED0,42,148,76,5);
  r(c,0xFF244E6D,50,19,60,13);r(c,0xFF8CCED0,54,18,52,5);r(c,0xFF386C80,72,0,16,19);
  float radio=activo?32+(float)Math.sin(tiempo/140.0)*4:24;
  p.setStyle(Paint.Style.FILL);p.setColor(activo?0x5534FF59:0x3334FF59);c.drawCircle(80,88,radio+15,p);p.setColor(activo?0xFF5DFF65:0xFF43AB65);c.drawCircle(80,88,radio,p);
  for(int i=0;i<3;i++){c.save();c.rotate(i*60+(activo?(tiempo%4000)*.09f:0),80,88);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(0xFFE0FFE7);c.drawOval(23,74,137,102,p);c.restore();}
  p.setStyle(Paint.Style.FILL);p.setColor(0xFFE0FFE7);c.drawCircle(80,88,5,p);
  if(activo)for(int i=0;i<6;i++){double a=i*Math.PI/3+tiempo/500.0;float x=80+(float)Math.cos(a)*58,y=88+(float)Math.sin(a)*58;r(c,0xFFB4FF7E,x-2,y-7,4,14);r(c,0xFFB4FF7E,x-7,y-2,14,4);}
  c.restore();
 }
}
