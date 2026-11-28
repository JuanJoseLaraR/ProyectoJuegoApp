package com.actividad.proyectojuego;

// Dibuja formas de la máquina de barbas y sus accesorios.
import android.graphics.*;
/** Máquina por capas: plataforma, espejos, silla, poste y cúpula móvil. */
public final class BarbatronArte {
 private static final Paint p=new Paint();
 private static void rect(Canvas c,int color,float x,float y,float w,float h){p.setColor(color);c.drawRect(x,y,x+w,y+h,p);}
 private static void forma(Canvas c,int color,float...v){Path a=new Path();a.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)a.lineTo(v[i],v[i+1]);a.close();p.setColor(color);c.drawPath(a,p);}
 public static void maquina(Canvas c,RectF d,float fase){
  c.save();c.translate(d.left,d.top);c.scale(d.width()/300,d.height()/260);
  forma(c,0xFF172D3D,20,251,45,157,250,157,280,251);
  forma(c,0xFF73A6A1,27,246,50,165,245,165,271,246);
  rect(c,0xFF1D374A,45,154,210,10);
  rect(c,0xFF283F57,64,185,57,55);rect(c,0xFF5977AA,68,189,49,47);
  for(int x=77;x<115;x+=12)rect(c,0xFF78B1B7,x,189,2,47);
  for(int y=200;y<235;y+=12)rect(c,0xFF78B1B7,68,y,49,2);
  forma(c,0xFF253A4B,125,243,143,193,157,193,146,243);
  rect(c,0xFFDCEDD9,218,177,17,63);
  for(int y=179;y<232;y+=16)forma(c,0xFFCB4F4E,218,y+8,235,y,235,y+7,218,y+15);
  rect(c,0xFF344858,213,171,27,6);rect(c,0xFF344858,213,240,27,6);
  for(int x=142;x<202;x+=20){rect(c,0xFF1C3546,x,227,12,9);rect(c,0xFFD8CC7C,x+3,229,6,4);}
  rect(c,0xFF263E50,36,94,231,5);
  for(int i=0;i<4;i++){
   float x=30+i*66,y=70-(i==1||i==2?12:0);
   p.setColor(0xFF193242);c.drawOval(x,y,x+45,y+58,p);
   p.setColor(0xFFB9D8DD);c.drawOval(x+4,y+4,x+41,y+54,p);
   forma(c,0xFFDEECEB,x+11,y+43,x+31,y+11,x+35,y+17,x+15,y+49);
  }
  rect(c,0xFF263D4F,127,117,43,33);rect(c,0xFFB3C0AA,132,121,32,24);
  rect(c,0xFF23374B,112,145,77,8);rect(c,0xFFA8BAB3,115,145,71,4);
  rect(c,0xFF263D4F,146,152,8,10);
  float descenso=fase>0?(float)Math.sin(Math.PI*fase)*48:0;
  rect(c,0xFF253E45,146,0,8,18+descenso);
  p.setColor(0xFF233C42);c.drawOval(105,13+descenso,195,55+descenso,p);
  p.setColor(0xFF648F69);c.drawOval(109,16+descenso,191,51+descenso,p);
  rect(c,0xFF2C534B,106,37+descenso,88,5);
  if(fase>0){forma(c,0x5587F8D5,120,49+descenso,180,49+descenso,201,150,101,150);rect(c,0xFFDAF9AD,145,48+descenso,10,5);}
  c.restore();
 }
 public static void barba(Canvas c,RectF d,int estilo){
  if(estilo==0)return;
  c.save();c.translate(d.left,d.top);c.scale(d.width()/100,d.height()/100);
  // Rostro del atlas aprobado: boca bajo la punta de la nariz.
  if(estilo==1){
   forma(c,0xFF422C26,48,56,64,55,69,60,69,72,62,72,61,63,55,63,54,72,47,72,45,62);
   forma(c,0xFFF0781D,49,58,63,57,67,61,67,70,64,70,63,61,53,61,52,70,49,70,47,62);
  }else if(estilo==2){
   forma(c,0xFF422C26,53,60,63,60,66,66,61,73,54,70,50,65);
   forma(c,0xFFF0781D,54,62,62,62,63,66,60,70,55,68,53,65);
   rect(c,0xFFBD551C,28,49,5,10);rect(c,0xFFF0781D,29,49,3,8);
  }else{
   forma(c,0xFF422C26,32,54,43,57,53,57,64,54,73,58,76,64,69,67,73,72,62,73,60,79,52,75,46,78,43,73,33,73,37,67,29,64);
   forma(c,0xFFF0781D,34,57,45,60,55,60,64,57,71,60,73,63,66,65,69,70,60,70,58,75,52,72,47,75,45,70,37,70,40,65,33,62);
   rect(c,0xFFB6491B,51,63,12,2);
  }
  c.restore();
 }
}
