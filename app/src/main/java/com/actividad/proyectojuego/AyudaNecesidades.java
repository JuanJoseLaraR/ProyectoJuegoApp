package com.actividad.proyectojuego;

// Ofrece ayuda cuando una necesidad impide realizar una acción.
import android.content.Context;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import java.util.List;
public final class AyudaNecesidades {
 public static void mostrar(Context c,RepositorioPartida repo,String motivo,Runnable refrescar){
  List<String> ids=Recuperacion.opciones(repo.cargar(),motivo);
  if(ids.isEmpty()){new AlertDialog.Builder(c).setMessage(motivo).setPositiveButton("Entendido",null).show();return;}
  String[] nombres=new String[ids.size()];for(int i=0;i<ids.size();i++)nombres[i]=Tienda.articulo(ids.get(i)).nombre+" · "+repo.cargar().inventario.cantidad(ids.get(i))+" disponibles";
  new AlertDialog.Builder(c).setTitle("¿Usar un restaurador?").setItems(nombres,(d,i)->new AlertDialog.Builder(c).setTitle(Tienda.articulo(ids.get(i)).nombre).setMessage(motivo+"\n\n"+Tienda.articulo(ids.get(i)).descripcion+"\nSe consumirá 1 unidad. Después podrás repetir la acción.").setPositiveButton("Usar 1",(a,b)->{try{Toast.makeText(c,repo.recuperarNecesidad(ids.get(i),motivo),Toast.LENGTH_LONG).show();refrescar.run();}catch(IllegalStateException e){mostrar(c,repo,e.getMessage(),refrescar);}}).setNegativeButton("Cancelar",null).show()).setNegativeButton("Ahora no",null).show();
 }
}
