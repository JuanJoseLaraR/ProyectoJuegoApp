package com.actividad.proyectojuego;

// Pruebas que revisan nuevos retos.
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;
public class NuevosRetosTest {
 @Test public void ochoRespuestasTerminanYNoSePuedeSeguirSumando(){
  for(int tipo=3;tipo<=4;tipo++){
   Random azar=new Random(12);RondaMinijuego r=new RondaMinijuego(tipo,"uno");r.prepararPregunta(azar);
   for(int i=0;i<8;i++)r.responder(r.objetivo,azar);
   assertTrue(r.terminada);assertTrue(r.victoria);assertEquals(160,r.puntos);
   r.responder(r.objetivo,azar);assertEquals(160,r.puntos);
  }
 }
 @Test public void erroresYTiempoConservanSoloPuntosGanados(){
  Random azar=new Random(9);RondaMinijuego r=new RondaMinijuego(4,"uno");r.prepararPregunta(azar);
  r.responder((r.objetivo+1)%4,azar);assertEquals(0,r.puntos);assertEquals(1,r.errores);
  r.responder(r.objetivo,azar);r.agotarTiempo();assertTrue(r.terminada);assertFalse(r.victoria);assertEquals(20,r.puntos);
 }
 @Test public void respuestasCorrectasCoincidenConPreguntas(){
  Random azar=new Random(4);
  for(int tipo=3;tipo<=4;tipo++)for(int i=0;i<100;i++){
   RondaMinijuego r=new RondaMinijuego(tipo,"a");r.prepararPregunta(azar);
   String[] t=r.pregunta.split(" ");int a=Integer.parseInt(t[0]),b=Integer.parseInt(t[2]);
   int esperado=tipo==4?a+3*(b-a):t[1].equals("+")?a+b:a*b;
   assertEquals(esperado,r.opciones[r.objetivo]);
   for(int x=0;x<4;x++)for(int y=x+1;y<4;y++)assertNotEquals(r.opciones[x],r.opciones[y]);
  }
 }
 @Test public void premiosNuevosNoDuplicanNiAlteranRecordsDePiezas(){
  for(int tipo=3;tipo<=4;tipo++){
   Partida p=new Partida(1000);int antes=p.monedas;p.rondaActiva="uno";p.tipoRonda=tipo;
   assertFalse(p.premiar("uno",tipo,180,true));
   assertFalse(p.premiar("uno",tipo,80,true));
   assertTrue(p.premiar("uno",tipo,160,true));assertEquals(antes+80,p.monedas);
   assertFalse(p.premiar("uno",tipo,160,true));assertEquals(0,p.recordPiezas);
  }
 }
 @Test public void nuevaPartidaConservaDestruccionEnTodasLasZonas(){
  Partida p=new Partida(1000);
  for(int z=0;z<6;z++){assertEquals(3,p.reconstruccion.restos(z));for(int e=0;e<6;e++)assertEquals(0,p.reconstruccion.mejora(z,e));}
 }
}
