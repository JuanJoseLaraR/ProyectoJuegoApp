package com.actividad.proyectojuego;

// Dibuja las máquinas especiales del laboratorio.
import android.graphics.*;
public final class EspecialArte {
 private static final Paint p=new Paint();
 private static void r(Canvas c,int color,float x,float y,float w,float h){p.setColor(color);c.drawRect(x,y,x+w,y+h,p);}
 private static void pol(Canvas c,int color,float...v){Path a=new Path();a.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)a.lineTo(v[i],v[i+1]);a.close();p.setColor(color);c.drawPath(a,p);}
 private static void texto(Canvas c,String s,float x,float y,int color,int size){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.MONOSPACE);c.drawText(s,x,y,p);}
 public static void dibujar(Canvas c,RectF d,boolean dream,boolean activo,long tiempo,SpriteRopa sprite,int ropa,int barba){
  c.save();c.translate(d.left,d.top);c.scale(d.width()/300,d.height()/280);
  if(dream){
   p.setColor(0xFF133A64);c.drawOval(22,0,278,70,p);p.setColor(0xFF091B36);c.drawOval(28,4,272,61,p);
   if(activo){pol(c,0x66FFE6A9,143,19,161,19,242,133,57,133);p.setColor(0xFFFFEDBC);c.drawCircle(151,27,13,p);p.setColor(0xFF091B36);c.drawCircle(157,22,12,p);
    for(int i=0;i<8;i++){float x=62+i*25,y=35+(i%3)*17;r(c,0xFFFAF1DC,x,y,2,6);r(c,0xFFFAF1DC,x-2,y+2,6,2);}}
   p.setColor(0xFFFFD477);c.drawOval(69,84,229,148,p);
   for(int x=80;x<220;x+=16)r(c,0xFFEDB85E,x,103,2,22);
   pol(c,0xFF204D80,55,119,244,119,218,204,199,242,102,242,81,204);
   pol(c,0xFF3C9AC9,61,122,237,122,221,170,78,170);
   pol(c,0xFF277DB2,81,174,218,174,201,230,100,230);
   r(c,0xFF132C4C,119,239,62,9);r(c,0xFF5DBBD4,91,253,119,5);
   texto(c,"DREAM MACHINE",72,146,0xFF102E51,16);
   r(c,0xFF153754,51,137,18,24);r(c,0xFF1C4265,234,137,16,24);
   if(activo){texto(c,"Z z z",124,197,0xFFF3E9AF,20);texto(c,"SUEÑO EN CURSO",77,275,0xFFBEEEF0,14);}
  }else{
   for(int x:new int[]{45,245}){pol(c,0xFF1C2832,x,0,x+12,0,x+5,41,x-10,65,x-20,60,x-6,35);r(c,0xFF9BA6A4,x-8,32,12,7);}
   pol(c,0xFF26333C,87,40,212,40,252,249,48,249);
   pol(c,0xFF7B8079,92,45,207,45,243,242,57,242);
   pol(c,0xFF3E505A,99,53,201,53,218,125,83,125);
   texto(c,"CLONE",108,76,0xFFA0C7DB,22);texto(c,"O",145,97,0xFFA0C7DB,20);texto(c,"MATIC",109,120,0xFFA0C7DB,22);
   r(c,0xFF30393D,80,132,142,105);
   if(!activo){r(c,0xFFA4A596,84,136,65,97);r(c,0xFF8E9488,151,136,67,97);r(c,0xFF8CCBDD,143,187,14,12);}
   else{
    r(c,0xFFBDDADE,92,140,118,92);
    for(int i=0;i<3;i++){float salto=(float)Math.sin(tiempo/180.0+i)*3;sprite.dibujar(c,ropa,new RectF(90+i*34,167+salto,144+i*34,225+salto),barba);}
   }
   pol(c,0xFF3F5058,43,181,66,183,56,232,21,224);pol(c,0xFF3F5058,234,183,266,181,281,224,244,232);
   for(int i=0;i<4;i++){r(c,new int[]{0xFFC58F68,0xFF8DC0D3,0xFF9BB789,0xFFBA99B7}[i],250+i*5,199,4,8);}
   texto(c,activo?"CLONES TEMPORALES":"CLONE-O-MATIC",65,273,0xFFC4E4EB,14);
  }
  c.restore();
 }
}
