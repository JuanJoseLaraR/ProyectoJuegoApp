package com.actividad.proyectojuego;

// Pruebas que revisan cinco zonas.
import org.junit.Test;
import static org.junit.Assert.*;
public class CincoZonasTest {
 @Test public void quintoSectorSeGuardaSinConfundirDormitorio(){Reconstruccion r=new Reconstruccion();r.restaurarParaPruebas();r.colocar(0,0,0);r.colocar(1,5,0);r.visitar(5);Reconstruccion q=new Reconstruccion();q.restaurar(r.guardar());assertEquals(5,q.zona());assertEquals(0,q.inventoEn(0,0));assertEquals(1,q.inventoEn(5,0));assertEquals(16,q.ubicacion(0));assertEquals(20,q.ubicacion(1));}
 @Test public void migraV2SinMoverObjetos(){StringBuilder s=new StringBuilder("2,4");for(int i=0;i<5;i++)s.append(",0");for(int i=0;i<30;i++)s.append(",3");s.append(",100,100,100");for(int i=0;i<6;i++)s.append(",1");s.append(",16,19,0,4,8,12");Reconstruccion r=new Reconstruccion();r.restaurar(s.toString());assertEquals(4,r.zona());assertEquals(0,r.inventoEn(0,0));assertEquals(1,r.inventoEn(0,3));assertEquals(2,r.inventoEn(1,0));assertEquals(0,r.restos(5));assertEquals(3,r.mejora(5,3));assertEquals(100,r.material(0));}
 @Test public void partidaNuevaTieneCincoSectoresPorReconstruir(){Reconstruccion r=new Reconstruccion();assertEquals(6,Reconstruccion.ZONAS.length);assertEquals(3,r.restos(5));assertThrows(IllegalStateException.class,()->r.visitar(5));}
 @Test public void ubicacionesSonUnicasYReversibles(){boolean[] usado=new boolean[24];for(int z=0;z<6;z++)for(int s=0;s<4;s++){int sitio=Reconstruccion.sitio(z,s);assertFalse(usado[sitio]);usado[sitio]=true;assertEquals(z,Reconstruccion.zonaDeSitio(sitio));}}
 @Test public void decoracionEnHangarConservaPropiedad(){Inventario i=new Inventario();i.agregar("robot",1);i.zona(5);i.equipar("robot");assertEquals("robot",i.equipado(Articulo.Lugar.SUELO));i.zona(1);assertNull(i.equipado(Articulo.Lugar.SUELO));assertEquals(1,i.cantidad("robot"));}
}
