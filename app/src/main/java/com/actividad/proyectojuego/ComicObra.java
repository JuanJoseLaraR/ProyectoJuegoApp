package com.actividad.proyectojuego;

// Muestra las viñetas de Dexter construyendo un invento.

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import androidx.appcompat.app.AlertDialog;

final class ComicObra extends View {
 private final Partida partida;
 private final int id;
 private final SpriteRopa actor;
 private final Bitmap personaje;
 private final Bitmap poses;
 private final SpritesInventos sprites;
 private final SpriteObra obra;
 private final Paint p=new Paint();
 private final long inicio=SystemClock.uptimeMillis();

 private ComicObra(Context c,Partida partida,int id){
  super(c);this.partida=partida;this.id=id;actor=new SpriteRopa(c);sprites=new SpritesInventos(c);obra=new SpriteObra(c);
  Bitmap hoja;
  try(java.io.InputStream entrada=c.getAssets().open("poses_comic.png")){
   hoja=BitmapFactory.decodeStream(entrada);
  }catch(java.io.IOException e){hoja=null;}
  poses=hoja;
  personaje=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);
  actor.dibujar(new Canvas(personaje),partida.vestuario.cuadro(false),new RectF(0,0,64,64),partida.barbatron.estilo(),partida.proyectos.caraTransformada());
  p.setFilterBitmap(false);
  setContentDescription("Dexter ajusta las piezas, suelda el bastidor y presenta el proyecto terminado.");
 }
 static void mostrar(Context c,Partida partida,int id){
  new AlertDialog.Builder(c).setTitle(CatalogoInventos.NOMBRES[id]).setView(new ComicObra(c,partida,id)).setPositiveButton("Continuar",null).show();
 }
 @Override protected void onMeasure(int w,int h){
  int ancho=MeasureSpec.getSize(w);setMeasuredDimension(ancho,Math.min(Math.round(ancho*1.25f),Math.round(getResources().getDisplayMetrics().heightPixels*.65f)));
 }
 private void bloque(Canvas c,int color,int x,int y,int w,int h){
  p.setColor(color);c.drawRect(x,y,x+w,y+h,p);
 }
 // Cada carácter ocupa un píxel lógico del mismo tamaño que el guante.
 private void pieza(Canvas c,int x,int y,String[] filas){
  for(int j=0;j<filas.length;j++)for(int i=0;i<filas[j].length();i++){
   char k=filas[j].charAt(i);if(k=='.')continue;
   int color=k=='#'?0xFF182538:k=='s'?0xFF899EAF:k=='l'?0xFFD1E6E7:k=='b'?0xFF395877:k=='g'?0xFFD79844:k=='f'?0xFFFFDE75:0xFF8CE5ED;
   bloque(c,color,x+i,y+j,1,1);
  }
 }
 private static final String[] LLAVE={
  "...........##..##","..........#ls##s#","..........#lsssl#","..........#ssss#",
  ".........#ssl##.","........#ssl#...",".......#ssl#....","......#ssl#.....",
  ".....#ssl#......","....#ssl#.......","...#ssl#........","...#ss#.........","....##.........."
 };
 private static final String[] SOPLETE={
  ".............##.....","...........##gg##...",".........##gg##ll#..",".......##gg##..#lc#.",
  ".....##ss##.....#cc#","....#bsss#.......#cc","...#bbss#.........#c","..#bbss#............",
  ".#gbss#.............",".#ggs#..............","..###..............."
 };
 private void pose(Canvas c,int indice,RectF destino){
  // Márgenes transparentes de la hoja aprobada de 1983 por 793.
  int[][] cajas={{75,177,600,643},{710,177,1260,644},{1388,154,1860,642}};
  int[] q=cajas[indice];
  Rect origen=new Rect(q[0]*poses.getWidth()/1983,q[1]*poses.getHeight()/793,
                       q[2]*poses.getWidth()/1983,q[3]*poses.getHeight()/793);
  float escala=Math.min(destino.width()/origen.width(),destino.height()/origen.height());
  float w=origen.width()*escala,h=origen.height()*escala;
  p.setColor(0xFFFFFFFF);
  c.drawBitmap(poses,origen,new RectF(destino.centerX()-w/2,destino.bottom-h,destino.centerX()+w/2,destino.bottom),p);
 }
 private void taller(Canvas c,int fase,long tiempo){
  int borde=0xFF182538;
  bloque(c,0xFF263F60,0,53,232,13);
  bloque(c,borde,72,48,57,6);bloque(c,0xFF7595A5,73,48,55,2);
  bloque(c,borde,76,54,5,12);bloque(c,borde,121,54,5,12);
  bloque(c,borde,82,34,32,14);bloque(c,0xFF53758B,84,36,28,10);
  bloque(c,0xFFB1CBD0,85,36,23,2);bloque(c,0xFF304D66,91,40,14,4);
  pieza(c,84,31,new String[]{"..###..",".#lll#.","#ssbss#",".#sss#.","..###.."});
  // Ocultar sólo la mano delantera en reposo. La manga y el guante de la
  // pose salen del mismo cuadro que el cuerpo, incluso con otro vestuario.
  RectF cuerpo=new RectF(15,0,79,64);
  c.save();c.clipRect(56,43,66,55,Region.Op.DIFFERENCE);
  p.setColor(0xFFFFFFFF);c.drawBitmap(personaje,null,cuerpo,p);c.restore();
  int pulso=(int)(tiempo/310%2);
  int manoY=fase==0?40+pulso:34;
  c.save();c.rotate(fase==0?-37:-53,55,43);
  p.setColor(0xFFFFFFFF);
  c.drawBitmap(personaje,new Rect(36,38,43,48),new RectF(52,40,67,47),p);
  c.restore();
  if(fase==0)pieza(c,72,manoY-9,LLAVE);
  else pieza(c,68,manoY-5,SOPLETE);
  p.setColor(0xFFFFFFFF);
  c.drawBitmap(personaje,new Rect(40,45,50,56),new RectF(63,manoY-2,76,manoY+8),p);
  if(fase==1){
   pieza(c,86,32,pulso==0?new String[]{"f...f..","..f.f.f","...lcf.","..fccll",".f..f.."}:new String[]{"..f..f.","f..ff..","..lcc.f",".fccll.","f...f.."});
  }
  p.setColor(0xFFEEEFDB);p.setTextSize(10);
  c.drawText(fase==0?"Ajuste de piezas":"Soldadura",139,37,p);
 }
 // Dibuja la escena en la pantalla.
 @Override protected void onDraw(Canvas c){
  long tiempo=SystemClock.uptimeMillis()-inicio;
  c.save();float escala=Math.min(getWidth()/240f,getHeight()/300f);c.translate((getWidth()-240*escala)/2,0);c.scale(escala,escala);c.drawColor(0xFF182538);
  for(int i=0;i<3 && tiempo>=i*750;i++){
   c.save();c.translate(4,4+72*i);
   p.setColor(new int[]{0xFF325271,0xFF614354,0xFF31635F}[i]);c.drawRect(0,0,232,i==2?148:66,p);
   if(i<2){

    if(poses==null)taller(c,i,tiempo);
    else{
     obra.dibujar(c,new RectF(130,5,226,65));
     pose(c,i,new RectF(6,1,114,64));p.setColor(0xFFEEEFDB);p.setTextSize(9);
     c.drawText(i==0?"1 · Ajuste de piezas":"2 · Soldadura",124,12,p);
    }
   }else{
    // La cámara encuadra los dos sprites juntos a la escala del panorama.
    float[] sitio=PlanoInventos.lugar(id);
    float ancho=sitio[2]-sitio[0],alto=sitio[3]-sitio[1];
    float zoom=Math.min(220f/(52+8+ancho),119f/Math.max(52,alto));
    c.save();c.translate((232-(60+ancho)*zoom)/2,141);c.scale(zoom,zoom);
    if(poses!=null)pose(c,2,new RectF(0,-52,52,0));
    else actor.dibujar(c,partida.vestuario.cuadro(false),new RectF(0,-52,52,0),partida.barbatron.estilo(),partida.proyectos.caraTransformada());
    sprites.dibujar(c,id,new RectF(60,-alto,60+ancho,0),false,0);
    c.restore();
    p.setColor(0xFFF3EFCC);p.setTextSize(9);c.drawText("3 · Proyecto terminado",8,12,p);
   }
   c.restore();
  }
  c.restore();if(tiempo<1600)postInvalidateDelayed(80);
 }
}
