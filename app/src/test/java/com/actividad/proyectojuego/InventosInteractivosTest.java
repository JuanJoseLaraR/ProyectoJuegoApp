package com.actividad.proyectojuego;

// Pruebas que revisan inventos interactivos.
import org.junit.Test;
import static org.junit.Assert.*;
public class InventosInteractivosTest {
 private Partida lista(int zona){
  Partida p=new Partida(1000);p.monedas=10000;p.reconstruccion.restaurarParaPruebas();p.reconstruccion.visitar(zona);p.personaje.necesidades.cambiar(100,100,100,100,100);return p;
 }
 private void piezas(Partida p,String[] ids,int[] cantidades){for(int i=0;i<ids.length;i++)p.inventario.agregar(ids[i],cantidades[i]);}
 private void rechaza(Runnable r){try{r.run();fail("Debía rechazar");}catch(IllegalStateException esperado){}}
 @Test public void barbatronConsumeRecetaUnaSolaVez(){
  Partida p=lista(2);piezas(p,Barbatron.PIEZAS,Barbatron.CANTIDADES);p.barbatron.construir(p,1000);
  assertTrue(p.barbatron.construido());assertEquals(9940,p.monedas);
  for(String id:Barbatron.PIEZAS)assertEquals(0,p.inventario.cantidad(id));
  rechaza(()->p.barbatron.construir(p,1000));assertEquals(9940,p.monedas);
 }
 @Test public void sinPiezasNoCobraNiConsumeParcialmente(){
  Partida p=lista(2);p.inventario.agregar(Barbatron.PIEZAS[0],1);
  rechaza(()->p.barbatron.construir(p,1000));assertEquals(10000,p.monedas);assertEquals(1,p.inventario.cantidad(Barbatron.PIEZAS[0]));
 }
 @Test public void barbaNecesitaInstalacionYSeGuardaInclusoAlRetirar(){
  Partida p=lista(2);piezas(p,Barbatron.PIEZAS,Barbatron.CANTIDADES);p.barbatron.construir(p,1000);
  rechaza(()->p.barbatron.usar(p,1,1000));p.barbatron.colocar(p,true,1000);
  for(int e=1;e<4;e++){p.barbatron.usar(p,e,1000+(e-1)*3000);assertEquals(e,p.barbatron.estilo());}
  p.barbatron.colocar(p,false,10000);Barbatron b=new Barbatron();b.restaurar(p.barbatron.guardar());assertEquals(3,b.estilo());assertFalse(b.colocado());
  p.barbatron.colocar(p,true,10000);p.barbatron.usar(p,0,10000);assertEquals(0,p.barbatron.estilo());
 }
 @Test public void ubicacionYEnergiaSeValidanAntesDeConsumir(){
  Partida p=lista(1);piezas(p,Barbatron.PIEZAS,Barbatron.CANTIDADES);
  rechaza(()->p.barbatron.construir(p,1000));p.reconstruccion.visitar(2);p.personaje.necesidades.energia=0;
  rechaza(()->p.barbatron.construir(p,1000));assertEquals(10000,p.monedas);assertEquals(4,p.inventario.cantidad("espejo_barba"));
 }
 @Test public void robotSoloEnHangarYConservaModo(){
  Partida p=lista(5);piezas(p,DexoTransformer.PIEZAS,DexoTransformer.CANTIDADES);
  p.dexo.construir(p,1000);p.dexo.colocar(p,true,1000);p.dexo.usar(p,2,1000);
  DexoTransformer d=new DexoTransformer();d.restaurar(p.dexo.guardar());assertEquals(2,d.estilo());assertTrue(d.colocado());
  p.reconstruccion.visitar(2);rechaza(()->p.dexo.usar(p,1,1000));assertEquals(2,p.dexo.estilo());
 }
 @Test public void suenoSeCobraUnaVezYNoSeRepiteTrasRestaurar(){
  Partida p=lista(4);piezas(p,p.dream.piezas(),p.dream.cantidades());p.dream.operar(p,0,1000);p.dream.operar(p,1,1000);
  p.inventario.agregar("cristal_dream",2);p.personaje.necesidades.energia=30;
  p.dream.operar(p,3,1000);assertEquals(55,p.personaje.necesidades.energia,.001);assertTrue(p.ocupado(1000));
  rechaza(()->p.dream.operar(p,3,1001));assertEquals(1,p.inventario.cantidad("cristal_dream"));
  InventoEspecial guardado=new InventoEspecial(true);guardado.restaurar(p.dream.guardar());assertTrue(guardado.activo(12000));assertFalse(guardado.activo(13000));
 }
 @Test public void clonacionNoDuplicaRecursosNiDaMonedas(){
  Partida p=lista(3);piezas(p,p.clone.piezas(),p.clone.cantidades());p.clone.operar(p,0,1000);p.clone.operar(p,1,1000);p.inventario.agregar("gel_clone",2);
  int dinero=p.monedas;p.clone.operar(p,3,1000);assertEquals(dinero,p.monedas);assertEquals(1,p.inventario.cantidad("gel_clone"));
  rechaza(()->p.clone.operar(p,3,1001));rechaza(()->p.clone.operar(p,2,1001));
  assertFalse(p.clone.activo(21000));p.clone.operar(p,2,21000);assertFalse(p.clone.colocado());
 }
 @Test public void nucleoConsumeCeldaTieneLimiteYCooldown(){
  Partida p=lista(1);piezas(p,p.protocore.piezas(),p.protocore.cantidades());p.protocore.operar(p,0,1000);p.protocore.operar(p,1,1000);
  p.inventario.agregar("celda_proto",2);p.personaje.necesidades.energia=90;p.protocore.operar(p,3,1000);
  assertEquals(100,p.personaje.necesidades.energia,.001);rechaza(()->p.protocore.operar(p,3,1001));assertEquals(1,p.inventario.cantidad("celda_proto"));
  assertTrue(p.protocore.activo(30000));assertFalse(p.protocore.activo(31000));
 }
 @Test public void partidasNoCompartenInventos(){
  Partida a=lista(2),b=lista(2);piezas(a,Barbatron.PIEZAS,Barbatron.CANTIDADES);a.barbatron.construir(a,1000);
  assertFalse(b.barbatron.construido());assertFalse(b.dexo.construido());assertFalse(b.dream.construido());assertFalse(b.clone.construido());assertFalse(b.protocore.construido());
 }
 @Test public void comprasDePiezasPasanPorCarrito(){
  Partida p=lista(2);Tienda.comprar(p,"motor_barba");assertEquals(1,p.inventario.cantidad("motor_barba"));assertEquals(9960,p.monedas);
 }
}
