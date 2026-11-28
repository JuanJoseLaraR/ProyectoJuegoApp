package com.actividad.proyectojuego;

// Dibuja las bases y espacios donde se presentan los inventos.
import android.content.Context;
import android.graphics.*;
import java.io.*;

/** Mobiliario de exhibición separado de las máquinas: las siluetas se conservan. */
final class ExhibidoresLaboratorio {
 private static Bitmap atlas;
 private final Paint p=new Paint();
 ExhibidoresLaboratorio(Context c){
  if(atlas==null)try(InputStream in=c.getAssets().open("exhibidores_laboratorio.png")){
   BitmapFactory.Options o=new BitmapFactory.Options();o.inScaled=false;o.inSampleSize=2;
   atlas=BitmapFactory.decodeStream(in,null,o);if(atlas==null)throw new IOException("Atlas vacío");
  }catch(IOException e){throw new IllegalStateException("Faltan exhibidores",e);}
  p.setFilterBitmap(false);p.setAntiAlias(false);
 }
 private int tipo(int id){return id==8?2:id==16?3:id==12?4:id==9||id==10||id==11?5:id==1||id==5||id==6||id==13?0:1;}
 void fondo(Canvas c,int id,RectF sitio){
  int n=tipo(id);float ancho=id==8?155:id==16?150:id==12?112:Math.min(220,Math.max(125,sitio.width()*.85f));
  float apoyo=n==2?.65f:n==3?.70f:n==4?.27f:.72f;
  float top=sitio.bottom-ancho*apoyo;
  Rect src=new Rect((n%3)*atlas.getWidth()/3,(n/3)*atlas.getHeight()/2,(n%3+1)*atlas.getWidth()/3,(n/3+1)*atlas.getHeight()/2);
  c.drawBitmap(atlas,src,new RectF(sitio.centerX()-ancho/2,top,sitio.centerX()+ancho/2,top+ancho),p);
 }
 void rotulo(Canvas c,int id,RectF sitio,boolean activo){
  float ancho=Math.max(100,Math.min(180,sitio.width()));
  float y=Math.min(301,sitio.bottom+(id==8?61:id==12?88:48));
  float x=sitio.centerX()-ancho/2;
  p.setColor(0xFF172D45);c.drawRect(x,y,x+ancho,y+15,p);
  p.setColor(activo?0xFFFFD36D:0xFF86EBD5);c.drawRect(x+3,y+5,x+7,y+9,p);
  p.setTextSize(8);p.setTypeface(Typeface.MONOSPACE);String texto=CatalogoInventos.NOMBRES[id];
  if(p.measureText(texto)>ancho-17)p.setTextSize(7);
  p.setColor(0xFFE4F5F4);c.drawText(texto,x+11,y+10,p);
 }
}
