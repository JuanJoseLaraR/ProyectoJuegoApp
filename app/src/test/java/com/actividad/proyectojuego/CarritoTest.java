package com.actividad.proyectojuego;

// Pruebas que revisan carrito.
import org.junit.Test;
import static org.junit.Assert.*;

public class CarritoTest {
    @Test public void pagoCompletoYSegundoPagoNoCobra(){
        Partida p=new Partida(10000);p.carrito.agregar(p,"sandwich");p.carrito.agregar(p,"sandwich");p.carrito.agregar(p,"jabon");
        assertEquals(22,p.carrito.total());p.carrito.pagar(p);assertEquals(78,p.monedas);assertEquals(2,p.inventario.cantidad("sandwich"));assertEquals(1,p.inventario.cantidad("jabon"));
        assertThrows(IllegalStateException.class,()->p.carrito.pagar(p));assertEquals(78,p.monedas);
    }
    @Test public void saldoInsuficienteConservaPedidoSinEntregaParcial(){
        Partida p=new Partida(10000);p.carrito.agregar(p,"sandwich");p.carrito.agregar(p,"botiquin");p.monedas=20;
        assertThrows(IllegalStateException.class,()->p.carrito.pagar(p));assertEquals(20,p.monedas);assertEquals(0,p.inventario.cantidad("sandwich"));assertEquals(2,p.carrito.unidades());
    }
    @Test public void compraExternaLlenaInventarioYCheckoutEsAtomico(){
        Partida p=new Partida(10000);p.carrito.agregar(p,"sandwich");p.carrito.agregar(p,"jabon");p.inventario.agregar("jabon",99);
        assertThrows(IllegalStateException.class,()->p.carrito.pagar(p));assertEquals(100,p.monedas);assertEquals(0,p.inventario.cantidad("sandwich"));assertEquals(2,p.carrito.unidades());
    }
    @Test public void pedidoSeRestauraSinCompartirseEntrePartidas(){
        Partida a=new Partida(0),b=new Partida(0);a.carrito.agregar(a,"batido");a.carrito.agregar(a,"batido");
        Carrito recargado=new Carrito();recargado.restaurar(a.carrito.guardar());assertEquals(28,recargado.total());assertEquals(0,b.carrito.unidades());recargado.quitar("batido");assertEquals(1,recargado.unidades());assertEquals(2,a.carrito.unidades());
    }
    @Test public void limitaCantidadYNivelYRechazaDatosCorruptos(){
        Partida p=new Partida(0);p.inventario.agregar("sandwich",99);
        assertThrows(IllegalStateException.class,()->p.carrito.agregar(p,"sandwich"));assertThrows(IllegalStateException.class,()->p.carrito.agregar(p,"reactor"));
        p.carrito.restaurar("1;sandwich:999;inexistente:2;jabon:-3;batido:2;poster:3");assertEquals(2,p.carrito.unidades());
    }
    @Test public void banoSoloCobraUnaVezYBloqueaSuenoDuranteAnimacion(){
        Partida p=new Partida(10000);p.inventario.agregar("jabon",2);p.personaje.necesidades.higiene=20;p.personaje.necesidades.energia=50;
        Tienda.usar(p,"jabon",10000);assertEquals(1,p.inventario.cantidad("jabon"));assertEquals(45,p.personaje.necesidades.higiene,.001);assertEquals(47,p.personaje.necesidades.energia,.001);assertEquals(10000+SecuenciaBano.DURACION,p.banoHasta);
        assertThrows(IllegalStateException.class,()->Tienda.usar(p,"jabon",14000));assertThrows(IllegalStateException.class,()->p.dormir(14000));assertEquals(1,p.inventario.cantidad("jabon"));
    }
    @Test public void banoSinEnergiaNoConsume(){
        Partida p=new Partida(10000);p.inventario.agregar("jabon",1);p.personaje.necesidades.higiene=20;p.personaje.necesidades.energia=2;
        assertThrows(IllegalStateException.class,()->Tienda.usar(p,"jabon",10000));assertEquals(1,p.inventario.cantidad("jabon"));assertEquals(0,p.banoHasta);
    }
}
