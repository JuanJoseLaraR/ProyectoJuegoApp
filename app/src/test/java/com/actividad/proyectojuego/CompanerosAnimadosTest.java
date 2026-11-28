package com.actividad.proyectojuego;

// Pruebas que revisan companeros animados.
import org.junit.Test;
import static org.junit.Assert.*;

public class CompanerosAnimadosTest {
 @Test public void saltoTienePreparacionVueloYAterrizaje(){
  assertEquals(0,SecuenciaCompaneros.timmy(0));assertEquals(1,SecuenciaCompaneros.timmy(900));
  assertEquals(2,SecuenciaCompaneros.timmy(1200));assertEquals(3,SecuenciaCompaneros.timmy(1500));
  assertEquals(0,SecuenciaCompaneros.timmy(1800));assertEquals(0,SecuenciaCompaneros.timmy(2400));
 }
 @Test public void monkeyMeditaEnReposoYSaludaConDistintasPoses(){
  for(long t=0;t<5000;t+=120)assertEquals(0,SecuenciaCompaneros.monkey(t,false));
  assertEquals(1,SecuenciaCompaneros.monkey(0,true));assertEquals(2,SecuenciaCompaneros.monkey(240,true));assertEquals(3,SecuenciaCompaneros.monkey(960,true));
 }
 @Test public void cuadrosSiempreDentroDelAtlas(){
  for(long t:new long[]{-1,0,Long.MAX_VALUE,17300}){
   assertTrue(SecuenciaCompaneros.timmy(t)>=0&&SecuenciaCompaneros.timmy(t)<4);
   assertTrue(SecuenciaCompaneros.monkey(t,true)>=0&&SecuenciaCompaneros.monkey(t,true)<4);
  }
 }
 @Test public void sePuedeTocarLaLupaMontadaEnLaMesa(){
  float[] r=PlanoInventos.lugar(8);float x=(r[0]+r[2])/2;
  assertEquals(8,PlanoInventos.tocar(4,x+42,r[3]-90));
  assertEquals(8,PlanoInventos.tocar(4,x,r[3]+40));
 }
}
