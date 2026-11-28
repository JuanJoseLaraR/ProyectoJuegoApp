package com.actividad.proyectojuego;

// Pruebas que revisan proyectos robot.
import org.junit.Test;
import static org.junit.Assert.*;

public class ProyectosRobotTest {
 private Partida lista(int id){Partida p=new Partida(1000);p.monedas=10000;p.reconstruccion.restaurarParaPruebas();p.reconstruccion.visitar(CatalogoInventos.ZONAS[id]);p.personaje.necesidades.cambiar(100,100,100,100,100);return p;}
 private void piezas(Partida p,int id){for(int i=0;i<3;i++)p.inventario.agregar(ProyectosRobot.PIEZAS[id-5][i],ProyectosRobot.CANTIDADES[id-5][i]);}
 private void rechaza(Runnable r){try{r.run();fail("Debía rechazar");}catch(IllegalStateException esperado){}}
 @Test public void todasLasRecetasSeConsumenSoloUnaVez(){for(int id=5;id<=16;id++){final int n=id;Partida p=lista(id);piezas(p,id);p.proyectos.operar(p,id,0,1000);assertEquals(10000-ProyectosRobot.COSTES[id-5],p.monedas);for(String pieza:ProyectosRobot.PIEZAS[id-5])assertEquals(0,p.inventario.cantidad(pieza));rechaza(()->p.proyectos.operar(p,n,0,1000));}}
 @Test public void recetaIncompletaNoConsumeParcialmente(){Partida p=lista(5);p.inventario.agregar("casco_2000",1);rechaza(()->p.proyectos.operar(p,5,0,1000));assertEquals(10000,p.monedas);assertEquals(1,p.inventario.cantidad("casco_2000"));assertFalse(p.proyectos.construido(5));}
 @Test public void salaIncorrectaNoCobra(){Partida p=lista(5);piezas(p,5);p.reconstruccion.visitar(2);rechaza(()->p.proyectos.operar(p,5,0,1000));assertEquals(10000,p.monedas);}
 @Test public void activarRequiereInstalarYRespetaTiempoPersistido(){Partida p=lista(6);piezas(p,6);p.proyectos.operar(p,6,0,1000);rechaza(()->p.proyectos.operar(p,6,3,1000));p.proyectos.operar(p,6,1,1000);p.proyectos.operar(p,6,3,1000);rechaza(()->p.proyectos.operar(p,6,3,1001));rechaza(()->p.proyectos.operar(p,6,2,1001));ProyectosRobot copia=new ProyectosRobot();copia.restaurar(p.proyectos.guardar());assertTrue(copia.colocado(6));assertTrue(copia.activo(6,12999));assertFalse(copia.activo(6,13000));p.proyectos.operar(p,6,2,13000);assertFalse(p.proyectos.colocado(6));}
 @Test public void partidasNuevasYAntiguasNoCompartenProyectos(){Partida a=lista(7),b=lista(7);piezas(a,7);a.proyectos.operar(a,7,0,1000);b.proyectos.restaurar("");assertFalse(b.proyectos.construido(7));}
 @Test public void estadoInvalidoNoRestauraMitadDeDatos(){ProyectosRobot p=new ProyectosRobot();String antes=p.guardar();try{p.restaurar("1,1,1,0,1,1,0,0,1,0");fail();}catch(IllegalArgumentException esperado){}assertEquals(antes,p.guardar());}
 @Test public void catalogoIncluyeTodasLasReferenciasDisponibles(){assertEquals(17,CatalogoInventos.NOMBRES.length);assertEquals(17,CatalogoInventos.RESUMEN.length);assertEquals(17,CatalogoInventos.ZONAS.length);for(int i=8;i<17;i++)assertTrue(CatalogoInventos.disponible(i));}
 @Test public void obrasConservanSuSitioAlRecargar(){
  ProyectosRobot obras=new ProyectosRobot();
  obras.marcarObra(0,true);obras.marcarObra(11,true);
  ProyectosRobot cargadas=new ProyectosRobot();cargadas.restaurar(obras.guardar());
  assertTrue(cargadas.enObra(0));assertTrue(cargadas.enObra(11));assertFalse(cargadas.enObra(12));
 }
 @Test public void centroDeCadaSitioSeleccionaElProyectoCorrecto(){
  for(int id=5;id<17;id++){
   float[] sitio=PlanoInventos.lugar(id);
   assertEquals(id,PlanoInventos.tocar(CatalogoInventos.ZONAS[id],(sitio[0]+sitio[2])/2,(sitio[1]+sitio[3])/2));
  }
  assertEquals(1,CatalogoInventos.ZONAS[12]);assertEquals(1,CatalogoInventos.ZONAS[16]);
 }
}
