package com.actividad.proyectojuego;

// Carga y dibuja los inventos, incluidos sus estados de reparación.

import android.content.Context;
import android.graphics.*;
import java.io.*;

/** Atlas de sprites: coordenadas normalizadas, proporción conservada y sin suavizado. */
public final class SpritesInventos {
 private static Bitmap maquinas,robots,timmy,vehiculos,companeros,monkey;
 private final Paint paint=new Paint();private final AnimacionInventos animacion;private final SpritesCompaneros companerosAnimados;
 public SpritesInventos(Context context){contexto=context.getApplicationContext();cargar(context);animacion=new AnimacionInventos(context);companerosAnimados=new SpritesCompaneros(context);paint.setFilterBitmap(false);paint.setAntiAlias(false);}
 private static Bitmap leer(Context c,String archivo){try(InputStream in=c.getAssets().open(archivo)){BitmapFactory.Options o=new BitmapFactory.Options();o.inScaled=false;o.inSampleSize=2;Bitmap b=BitmapFactory.decodeStream(in,null,o);if(b==null)throw new IOException(archivo);return b;}catch(IOException e){throw new IllegalStateException("No se pudo cargar "+archivo,e);}}
 private static synchronized void cargar(Context c){if(maquinas==null)maquinas=leer(c,"maquinas_limpias.png");if(robots==null)robots=leer(c,"robots_pixel.png");if(timmy==null)timmy=leer(c,"timmy_pixel.png");if(vehiculos==null)vehiculos=leer(c,"vehiculos_pixel.png");if(companeros==null)companeros=leer(c,"companeros_pixel.png");if(monkey==null)monkey=leer(c,"monkey_pixel.png");}
 private SpritesDefensa defensa;
 private Context contexto;
 public void dibujar(Canvas c,int id,RectF destino,Partida partida,long ahora){
  if(partida.defensa.reparando(id,ahora)){
   if(defensa==null)defensa=new SpritesDefensa(contexto);
   defensa.averia(c,id,destino);paint.setColor(0xFF16283D);c.drawRect(destino.left,destino.bottom-17,destino.right,destino.bottom,paint);
   paint.setColor(0xFFFFD166);paint.setTextSize(10);c.drawText("REPARANDO "+DefensaCiudad.reloj(partida.defensa.restante(id,ahora)),destino.left+4,destino.bottom-4,paint);return;
  }
  animacion.dibujar(c,this,partida,id,destino,ahora);
 }
 public void dibujar(Canvas c,int id,RectF destino,boolean activo,long tiempo){
  CatalogoInventos.validar(id);Bitmap b;Rect src;
  if(id==16||id==8&&activo){companerosAnimados.dibujar(c,id,destino,activo,tiempo);return;}
  if(id<=4||id==15){b=maquinas;int n=id==15?5:id;int col=n%3,fila=n/3;src=new Rect(col*b.getWidth()/3,fila*b.getHeight()/2,(col+1)*b.getWidth()/3,(fila+1)*b.getHeight()/2);}
  else if(id>=5&&id<=7){b=robots;int n=id-5;src=new Rect(n*b.getWidth()/3,0,(n+1)*b.getWidth()/3,b.getHeight());}
  else if(id==8||id==16){b=id==8?timmy:monkey;int n=activo&&(tiempo/700)%2==1?1:0;src=new Rect(n*b.getWidth()/2,0,(n+1)*b.getWidth()/2,b.getHeight());}
  else if(id>=9&&id<=12){b=vehiculos;float[][] cortes={{0,0,.5f,.5f},{.5f,0,1,.5f},{0,.5f,.58f,1},{.59f,.5f,1,1}};float[] q=cortes[id-9];src=new Rect((int)(q[0]*b.getWidth()),(int)(q[1]*b.getHeight()),(int)(q[2]*b.getWidth()),(int)(q[3]*b.getHeight()));}
  else if(id==13||id==14){b=companeros;int n=id-13;src=new Rect(n*b.getWidth()/3,0,(n+1)*b.getWidth()/3,b.getHeight());}
  else return;
  float ratio=Math.min(destino.width()/src.width(),destino.height()/src.height());
  float w=src.width()*ratio,h=src.height()*ratio;
  RectF d=new RectF(destino.centerX()-w/2,destino.bottom-h,destino.centerX()+w/2,destino.bottom);
  c.save();
  if(id==10 && !activo){naveAterrizada(c,b,src,d);c.restore();return;}
  boolean estacionado=!activo&&(id==9||id==11||id==13);
  if(estacionado){
   c.save();
   float[] cabina=id==9?new float[]{.431f,.177f,.701f,.482f}:id==11?new float[]{.375f,.19f,.557f,.45f}:new float[]{.444f,.178f,.682f,.307f};
   c.clipRect(d.left+d.width()*cabina[0],d.top+d.height()*cabina[1],d.left+d.width()*cabina[2],d.top+d.height()*cabina[3],Region.Op.DIFFERENCE);
   c.drawBitmap(b,src,d,paint);c.restore();
  }else c.drawBitmap(b,src,d,paint);
  if(estacionado){
   // Cristal de la cabina cerrada en el fotograma de estacionamiento.
   c.translate(d.left,d.top);c.scale(d.width()/100,d.height()/100);
   Path cristal=new Path();
   if(id==9){cristal.moveTo(40,23);cristal.lineTo(55,24);cristal.lineTo(69,47);cristal.lineTo(46,40);}
   else if(id==11){cristal.moveTo(38,38);cristal.lineTo(49,38);cristal.lineTo(53,44);cristal.lineTo(40,44);}
   else{cristal.moveTo(46,19);cristal.lineTo(67,19);cristal.lineTo(69,30);cristal.lineTo(46,30);}
   cristal.close();paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);paint.setColor(0xFF202737);c.drawPath(cristal,paint);paint.setStyle(Paint.Style.FILL);paint.setColor(0xFF547C91);c.drawPath(cristal,paint);paint.setColor(0xFFFFFFFF);
  }
  c.restore();
 }
 private void naveAterrizada(Canvas c,Bitmap atlas,Rect origen,RectF d){
  c.translate(d.left,d.top);c.scale(d.width()/100f,d.height()/100f);
  RectF fuselaje=new RectF(0,0,100,100);
  Path ala=new Path();
  ala.moveTo(39,46);ala.lineTo(89,0);ala.lineTo(100,0);
  ala.lineTo(90,27);ala.lineTo(72,51);ala.lineTo(52,61);ala.lineTo(40,61);ala.close();
  c.save();c.clipPath(ala,Region.Op.DIFFERENCE);c.drawBitmap(atlas,origen,fuselaje,paint);c.restore();
  c.save();c.rotate(31,43,55);c.clipPath(ala);c.drawBitmap(atlas,origen,fuselaje,paint);c.restore();
 }
}
