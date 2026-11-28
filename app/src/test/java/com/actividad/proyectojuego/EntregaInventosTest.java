package com.actividad.proyectojuego;

// Pruebas que revisan entrega inventos.
import org.junit.Test;
import static org.junit.Assert.*;
public class EntregaInventosTest {
 @Test public void entregaLos17ConstruidosYGuardados(){Partida p=new Partida(1000);EntregaInventos.aplicar(p);assertTrue(p.barbatron.construido());assertTrue(p.dexo.construido());assertTrue(p.dream.construido());assertTrue(p.clone.construido());assertTrue(p.protocore.construido());assertFalse(p.barbatron.colocado());assertFalse(p.dexo.colocado());assertFalse(p.dream.colocado());assertFalse(p.clone.colocado());assertFalse(p.protocore.colocado());for(int id=5;id<17;id++){assertTrue(p.proyectos.construido(id));assertFalse(p.proyectos.colocado(id));}}
 @Test public void conservaObjetosInstaladosAspectoYRecursos(){Partida p=new Partida(1000);p.monedas=77;p.barbatron.restaurar("2,1,1,3,4000,1");p.proyectos.restaurar("1,1,1,13000,0,0,0,0,0,0");p.inventario.agregar("fruta",2);String obras=p.reconstruccion.guardar(),ropa=p.vestuario.guardar();EntregaInventos.aplicar(p);assertEquals(77,p.monedas);assertEquals(2,p.inventario.cantidad("fruta"));assertEquals(3,p.barbatron.estilo());assertTrue(p.barbatron.colocado());assertEquals(4000,p.barbatron.hasta());assertTrue(p.proyectos.colocado(5));assertEquals(13000,p.proyectos.hasta(5));assertEquals(obras,p.reconstruccion.guardar());assertEquals(ropa,p.vestuario.guardar());}
 @Test public void aplicarOtraVezNoDuplicaNiReinicia(){Partida p=new Partida(1000);EntregaInventos.aplicar(p);String antes=p.proyectos.guardar();EntregaInventos.aplicar(p);assertEquals(antes,p.proyectos.guardar());assertEquals(100,p.monedas);}
 @Test public void otraPartidaNoRecibeElRegalo(){Partida a=new Partida(1000),b=new Partida(1000);EntregaInventos.aplicar(a);assertFalse(b.barbatron.construido());assertFalse(b.proyectos.construido(16));}
 private void imagenes(String[] piezas){for(String pieza:piezas){if(pieza.equals("fruta"))continue;int id=IconosPiezas.invento(pieza);assertTrue(pieza,id>=0&&id<17);}}
 @Test public void cadaPiezaDeLasRecetasTieneImagenReutilizada(){imagenes(Barbatron.PIEZAS);imagenes(DexoTransformer.PIEZAS);imagenes(new InventoEspecial().piezas());imagenes(new InventoEspecial(true).piezas());imagenes(new InventoEspecial(false).piezas());for(String[] piezas:ProyectosRobot.PIEZAS)imagenes(piezas);assertEquals(-1,IconosPiezas.invento("sandwich"));}
}
