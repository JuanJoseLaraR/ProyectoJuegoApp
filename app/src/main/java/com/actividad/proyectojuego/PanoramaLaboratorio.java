package com.actividad.proyectojuego;

// Dibuja el laboratorio completo con inventos y espacios de construcción.

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.*;

/** Escenario panorámico de 1000 × 320: arquitectura, estaciones y objetos por capas. */
public final class PanoramaLaboratorio extends View {
 public interface Acciones {void computadora();void plataforma(int sitio);void mejorar(int elemento);void estacion();default void protocore(){}default void invento(int id){}}
 private final SpritesInventos sprites;
 private final SpriteObra obra;
 private final ExhibidoresLaboratorio exhibidores;
 private final Paint p=new Paint();private final SpriteRopa dexter;private final EscenarioReconstruccion inventos=new EscenarioReconstruccion();
 private final Acciones acciones;private Partida partida;private long saludoHasta;private LaboratorioView adornos;
 private final Runnable reloj=new Runnable(){public void run(){invalidate();if(isAttachedToWindow()&&isShown())postDelayed(this,120);}};
 public PanoramaLaboratorio(Context c,Acciones a){super(c);sprites=new SpritesInventos(c);obra=new SpriteObra(c);exhibidores=new ExhibidoresLaboratorio(c);acciones=a;dexter=new SpriteRopa(c);setClickable(a!=null);setFocusable(a!=null);}
 public void mostrar(Partida valor){partida=valor;setContentDescription(Reconstruccion.ZONAS[valor.reconstruccion.zona()]+". Desliza horizontalmente. Toca un signo más para instalar o construir; las obras muestran las piezas pendientes.");invalidate();}
 public void saludar(){saludoHasta=SystemClock.uptimeMillis()+7000;invalidate();}
 @Override protected void onMeasure(int anchoSpec,int altoSpec){
  // Los contenedores desplazables pueden medir con UNSPECIFIED: nunca devolver 0.
  ViewGroup.LayoutParams lp=getLayoutParams();float d=getResources().getDisplayMetrics().density;
  int alto=lp!=null&&lp.height>0?lp.height:Math.round(230*d);
  int ancho=lp!=null&&lp.width>0?lp.width:Math.round(alto*PlanoInventos.ANCHO/320f);
  setMeasuredDimension(resolveSize(ancho,anchoSpec),resolveSize(alto,altoSpec));
 }
 private float escala(){return Math.min(getWidth()/(float)PlanoInventos.ANCHO,getHeight()/320f);}
 private float[] punto(MotionEvent e){float f=escala();return new float[]{(e.getX()-(getWidth()-PlanoInventos.ANCHO*f)/2)/f,(e.getY()-(getHeight()-320*f)/2)/f};}
 private final GestureDetector gestos=new GestureDetector(getContext(),new GestureDetector.SimpleOnGestureListener(){
  public boolean onDown(MotionEvent e){return acciones!=null;}
  public boolean onSingleTapUp(MotionEvent e){
   if(acciones==null||partida==null)return false;float[] q=punto(e);
   if(q[1]<0||q[1]>320)return false;performClick();int zona=partida.reconstruccion.zona();
   int nuevo=PlanoInventos.tocar(zona,q[0],q[1]);
   if(nuevo>=0){acciones.invento(nuevo);return true;}
   int plataforma=PlanoInventos.tocarPlataforma(zona,q[0],q[1]);
   if(plataforma>=0&&partida.reconstruccion.inventoEn(zona,plataforma)>=0){acciones.plataforma(plataforma);return true;}
   if(q[0]<280){if(zona==1)acciones.computadora();else acciones.estacion();}
   return true;
  }
  public void onLongPress(MotionEvent e){if(acciones==null)return;float[] q=punto(e);if(q[0]<0||q[0]>PlanoInventos.ANCHO||q[1]<0||q[1]>320)return;acciones.mejorar(q[1]>250?1:q[0]<280?3:0);}
 });
 // Detecta dónde toca el jugador.
 @Override public boolean onTouchEvent(MotionEvent e){return gestos.onTouchEvent(e);}
 @Override public boolean performClick(){super.performClick();return true;}
 private void r(Canvas c,int color,float x,float y,float w,float h){p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawRect(x,y,x+w,y+h,p);}
 private void linea(Canvas c,int color,float grosor,float... xy){p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(grosor);Path path=new Path();path.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)path.lineTo(xy[i],xy[i+1]);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);}
 private void texto(Canvas c,String s,float x,float y,int color,int tam){p.setColor(color);p.setTextSize(tam);p.setTypeface(Typeface.MONOSPACE);c.drawText(s,x,y,p);}
 private void poligono(Canvas c,int color,float... xy){Path path=new Path();path.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)path.lineTo(xy[i],xy[i+1]);path.close();p.setColor(color);c.drawPath(path,p);}
 // Dibuja la escena en la pantalla.
 @Override protected void onDraw(Canvas c){super.onDraw(c);if(partida==null)return;c.drawColor(0xFF14324D);c.save();float f=escala();c.translate((getWidth()-PlanoInventos.ANCHO*f)/2,(getHeight()-320*f)/2);c.scale(f,f);
  int z=partida.reconstruccion.zona();boolean limpia=partida.reconstruccion.restos(z)==0;int acento=new int[]{0,0xFF85F0E0,0xFFB6B5FA,0xFFB1F5BF,0xFFFFD4A1,0xFF94D8FF}[z];
  // Techo alto y pasillo al fondo: líneas convergentes, sin estirar el personaje.
  r(c,0xFF416B9E,0,0,1000,320);poligono(c,0xFF293B6F,0,0,1000,0,1000,88,0,126);r(c,0xFF598EB8,0,126,1000,81);
  for(int x=0;x<1100;x+=160){poligono(c,0xFF3F4D86,x,0,x+22,0,x-85,117,x-96,117);for(int y=12;y<92;y+=24)poligono(c,0xFFF4E6A6,x-y*.6f,y,x+12-y*.6f,y,x+8-y*.6f,y+4,x-4-y*.6f,y+4);}
  for(int x=14;x<1000;x+=90){r(c,0xFF37699C,x,87,52,89);r(c,0xFF75AFCD,x+1,90,2,81);r(c,0xFF263E7A,x+8,126,44,46);r(c,0xFF5493C0,x+8,143,44,2);}
  poligono(c,0xFF6AA8CD,0,207,1000,171,1000,320,0,320);
  for(int x=-200;x<1400;x+=90)linea(c,0xFF467FA6,1,x*.55f+200,184,x,320);
  for(int y:new int[]{205,224,251,286,319})linea(c,0xFF467FA6,1,0,y+12,1000,y-10);
  // Columnas y conducciones de altura completa.
  for(int x:new int[]{292,607,932}){r(c,0xFF284D88,x,0,18,217);r(c,0xFF6AC9DC,x+2,0,10,215);r(c,0xFFADEAE5,x+3,0,2,214);r(c,0xFF225D86,x-3,58,25,8);r(c,0xFF92D6E5,x-3,60,25,2);linea(c,0xFF18294F,10,x+29,0,x+29,29,x+19,39);linea(c,0xFF91B8C6,3,x+28,0,x+28,29,x+19,38);}
  // Máquinas de fondo según el sector; aún no son inventos comprables.
  if(z==2){linea(c,0xFF233664,11,355,0,355,60,390,94,390,118);linea(c,0xFFA8CBD5,5,355,0,355,60,390,94);r(c,0xFF86ABB9,376,112,7,18);r(c,0xFF86ABB9,397,112,7,18);}
  if(z==3){for(int x=410;x<900;x+=180){r(c,0xFF2C5C92,x,53,52,121);r(c,0xFF94DFD8,x+7,62,35,91);for(int y=75;y<150;y+=18)r(c,0xFFCCF9BF,x+15,y,8,5);r(c,0xFF264579,x,53,52,12);}}
  if(z==4){for(int x=370;x<900;x+=170){r(c,0xFF213C73,x,94,83,49);r(c,0xFFAED4E1,x+3,97,77,42);texto(c,"E = mc²",x+10,115,0xFF294365,9);linea(c,0xFF577B91,1,x+9,124,x+31,119,x+42,131,x+67,121);}}
  if(z==5){r(c,0xFF1C3160,375,44,477,131);for(int y=48;y<173;y+=12)r(c,0xFF3B5F93,378,y,471,2);r(c,0xFF75BDCF,371,42,5,136);r(c,0xFF75BDCF,853,42,5,136);texto(c,"HANGAR 05",535,85,0xFFB1D9E8,16);linea(c,0xFFDAC772,4,340,28,905,28);}
  long ahora=System.currentTimeMillis();
  if(z==1)computadora(c,acento);
  else if(!(z==2&&partida.barbatron.colocado()||z==5&&partida.dexo.colocado()||z==4&&partida.dream.colocado()||z==3&&partida.clone.colocado()))estacion(c,z,acento);
  acabados(c,z,acento);
  if(limpia&&!partida.inventario.decoraciones().isEmpty()){
   if(adornos==null)adornos=new LaboratorioView(getContext());adornos.decorar(partida.inventario);
   r(c,0xFF284B75,317,72,164,106);c.save();c.translate(320,75);adornos.dibujarDecoracion(c);c.restore();
  }
  for(int i:new int[]{0,2,1,3}){if(z==5||z==3&&i<2)continue;int inv=partida.reconstruccion.inventoEn(z,i);if(inv<0)continue;float[] plataforma=PlanoInventos.plataforma(i);int x=(int)plataforma[0]-73;c.save();c.translate(0,plataforma[1]-270);poligono(c,0xFF477294,x,259,x+129,255,x+146,276,x+14,282);linea(c,acento,2,x+8,261,x+126,258,x+137,273,x+16,279,x+8,261);
   if(limpia){c.save();c.translate(x+29,153);c.scale(5.3f,5.3f);inventos.invento(c,inv,0,0,acento);c.restore();}
   texto(c,String.format(java.util.Locale.ROOT,"%02d",i+1),x+60,294,0xFFDAF5FA,9);c.restore();
  }
  if(!limpia)for(int i=0;i<partida.reconstruccion.restos(z);i++){r(c,0xFF354B63,360+i*190,248,65,13);r(c,0xFF8393A3,370+i*190,240,21,13);r(c,0xFF715B62,394+i*190,243,25,12);}
  if(partida.reconstruccion.mejora(z,0)==0){linea(c,0xFF23344D,2,273,60,263,80,276,97,264,113);r(c,0xFF334F69,677,115,57,32);}
  // Ala de inventos: la arquitectura y posiciones del área original se conservan.
  r(c,0xFF416B9E,1000,0,1000,320);r(c,0xFF293B6F,1000,0,1000,65);r(c,0xFF6AA8CD,1000,220,1000,100);
  for(int x=1000;x<2000;x+=100){linea(c,0xFF467FA6,1,x,220,x+40,320);r(c,0xFF284D88,x,65,4,155);}
  for(int y=240;y<320;y+=25)linea(c,0xFF467FA6,1,1000,y,2000,y);
  for(int x=1020;x<1960;x+=240){
   r(c,0xFF324F78,x,76,160,59);r(c,0xFF537DA0,x+4,80,152,51);
   linea(c,0xFF7DABBF,2,x+7,125,x+45,88,x+58,88);
   r(c,0xFF263E60,x,143,164,5);r(c,acento,x+9,144,22,2);
  }
  texto(c,"ALA DE INVENTOS · TOCA PARA USAR",1050,35,0xFFDBF2F3,12);
  for(int id:PlanoInventos.orden(z)){
   float[] q=PlanoInventos.lugar(id);
   RectF sitio=new RectF(q[0],q[1],q[2],q[3]);
   float x=sitio.centerX(),y=sitio.bottom,ancho=Math.max(96,sitio.width());
   poligono(c,0xFF284966,x-ancho/2,y+2,x+ancho/2-12,y-3,x+ancho/2,y+8,x-ancho/2+10,y+13);
   linea(c,acento,2,x-ancho/2+10,y+10,x+ancho/2-4,y+6);
   if(!limpia)continue;
   if(!partida.proyectos.enObra(id))exhibidores.fondo(c,id,sitio);
   if(partida.instalado(id)){
    sprites.dibujar(c,id,sitio,partida,ahora);
    exhibidores.rotulo(c,id,sitio,SecuenciaInvento.progreso(partida,id,ahora)>=0);
   }else if(partida.proyectos.enObra(id)){
    obra.dibujar(c,sitio);
    texto(c,"EN OBRA · TOCA PARA VER PIEZAS",x-76,y+23,0xFFFFD588,8);
   }else{
    r(c,0xFF203F59,x-18,y-42,36,36);texto(c,"+",x-9,y-15,0xFF94F0D6,28);
    texto(c,CatalogoInventos.NOMBRES[id],x-42,y+23,0xFFE4F2F4,9);
   }
  }
  p.setColor(0x55415A7B);c.drawOval(125,282,197,296,p);float respirar=(SystemClock.uptimeMillis()/650)%2;
  if(!SecuenciaInvento.dexterEnMaquina(partida,ahora))dexter.dibujarEstado(c,new RectF(111,194+respirar,211,294+respirar),partida,ahora);
  texto(c,"DESLIZA PARA EXPLORAR  →",30,310,0xFFDBF2F3,8);c.restore();
 }

 private int calidad(int z,int elemento){return partida.reconstruccion.mejora(z,elemento);}
 private int colorNivel(int n){return new int[]{0xFF454957,0xFF8298AA,0xFF59BBCB,0xFF9AF4DF}[n];}
 private void acabados(Canvas c,int z,int acento){
  int paredes=calidad(z,0),piso=calidad(z,1),mesa=calidad(z,2),consola=calidad(z,3),poster=calidad(z,4),almacen=calidad(z,5);
  if(paredes==0){
   for(int x=285;x<1000;x+=180){poligono(c,0xFF233344,x,80,x+33,91,x+47,126,x+10,148,x-12,122);
    linea(c,0xFF152235,3,x,65,x+15,87,x+7,103,x+27,129,x+19,157);
    linea(c,0xFFBE7951,2,x+8,92,x+20,103,x+10,120);}
  }else for(int x=285;x<1000;x+=180){r(c,colorNivel(paredes),x,105,60,4);if(paredes>=2)r(c,acento,x,115,60,2);if(paredes==3)r(c,acento,x+58,40,2,65);}
  if(piso==0){
   for(int x=20;x<1000;x+=145){poligono(c,0xFF354654,x,291,x+26,272,x+60,284,x+45,301);
    linea(c,0xFF243443,2,x+22,266,x+30,280,x+15,291,x+45,305);}
  }else{linea(c,colorNivel(piso),3,0,304,1000,282);if(piso>=2)linea(c,acento,2,0,309,1000,287);if(piso==3)for(int x=20;x<1000;x+=100)r(c,acento,x,299-x*.02f,20,2);}
  // Mesa de trabajo: patas rotas y tablero partido hasta restaurarla.
  if(mesa==0){poligono(c,0xFF595864,505,218,555,225,548,233,500,227);poligono(c,0xFF595864,563,233,608,214,613,221,568,240);linea(c,0xFF363F4F,5,516,228,507,249,585,234,602,249);}
  else {r(c,colorNivel(mesa),500,214,114,8);r(c,0xFF304C67,507,222,7,28);r(c,0xFF304C67,599,222,7,28);if(mesa>=2){r(c,acento,520,197,27,17);r(c,0xFF25364D,524,201,19,9);}if(mesa==3)r(c,acento,557,222,32,17);}
  boolean estacionOcupada=(z==2&&partida.barbatron.colocado())||(z==3&&partida.clone.colocado())||(z==4&&partida.dream.colocado())||(z==5&&partida.dexo.colocado());
  if(!estacionOcupada&&consola==0){
   r(c,0xBB29313C,48,78,187,108);linea(c,0xFFB6B9C2,3,90,82,119,111,109,129,158,155,182,183);
   linea(c,0xFF25232F,7,69,24,77,43,66,58);texto(c,"CONSOLA AVERIADA",65,177,0xFFE9B2A5,10);
  }else if(!estacionOcupada){r(c,colorNivel(consola),48,188,187,4);if(consola>=2)r(c,acento,233,84,4,87);if(consola==3)texto(c,"PRO",208,184,acento,8);}
  r(c,colorNivel(poster),690,80,65,53);
  if(poster==0){poligono(c,0xFFADA698,695,85,746,85,733,106,712,97,695,117);linea(c,0xFF293344,2,710,87,720,96,709,106);}
  else{r(c,0xFFD7E2D5,695,85,55,43);texto(c,poster==1?"ATOM":poster==2?"SCIENCE":"DEXTER",699,108,0xFF344B74,8);}
  r(c,colorNivel(almacen),826,180,68,62);
  if(almacen==0){poligono(c,0xFF263644,831,185,865,193,854,234,831,237);linea(c,0xFF161E30,4,860,183,870,206,859,238);}
  else{for(int y=187;y<235;y+=16){r(c,0xFF263F5A,831,y,58,12);r(c,acento,854,y+4,12,2);}if(almacen>=2)r(c,acento,826,180,68,3);if(almacen==3)texto(c,"AUTO",844,175,acento,8);}
  if(partida.reconstruccion.restos(z)>0){
   for(int i=0;i<partida.reconstruccion.restos(z);i++){int x=60+i*290;
    poligono(c,0x88413B40,x,250,x+60,235,x+110,258,x+45,273);
    for(int j=0;j<4;j++)r(c,0x55616A70,x+j*11,212-j*16,23,18);
    linea(c,0xFFBA804D,3,x+7,251,x+30,241,x+43,260);}
  }
 }
 private void computadora(Canvas c,int acento){
  linea(c,0xFF222549,14,69,0,69,43,80,56);linea(c,0xFF222549,12,115,0,112,28,132,51);linea(c,0xFF718DAE,3,68,0,68,42,79,55);
  r(c,0xFF28658A,26,58,235,175);r(c,0xFF55D3DD,22,54,231,171);r(c,0xFFAAF4E8,26,55,222,4);
  p.setColor(0xFF28347B);c.drawRoundRect(57,65,239,191,17,17,p);p.setColor(0xFF201D69);c.drawRoundRect(63,70,234,186,13,13,p);
  boolean activa=partida.reconstruccion.mejora(1,3)>0;
  if(activa){boolean saludando=SystemClock.uptimeMillis()<saludoHasta;long t=SystemClock.uptimeMillis();int alto=t%4200<240?2:12;r(c,acento,112,108,15,alto);r(c,acento,169,108,15,alto);linea(c,acento,3,132,140,141,146,159,146,168,140);
   texto(c,saludando?"HOLA, DEXTER":"SISTEMA EN LÍNEA",86,166,0xFFA9FFF1,9);
  }else texto(c,"SIN CONEXIÓN",98,138,0xFF83A8C7,9);
  r(c,0xFF2E83AC,22,67,27,145);r(c,0xFF89ECDF,27,67,5,144);r(c,0xFF73DBD8,39,67,5,144);
  poligono(c,0xFFBDDDD7,55,195,241,195,257,215,48,215);
  for(int i=0;i<17;i++)r(c,new int[]{0xFFDBB965,0xFFD280A1,0xFF72B5AA,0xFF697ECA}[i%4],60+i*11,202,8,6);
  r(c,0xFF314558,96,222,6,22);p.setColor(0xFF233346);c.drawOval(78,235,122,246,p);c.drawRoundRect(80,191,119,227,12,12,p);
  texto(c,"COMPUTADORA CENTRAL",56,251,0xFFD7F5F5,8);
 }
 private void estacion(Canvas c,int z,int acento){
  if(z==2){linea(c,0xFF294776,14,25,228,25,65,55,37,232,37,255,65,255,228);linea(c,0xFF8CBAD1,4,26,228,26,67,56,40,229,40,252,65,252,228);r(c,0xFF324F7F,67,111,143,102);texto(c,"TALLER DE ROBÓTICA",69,231,0xFFD9EDF6,9);}
  else if(z==3){r(c,0xFF38658D,30,166,229,52);r(c,0xFF9EDBE0,24,159,241,8);for(int i=0;i<5;i++){int x=50+i*38;r(c,0xFFB5E5E6,x+6,123,7,20);r(c,0xFFB5E5E6,x,140,21,18);r(c,new int[]{0xFFDC88CE,0xFF9ADCAE,0xFFF1CE84}[i%3],x+3,145,15,11);}texto(c,"QUÍMICA Y ENERGÍA",55,235,0xFFD9EDF6,9);}
  else if(z==4){r(c,0xFF293E75,35,69,213,127);r(c,0xFF92C8DC,40,74,203,116);r(c,0xFFDBE6DC,46,80,191,104);texto(c,"ARCHIVO DE INVENTOS",54,103,0xFF344B74,10);for(int y=116;y<175;y+=18)linea(c,0xFF6885A3,2,57,y,113,y,127,y-6,169,y-6);texto(c,"GALERÍA DE PROYECTOS",44,230,0xFFD9EDF6,9);}
  else {r(c,0xFF314F7B,35,85,211,128);r(c,0xFF1D345B,45,95,191,106);linea(c,acento,2,45,198,45,97,234,97,234,198);texto(c,"PROYECTOS GIGANTES",52,145,0xFFB7E5FA,10);texto(c,"ESPACIO PARA CRECER",46,230,0xFFD9EDF6,9);}
 }
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow();if(acciones!=null)post(reloj);}
 @Override protected void onDetachedFromWindow(){removeCallbacks(reloj);super.onDetachedFromWindow();}
 @Override public void onVisibilityAggregated(boolean visible){super.onVisibilityAggregated(visible);if(reloj!=null){removeCallbacks(reloj);if(visible&&acciones!=null)post(reloj);}}
}
