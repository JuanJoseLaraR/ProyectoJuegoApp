package com.actividad.proyectojuego;

// Dibuja los movimientos de las máquinas cuando se usan.
import android.content.Context;
import android.graphics.*;

/** Secuencias visuales que conservan la silueta de los inventos aprobados. */
public final class AnimacionInventos {
 private final SpriteRopa actor;private final Paint tinta=new Paint();private boolean caraAnterior;
 public AnimacionInventos(Context c){actor=new SpriteRopa(c);tinta.setAntiAlias(false);}
 private void pixel(Canvas c,float x,float y,float w,float h,int color){tinta.setColor(color);tinta.setStyle(Paint.Style.FILL);c.drawRect(x,y,x+w,y+h,tinta);}
 private void parte(Canvas c,SpritesInventos s,int id,RectF zona,float dx,float dy,float grados,float px,float py){c.save();c.translate(dx,dy);c.rotate(grados,px,py);c.clipRect(zona);s.dibujar(c,id,new RectF(0,0,100,100),false,0);c.restore();}
 private void persona(Canvas c,Partida p,float x,float y,float tam,boolean anterior){int barba=anterior?p.barbatron.anterior():p.barbatron.estilo();actor.dibujar(c,p.vestuario.cuadro(false),new RectF(x-tam/2,y-tam,x+tam/2,y),barba,caraAnterior?!p.proyectos.caraTransformada():p.proyectos.caraTransformada());}
 public void dibujar(Canvas c,SpritesInventos s,Partida p,int id,RectF destino,long ahora){
  float t=SecuenciaInvento.progreso(p,id,ahora);
  if(t<0){s.dibujar(c,id,destino,false,ahora);return;}
  caraAnterior=id==15&&t<.55f;
  float ratio=id==9||id==10?4f/3:id==11?1.546667f:id==12?1.093333f:1;
  float h=Math.min(destino.height(),destino.width()/ratio),w=h*ratio;
  c.save();c.translate(destino.centerX()-w/2,destino.bottom-h);c.scale(w/100,h/100);
  float medio=(float)Math.sin(Math.PI*Math.max(0,Math.min(1,(t-.12f)/.76f)));
  float marcha=(float)Math.sin(t*Math.PI*12)*medio;
  boolean robot=id==1||id==5||id==6||id==13;
  if(robot){
   // Los atlas no tienen articulaciones independientes. Mover rectángulos
   // amputaba hombros y piernas; el balanceo conserva la silueta completa.
   c.save();c.translate(marcha*1.5f,-Math.abs(marcha));c.rotate(marcha,50,95);
   s.dibujar(c,id,new RectF(0,0,100,100),t>=.2f&&t<=.8f,ahora);
   if(id!=13&&t>=.2f&&t<=.8f)persona(c,p,50,35,16,false);
   c.restore();
   if(id==1&&p.dexo.estilo()==2&&t>.35f&&t<.7f)for(int n=0;n<5;n++)pixel(c,77+n*4,42,2,2,n%2==0?0xFFEF9CFF:0xFFA2F8FF);
  }else if(id==0||id==15){
   // El casco, los espejos y el soporte pertenecen a una sola ilustración.
   // Recortar la mitad superior arrastraba también tubos y paneles.
   s.dibujar(c,id,new RectF(0,0,100,100),false,0);
   float entrada=t<.2f?t/.2f:t>.8f?(1-t)/.2f:1;
   float suelo=id==0?72:94;
   persona(c,p,12+entrada*39,98-entrada*(98-suelo),28,id==0&&t<.55f);
   if(t>.3f&&t<.65f){
    tinta.setColor(0x4497F9EF);c.drawRect(38,suelo-28,65,suelo-6,tinta);
    for(int i=0;i<5;i++)pixel(c,37+i*6,suelo-26+(i+(int)(t*80))%4*4,2,2,0xFFB2FFF4);
   }
  }else if(id==3){
   RectF izq=new RectF(27,32,50,95),der=new RectF(50,32,73,95);
   c.save();c.clipRect(izq,Region.Op.DIFFERENCE);c.clipRect(der,Region.Op.DIFFERENCE);s.dibujar(c,id,new RectF(0,0,100,100),false,0);c.restore();
   pixel(c,28,33,44,60,0xFF1C5261);float apertura=t<.2f?1:t>.64f?Math.min(1,(t-.64f)/.15f):0;
   if(t<.65f)persona(c,p,50,87,30,false);
   parte(c,s,id,izq,-apertura*16,0,0,0,0);parte(c,s,id,der,apertura*16,0,0,0,0);
   if(t>.68f)for(int i=0;i<3;i++)persona(c,p,30+i*22,94,23,false);
  }else{
   c.save();
   if(id==9)c.translate(marcha*5,0);
   if(id==10||id==11){c.translate(marcha*4,-medio*12);c.rotate(marcha*5,50,50);}
   if(id==14)c.rotate(marcha*12,50,95);
   if(id==12)c.rotate(marcha*4,50,90);
   c.scale(1,ratio);s.dibujar(c,id,new RectF(0,0,100,100/ratio),true,ahora);c.restore();
  }
  if(id==2&&t>.2f&&t<.8f){
   tinta.setColor(0x5579C9FF);Path luz=new Path();luz.moveTo(50,28);luz.lineTo(12,0);luz.lineTo(88,0);luz.close();c.drawPath(luz,tinta);
   for(int i=0;i<7;i++){float x=20+(i*13)%65,y=4+(i*7)%19;pixel(c,x,y,2,6,0xFFFFE395);pixel(c,x-2,y+2,6,2,0xFFFFE395);}
   tinta.setColor(0xFFFFE395);c.drawCircle(49,12,7,tinta);tinta.setColor(0xFF365884);c.drawCircle(52,10,6,tinta);
  }
  if(id==4){for(int n=0;n<9;n++){double ang=t*30+n*2.4;pixel(c,50+(float)Math.cos(ang)*29,55+(float)Math.sin(ang)*24,2,2,0xFFB8FF7B);}}
  if(id==6&&t>.2f&&t<.78f)pixel(c,46,22,8,5,(int)(t*70)%2==0?0xFFA6FFFF:0xFF45C8F4);
  if(id==7&&t>.2f&&t<.85f){tinta.setStyle(Paint.Style.STROKE);tinta.setStrokeWidth(2);tinta.setColor(0xFFB6C7FF);for(int i=0;i<3;i++)c.drawOval(new RectF(26+i*5,26+i*5,74-i*5,88-i*5),tinta);tinta.setStyle(Paint.Style.FILL);}
  if(id==12&&t>.2f&&t<.8f){tinta.setColor(0xFFD9FFFF);tinta.setTextSize(7);c.drawText("¡HOLA, DEXTER!",4,12,tinta);}
  if(id==14&&t>.3f&&t<.7f)pixel(c,62,25+medio*28,6,5,0xFFC1C7CB);
  // Entrada y salida conservan el personaje aprobado; los pilotos incorporados al atlas no se redibujan.
  if(id!=0&&id!=15&&SecuenciaInvento.piloto(id)&&(t<.2f||t>.8f)){
   float f=t<.2f?t/.2f:(1-t)/.2f;persona(c,p,10+f*40,98-f*15,20,id==0&&t<.2f);
  }
  c.restore();
 }
}
