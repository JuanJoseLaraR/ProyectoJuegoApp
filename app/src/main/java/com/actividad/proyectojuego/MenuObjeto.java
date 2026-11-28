package com.actividad.proyectojuego;

// Muestra las acciones disponibles al tocar un objeto.
import android.content.Context;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;

/** Opciones contextuales con segunda confirmación antes de gastar. */
public final class MenuObjeto {
 public static void abrir(Context c,RepositorioPartida repo,int zona,int elemento,Runnable actualizado){
  Partida p=repo.cargar();Reconstruccion r=p.reconstruccion;ArrayList<String> nombres=new ArrayList<>();ArrayList<Integer> niveles=new ArrayList<>();
  if(r.restos(zona)>0){nombres.add("Retirar escombros · 12 monedas / 8 energía");niveles.add(0);}
  else for(int n=r.mejora(zona,elemento)+1;n<=3;n++){nombres.add((r.mejora(zona,elemento)==0?"Restaurar a ":"Mejorar a ")+Reconstruccion.CALIDADES[n]+" · "+r.precioMejora(zona,elemento,n)+" monedas / "+(4*n)+" energía");niveles.add(n);}
  if(nombres.isEmpty()){new AlertDialog.Builder(c).setTitle(r.elemento(zona,elemento)).setMessage("Calidad máxima instalada.").setPositiveButton("Listo",null).show();return;}
  new AlertDialog.Builder(c).setTitle(r.elemento(zona,elemento)+" · "+Reconstruccion.CALIDADES[r.mejora(zona,elemento)]).setItems(nombres.toArray(new String[0]),(d,i)->{
   int nivel=niveles.get(i);new AlertDialog.Builder(c).setTitle(nivel==0?"Limpiar primero":"Confirmar mejora").setMessage(nombres.get(i)+"\nHigiene: -"+(nivel==0?10:3)+". Se guarda automáticamente.").setPositiveButton("Confirmar",(a,b)->{
    try{String m=repo.reconstruir(nivel==0?RepositorioPartida.Obra.LIMPIAR:RepositorioPartida.Obra.MEJORAR,zona,elemento,nivel);Toast.makeText(c,m,Toast.LENGTH_LONG).show();actualizado.run();}catch(IllegalStateException|IllegalArgumentException e){AyudaNecesidades.mostrar(c,repo,e.getMessage(),actualizado);}
   }).setNegativeButton("Cancelar",null).show();
  }).setNegativeButton("Cerrar",null).show();
 }
}
