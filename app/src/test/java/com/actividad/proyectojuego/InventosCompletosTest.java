package com.actividad.proyectojuego;

// Pruebas que revisan inventos completos.
import org.junit.Test;
import static org.junit.Assert.*;
public class InventosCompletosTest {
 private Partida instalada(int id){Partida p=new Partida(1000);p.monedas=10000;p.reconstruccion.restaurarParaPruebas();p.reconstruccion.visitar(CatalogoInventos.ZONAS[id]);p.personaje.necesidades.cambiar(100,100,100,100,100);for(int k=0;k<3;k++)p.inventario.agregar(ProyectosRobot.PIEZAS[id-5][k],ProyectosRobot.CANTIDADES[id-5][k]);p.proyectos.operar(p,id,0,1000);p.proyectos.operar(p,id,1,1000);return p;}
 private void rechaza(Runnable r){try{r.run();fail();}catch(IllegalStateException esperado){}}
 @Test public void mascotaConsumeUnaFrutaYNoRepitePremio(){Partida p=instalada(16);p.inventario.agregar("fruta",2);p.personaje.necesidades.felicidad=50;p.proyectos.operar(p,16,3,1000);assertEquals(56,p.personaje.necesidades.felicidad,.001);assertEquals(1,p.inventario.cantidad("fruta"));rechaza(()->p.proyectos.operar(p,16,3,1001));assertEquals(1,p.inventario.cantidad("fruta"));}
 @Test public void timmyNoNecesitaEnergiaParaComer(){Partida p=instalada(8);p.inventario.agregar("placa_dexo",1);p.personaje.necesidades.energia=0;p.proyectos.operar(p,8,3,1000);assertEquals(0,p.inventario.cantidad("placa_dexo"));assertTrue(p.proyectos.activo(8,1001));}
 @Test public void mutadorPersisteYRevierteSinCambiarVestuario(){Partida p=instalada(15);String ropa=p.vestuario.guardar();p.proyectos.operar(p,15,3,1000);assertTrue(p.proyectos.caraTransformada());assertEquals(ropa,p.vestuario.guardar());ProyectosRobot nuevo=new ProyectosRobot();nuevo.restaurar(p.proyectos.guardar());assertTrue(nuevo.caraTransformada());p.proyectos.operar(p,15,3,13000);assertFalse(p.proyectos.caraTransformada());assertEquals(ropa,p.vestuario.guardar());}
 @Test public void brazoEntregaUnaPiezaPorActivacion(){Partida p=instalada(14);int antes=p.reconstruccion.material(0);p.proyectos.operar(p,14,3,1000);assertEquals(antes+1,p.reconstruccion.material(0));rechaza(()->p.proyectos.operar(p,14,3,1001));assertEquals(antes+1,p.reconstruccion.material(0));}
 @Test public void cargaVersionAnteriorConservaRobotsYDejaNuevosVacios(){ProyectosRobot p=new ProyectosRobot();p.restaurar("1,1,1,13000,1,0,0,0,0,0");assertTrue(p.colocado(5));assertTrue(p.construido(6));assertTrue(p.activo(5,1000));for(int i=8;i<17;i++)assertFalse(p.construido(i));assertFalse(p.caraTransformada());}
 @Test public void lupaTieneAreaDeToqueMayorQueTimmy(){float[] r=PlanoInventos.lugar(8);assertTrue(r[2]-r[0]<20);assertEquals(8,PlanoInventos.tocar(4,1050,250));assertEquals(-1,PlanoInventos.tocar(1,1050,250));}
 @Test public void nuevosPuntosNoInvadenElLaboratorioAnterior(){for(int id=8;id<17;id++){float[] q=PlanoInventos.lugar(id);assertTrue(q[0]>=1000);assertTrue(q[2]<=PlanoInventos.ANCHO);assertTrue(q[1]>=0);assertTrue(q[3]<=320);}}
}
