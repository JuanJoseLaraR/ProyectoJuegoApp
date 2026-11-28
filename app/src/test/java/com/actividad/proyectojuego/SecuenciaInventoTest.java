package com.actividad.proyectojuego;

// Pruebas que revisan secuencia invento.
import org.junit.Test;
import static org.junit.Assert.*;

public class SecuenciaInventoTest {
 @Test public void empiezaAvanzaYVuelveAlReposo(){assertEquals(-1,SecuenciaInvento.progreso(0,3000,1000),0);assertEquals(0,SecuenciaInvento.progreso(4000,3000,1000),0);assertEquals(.5f,SecuenciaInvento.progreso(4000,3000,2500),.001f);assertEquals(-1,SecuenciaInvento.progreso(4000,3000,4000),0);assertEquals(-1,SecuenciaInvento.progreso(4000,3000,9000),0);}
 @Test public void fasesTienenEntradaUsoYSalida(){assertEquals("EN REPOSO",SecuenciaInvento.fase(-1));assertEquals("PREPARANDO",SecuenciaInvento.fase(.1f));assertEquals("EN FUNCIONAMIENTO",SecuenciaInvento.fase(.5f));assertEquals("FINALIZANDO",SecuenciaInvento.fase(.9f));}
 @Test public void antiguosInventosCarganEnReposo(){Partida p=new Partida(1000);p.barbatron.restaurar("1,1,1,3");p.dexo.restaurar("1,1,1,2");assertEquals(3,p.barbatron.estilo());assertEquals(2,p.dexo.estilo());assertEquals(-1,SecuenciaInvento.progreso(p,0,1000),0);assertEquals(-1,SecuenciaInvento.progreso(p,1,1000),0);}
 @Test public void recargarNoReiniciaNiCobraAnimacion(){Partida p=new Partida(1000);p.reconstruccion.restaurarParaPruebas();p.reconstruccion.visitar(2);p.barbatron.restaurar("2,1,1,3,4000,1");String antes=p.barbatron.guardar();int monedas=p.monedas;for(int i=0;i<100;i++)assertEquals(.5f,SecuenciaInvento.progreso(p,0,2500),.001f);assertEquals(antes,p.barbatron.guardar());assertEquals(monedas,p.monedas);assertEquals(1,p.barbatron.anterior());assertTrue(SecuenciaInvento.dexterEnMaquina(p,2500));assertFalse(SecuenciaInvento.dexterEnMaquina(p,4000));}
 @Test public void objetoGuardadoNoOcultaADexter(){Partida p=new Partida(1000);p.reconstruccion.restaurarParaPruebas();p.reconstruccion.visitar(5);p.dexo.restaurar("2,1,0,2,4000,1");assertFalse(SecuenciaInvento.dexterEnMaquina(p,2500));}
 @Test public void cadaUsoConservaSuDuracion(){Partida p=new Partida(1000);p.clone.restaurar("1,1,1,21000");p.dream.restaurar("1,1,1,13000");p.protocore.restaurar("1,1,1,31000");assertEquals(.5f,SecuenciaInvento.progreso(p,3,11000),.001f);assertEquals(.5f,SecuenciaInvento.progreso(p,2,7000),.001f);assertEquals(.5f,SecuenciaInvento.progreso(p,4,16000),.001f);}
}
