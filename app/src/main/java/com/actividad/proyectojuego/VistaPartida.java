package com.actividad.proyectojuego;

// Muestra una vista previa de la partida sin activar sus objetos.
import android.content.Context;
import android.graphics.Canvas;
import android.view.View;
/** Renderiza el estado guardado sin activar interacciones ni animaciones de la escena. */
public final class VistaPartida extends View {
 private final View escena;
 public static String lugar(Partida p){return !p.historia.introduccionVista?"Prólogo · escena "+(p.historia.escena+1):p.reconstruccion.zona()>0?Reconstruccion.ZONAS[p.reconstruccion.zona()]:new String[]{"Habitación","Baño","Cocina"}[p.estancia];}
 public VistaPartida(Context c,Partida p){super(c);
  if(p.reconstruccion.zona()>0){PanoramaLaboratorio v=new PanoramaLaboratorio(c,null);v.mostrar(p);escena=v;}
  else if(p.estancia==1){BanoView v=new BanoView(c,()->{});v.mostrar(p);escena=v;}
  else if(p.estancia==2){ComedorView v=new ComedorView(c,()->{});v.mostrar(p);escena=v;}
  else {HabitacionView v=new HabitacionView(c,new HabitacionView.Acciones(){public void cama(){}public void librero(){}public void armario(){}});v.mostrar(p,false);escena=v;}
  setContentDescription(lugar(p));
 }
 // Dibuja la escena en la pantalla.
 @Override protected void onDraw(Canvas c){super.onDraw(c);escena.layout(0,0,escena instanceof PanoramaLaboratorio?Math.max(getWidth(),Math.round(getHeight()*1000f/320)):getWidth(),getHeight());escena.draw(c);}
}
