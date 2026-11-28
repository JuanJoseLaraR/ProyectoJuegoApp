package com.actividad.proyectojuego;

// Elige y usa objetos que ayudan a recuperar necesidades.
import java.util.*;
/** Restauradores de emergencia: no trasladan al personaje ni repiten la acción fallida. */
public final class Recuperacion {
 public static List<String> opciones(Partida p,String motivo){List<String> r=new ArrayList<>();String m=motivo.toLowerCase(Locale.ROOT);boolean energia=m.contains("energía"),salud=m.contains("salud"),comida=m.contains("alimentación")||m.contains("hambre"),higiene=m.contains("higiene");
  if(!(energia||salud||comida||higiene))return r;
  for(String id:new String[]{"chispa","batido","nutribatido","botiquin","total"})if(p.inventario.cantidad(id)>0&&(id.equals("total")||energia&&(id.equals("chispa")||id.equals("batido"))||salud&&id.equals("botiquin")||comida&&(id.equals("batido")||id.equals("nutribatido"))))r.add(id);return r;
 }
 public static String usar(Partida p,String id,String motivo,long ahora){p.actualizar(ahora);if(p.dormido(ahora)||p.ocupado(ahora))throw new IllegalStateException("Espera a que Dexter termine su actividad.");if(!opciones(p,motivo).contains(id))throw new IllegalStateException("Ese restaurador ya no está disponible.");
  Necesidades n=p.personaje.necesidades;
  switch(id){case "chispa":n.cambiar(0,0,55,0,0);break;case "batido":n.cambiar(30,0,8,-2,0);break;case "nutribatido":n.cambiar(65,10,0,0,0);break;case "botiquin":if(n.energia<2)throw new IllegalStateException("Primero recupera energía o usa Fórmula Total.");n.cambiar(0,3,-2,0,25);break;case "total":n.cambiar(100,100,100,100,100);break;default:throw new IllegalArgumentException();}
  p.inventario.consumir(id);p.ultimaAccion=ahora;return "Usaste "+Tienda.articulo(id).nombre+". Ya puedes intentar la acción de nuevo.";
 }
}
