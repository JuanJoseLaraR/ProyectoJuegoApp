package com.actividad.proyectojuego;

// Pruebas que revisan recuperacion.
import org.junit.Test;
import static org.junit.Assert.*;
public class RecuperacionTest {
 @Test public void soloSugiereLoQueTieneYCorresponde(){Partida p=new Partida(10000);p.inventario.agregar("chispa",2);p.inventario.agregar("botiquin",1);assertEquals(1,Recuperacion.opciones(p,"Necesitas 8 de energía").size());assertEquals("chispa",Recuperacion.opciones(p,"Necesitas energía").get(0));assertTrue(Recuperacion.opciones(p,"Faltan monedas").isEmpty());}
 @Test public void restauraSinTrasladarNiGastarDosVeces(){Partida p=new Partida(10000);p.personaje.necesidades.energia=1;p.inventario.agregar("chispa",1);Recuperacion.usar(p,"chispa","energía",10000);assertEquals(56,p.personaje.necesidades.energia,0);assertEquals(0,p.estancia);assertEquals(0,p.inventario.cantidad("chispa"));assertThrows(IllegalStateException.class,()->Recuperacion.usar(p,"chispa","energía",10000));}
 @Test public void actividadEnCursoNoConsumeRestaurador(){Partida p=new Partida(10000);p.comerHasta=20000;p.inventario.agregar("total",1);assertThrows(IllegalStateException.class,()->Recuperacion.usar(p,"total","salud",10000));assertEquals(1,p.inventario.cantidad("total"));}
 @Test public void ayudaRestauraYConservaZona(){Reconstruccion r=new Reconstruccion();r.restaurarParaPruebas();r.visitar(3);String s=r.guardar();Reconstruccion q=new Reconstruccion();q.restaurar(s);assertEquals(3,q.zona());for(int z=0;z<5;z++){assertEquals(0,q.restos(z));for(int e=0;e<6;e++)assertEquals(3,q.mejora(z,e));}for(int m=0;m<3;m++)assertEquals(100,q.material(m));for(int i=0;i<6;i++)assertTrue(q.fabricado(i));}
}
