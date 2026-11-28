package com.actividad.proyectojuego;

// Pruebas que revisan estaciones y transformaciones.
import org.junit.Test;
import static org.junit.Assert.*;

public class EstacionesYTransformacionesTest {
 private Partida lista(){
  Partida p=new Partida(1000);p.reconstruccion.restaurarParaPruebas();p.reconstruccion.visitar(2);
  p.personaje.necesidades.cambiar(100,100,100,100,100);
  p.barbatron.restaurar("2,1,1,0,0,0");p.proyectos.recibirTodos();p.proyectos.operar(p,15,1,1000);return p;
 }
 @Test public void noSeReiniciaBarbaNiSeCobraDosVeces(){
  Partida p=lista();p.barbatron.usar(p,1,1000);double energia=p.personaje.necesidades.energia;
  try{p.barbatron.usar(p,3,1000);fail();}catch(IllegalStateException esperado){}
  assertEquals(1,p.barbatron.estilo());assertEquals(4000,p.barbatron.hasta());assertEquals(energia,p.personaje.necesidades.energia,0);
  p.barbatron.usar(p,3,4000);assertEquals(3,p.barbatron.estilo());
 }
 @Test public void mutadorYBarbaNoTransformanADexterALaVez(){
  Partida p=lista();p.barbatron.usar(p,1,1000);
  try{p.proyectos.operar(p,15,3,1000);fail();}catch(IllegalStateException esperado){}
  assertFalse(p.proyectos.caraTransformada());p.proyectos.operar(p,15,3,4000);
  assertTrue(p.proyectos.caraTransformada());
  try{p.barbatron.usar(p,2,4000);fail();}catch(IllegalStateException esperado){}
  assertEquals(1,p.barbatron.estilo());
  ProyectosRobot restaurado=new ProyectosRobot();restaurado.restaurar(p.proyectos.guardar());
  assertTrue(restaurado.caraTransformada());assertEquals(16000,restaurado.hasta(15));
  p.proyectos.operar(p,15,3,16000);assertFalse(p.proyectos.caraTransformada());
 }
 @Test public void todosLosBotonesMasAbrenSuEstacion(){
  for(int id=0;id<17;id++){float[] s=PlanoInventos.lugar(id);
   assertEquals(id,PlanoInventos.tocar(CatalogoInventos.ZONAS[id],(s[0]+s[2])/2,s[3]-24));
  }
 }
 @Test public void plataformasDesfasadasConservanIndiceYToque(){
  assertTrue(PlanoInventos.plataforma(0)[1]<PlanoInventos.plataforma(1)[1]);
  for(int i=0;i<4;i++){float[] s=PlanoInventos.plataforma(i);assertEquals(i,PlanoInventos.tocarPlataforma(1,s[0],s[1]));}
  assertEquals(-1,PlanoInventos.tocarPlataforma(5,350,218));
 }
 @Test public void capasVanDelFondoAlFrente(){
  for(int zona=1;zona<=5;zona++){float anterior=-1;for(int id:PlanoInventos.orden(zona)){
   float pie=PlanoInventos.lugar(id)[3];assertTrue(pie>=anterior);anterior=pie;
  }}
 }
}
