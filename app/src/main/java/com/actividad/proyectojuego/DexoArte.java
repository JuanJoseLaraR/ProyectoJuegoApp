package com.actividad.proyectojuego;

// Dibuja las piezas y formas del Dexo-transformer.
import android.graphics.*;
/** Silueta del Dexo-transformer: armadura clara, cabina violeta y grandes puños. */
public final class DexoArte {
 private static final Paint p=new Paint();
 private static void pol(Canvas c,int color,float...v){Path a=new Path();a.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)a.lineTo(v[i],v[i+1]);a.close();p.setColor(color);c.drawPath(a,p);}
 private static void r(Canvas c,int color,float x,float y,float w,float h){p.setColor(color);c.drawRect(x,y,x+w,y+h,p);}
 private static void junta(Canvas c,float x,float y){p.setColor(0xFF444553);c.drawCircle(x,y,12,p);p.setColor(0xFFBFB9BC);c.drawCircle(x,y,8,p);p.setColor(0xFFE4DAD2);c.drawCircle(x,y,4,p);}
 public static void dibujar(Canvas c,RectF d,int modo,float fase,SpriteRopa piloto,int ropa,int barba){
  c.save();c.translate(d.left,d.top);c.scale(d.width()/260,d.height()/260);
  // Piernas articuladas y pies de base ancha.
  for(int lado=0;lado<2;lado++){c.save();if(lado==1){c.translate(260,0);c.scale(-1,1);}
   pol(c,0xFF424554,99,119,128,125,111,181,101,224,37,239,39,224,67,210,78,160);
   pol(c,0xFFE7DDD6,101,125,122,129,106,178,94,216,49,229,46,224,74,215,83,163);
   junta(c,91,170);r(c,0xFFB59097,47,224,28,8);r(c,0xFFF6EAE0,55,221,3,12);r(c,0xFFF6EAE0,64,220,3,12);
   c.restore();}
  // Cabina y hombros.
  pol(c,0xFF414252,96,54,163,54,177,108,154,143,109,143,84,108);
  pol(c,0xFFE9DED7,99,59,160,59,171,108,150,138,111,138,90,107);
  r(c,0xFF4E3C67,109,67,45,49);r(c,0xFFB578C0,113,71,37,41);
  r(c,0xFFECD8A8,116,65,11,10);r(c,0xFFECD8A8,139,65,11,10);
  if(modo!=0&&piloto!=null)piloto.dibujar(c,ropa,new RectF(110,71,153,114),barba);
  for(int lado=0;lado<2;lado++){c.save();if(lado==1){c.translate(260,0);c.scale(-1,1);}
   boolean canon=modo==2&&lado==1;
   float angulo=modo==0?-45:modo==3&&lado==0?(float)Math.sin(fase*6.28)*18:modo==1?(float)Math.sin(fase*6.28)*8:0;
   c.rotate(angulo,94,79);
   pol(c,0xFF414252,94,65,80,63,48,47,42,18,13,13,9,53,27,68,67,96,91,97);
   pol(c,0xFFEADFD8,92,69,80,68,44,50,38,22,17,18,14,50,30,64,68,91,89,92);
   junta(c,67,77);
   if(canon){r(c,0xFF454958,-7,20,59,26);r(c,0xFFDED7D5,-4,23,53,20);r(c,0xFF39475A,-7,25,8,15);
    if(fase>0&&fase<.7f)pol(c,0x88A5EEFF,-8,24,-45,17,-56,30,-45,45,-8,39);}
   else {r(c,0xFF777080,19,24,18,2);r(c,0xFF777080,19,31,18,2);r(c,0xFF777080,19,38,18,2);r(c,0xFF777080,29,22,2,26);}
   c.restore();}
  c.restore();
 }
}
