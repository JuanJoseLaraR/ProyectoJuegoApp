package com.actividad.proyectojuego;

// Dibuja productos con formas de estilo pixel art.
import android.graphics.*;
/** Cada producto tiene identidad propia; la mano y el producto se animan por separado. */
public final class ProductoPixel {
 private static final Paint p=new Paint();
 private static void r(Canvas c,int color,float x,float y,float w,float h){p.setColor(color);c.drawRect(x,y,x+w,y+h,p);}
 public static boolean nuevo(String id){return !id.equals("sandwich")&&!id.equals("batido")&&!id.equals("jabon")&&!id.equals("botiquin");}
 public static void dibujar(Canvas c,String id,RectF destino,int consumido){
  c.save();c.translate(destino.left,destino.top);c.scale(destino.width()/24,destino.height()/24);
  if(id.equals("placa_dexo")){r(c,0xFF334052,3,4,18,17);r(c,0xFFE3D7D2,5,6,14,13);r(c,0xFFAFB3C4,7,8,2,9);r(c,0xFFAFB3C4,16,8,1,9);}
  else if(id.equals("nucleo_dexo")){r(c,0xFF303849,4,3,16,19);r(c,0xFFAA70B9,6,5,12,15);r(c,0xFFD9EBBB,10,9,4,7);}
  else if(id.equals("motor_barba")||id.equals("servo_dexo")){r(c,0xFF253B54,3,7,18,12);r(c,0xFF80ABA9,5,8,12,10);r(c,0xFFE5C279,17,11,6,4);for(int x=6;x<16;x+=3)r(c,0xFF365267,x,9,1,8);}
  else if(id.equals("espejo_barba")){p.setColor(0xFF294659);c.drawOval(4,2,20,22,p);p.setColor(0xFFBCDDE5);c.drawOval(6,4,18,20,p);r(c,0xFFF0F5E9,10,7,2,9);}
  else if(id.equals("cartucho_barba")){r(c,0xFF23384B,5,4,14,18);r(c,0xFFECDBAF,7,6,10,14);r(c,0xFFE77C24,7,11,10,5);r(c,0xFF759B8C,8,1,8,5);}
  else if(id.equals("sandwich")){r(c,0xFF563734,2,7,20,13);r(c,0xFFECC37A,3,7,18,4);r(c,0xFF70AA53,3,11,18,2);r(c,0xFFCA6553,3,13,18,2);r(c,0xFFFFDC85,3,15,18,3);r(c,0xFFB87B44,3,18,18,2);}
  else if(id.equals("fruta")){r(c,0xFF6C9E46,11,2,3,5);r(c,0xFFED6E53,4,7,16,13);r(c,0xFFFFB781,6,8,3,6);}
  else{
   int color=id.equals("chispa")||id.equals("esencia")?0xFFFFC851:id.equals("total")||id.equals("vitaminas")?0xFFB88BFF:id.equals("nutribatido")?0xFF83DC9B:0xFFEF99C1;
   r(c,0xFF253B54,7,3,10,4);r(c,0xFFC3DCE2,5,7,14,15);r(c,color,7,10+consumido*2,10,10-consumido*2);r(c,0xFFF1F8DE,9,13,6,4);r(c,0xFFE9FFFF,6,8,2,10);
   if(id.equals("batido")||id.equals("nutribatido")){r(c,0xFFECFAF5,13,0,2,11);r(c,0xFFECFAF5,13,0,6,2);}
   else {r(c,color,8,2,8,3);r(c,0xFF354D64,11,13,2,4);r(c,0xFF354D64,10,14,4,2);}
  }c.restore();
 }
}
