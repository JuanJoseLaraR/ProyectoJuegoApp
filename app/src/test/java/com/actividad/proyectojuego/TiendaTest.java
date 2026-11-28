package com.actividad.proyectojuego;

// Pruebas que revisan tienda.

import org.junit.Test;
import static org.junit.Assert.*;

public class TiendaTest {
    private Partida nueva() { return new Partida(10000); }
    @Test public void catalogoIncluyeBebidasCuidadosYDecoraciones() {
        int alimentos=0,cuidados=0,decoraciones=0;
        for(Articulo a:Tienda.catalogo()) {
            if(a.tipo==Articulo.Tipo.ALIMENTO) alimentos++;
            if(a.tipo==Articulo.Tipo.CUIDADO) cuidados++;
            if(a.decoracion()) decoraciones++;
        }
        assertEquals(5,alimentos); assertEquals(2,cuidados); assertEquals(18,decoraciones);
    }
    @Test public void comprarDescuentaYAcumulaUnidades() {
        Partida p=nueva(); Tienda.comprar(p,"sandwich"); Tienda.comprar(p,"sandwich");
        assertEquals(84,p.monedas); assertEquals(2,p.inventario.cantidad("sandwich"));
    }
    @Test public void compraSinSaldoNoModificaNada() {
        Partida p=nueva(); p.monedas=7;
        assertThrows(IllegalStateException.class,()->Tienda.comprar(p,"sandwich"));
        assertEquals(7,p.monedas); assertEquals(0,p.inventario.cantidad("sandwich"));
    }
    @Test public void nivelBloqueaYDesbloqueaDecoraciones() {
        Partida p=nueva();
        assertThrows(IllegalStateException.class,()->Tienda.comprar(p,"microscopio"));
        assertEquals(100,p.monedas); p.experiencia=100; Tienda.comprar(p,"microscopio");
        assertEquals(50,p.monedas); assertEquals(1,p.inventario.cantidad("microscopio"));
    }
    @Test public void decoracionNoSeCompraDosVeces() {
        Partida p=nueva(); Tienda.comprar(p,"poster");
        assertThrows(IllegalStateException.class,()->Tienda.comprar(p,"poster"));
        assertEquals(75,p.monedas); assertEquals(1,p.inventario.cantidad("poster"));
    }
    @Test public void usarConsumeUnaUnidadSinVolverACobrar() {
        Partida p=nueva(); Tienda.comprar(p,"sandwich");
        p.personaje.necesidades.alimentacion=40; p.personaje.necesidades.felicidad=50;
        Tienda.usar(p,"sandwich",10000);
        assertEquals(62,p.personaje.necesidades.alimentacion,0.001);
        assertEquals(54,p.personaje.necesidades.felicidad,0.001);
        assertEquals(0,p.inventario.cantidad("sandwich")); assertEquals(92,p.monedas); assertEquals(5,p.experiencia);
        assertThrows(IllegalStateException.class,()->Tienda.usar(p,"sandwich",14000));
        assertEquals(5,p.experiencia);
    }
    @Test public void cuidadoInnecesarioNoConsumeNiDaExperiencia() {
        Partida p=nueva(); Tienda.comprar(p,"botiquin");
        assertThrows(IllegalStateException.class,()->Tienda.usar(p,"botiquin",10000));
        assertEquals(1,p.inventario.cantidad("botiquin")); assertEquals(0,p.experiencia);
    }
    @Test public void dormirYEsperaBloqueanElConsumo() {
        Partida p=nueva(); p.inventario.agregar("batido",2); p.descansoHasta=20000;
        assertThrows(IllegalStateException.class,()->Tienda.usar(p,"batido",10000));
        p.descansoHasta=0; p.personaje.necesidades.alimentacion=20;
        Tienda.usar(p,"batido",10000);
        assertThrows(IllegalStateException.class,()->Tienda.usar(p,"batido",11000));
        assertEquals(1,p.inventario.cantidad("batido"));
    }
    @Test public void tresEspaciosCambianYRetiranSinConsumir() {
        Partida p=nueva();
        for(String id:new String[]{"poster","pantalla","matraces","robot"}) p.inventario.agregar(id,1);
        p.inventario.equipar("poster"); p.inventario.equipar("matraces"); p.inventario.equipar("robot");
        assertEquals(3,p.inventario.decoraciones().size()); p.inventario.equipar("pantalla");
        assertEquals("pantalla",p.inventario.equipado(Articulo.Lugar.PARED));
        assertEquals(1,p.inventario.cantidad("poster")); assertEquals(1,p.inventario.cantidad("pantalla"));
        p.inventario.retirar(Articulo.Lugar.PARED); assertNull(p.inventario.equipado(Articulo.Lugar.PARED));
        assertEquals(1,p.inventario.cantidad("pantalla"));
    }
    @Test public void impideEquiparAlgoNoAdquiridoOConsumirDecoracion() {
        Partida p=nueva(); assertThrows(IllegalStateException.class,()->p.inventario.equipar("robot"));
        p.inventario.agregar("poster",1);
        assertThrows(IllegalStateException.class,()->p.inventario.consumir("poster"));
        assertEquals(1,p.inventario.cantidad("poster"));
    }
    @Test public void limiteInventarioNoDescuentaMonedas() {
        Partida p=nueva(); p.inventario.agregar("sandwich",99);
        assertThrows(IllegalStateException.class,()->Tienda.comprar(p,"sandwich"));
        assertEquals(100,p.monedas); assertEquals(99,p.inventario.cantidad("sandwich"));
    }
    @Test public void botonesDeCuidadoUsanInventario() {
        Partida p=nueva(); p.inventario.agregar("jabon",1); p.personaje.necesidades.higiene=20;
        p.actuar(3,10000); assertEquals(0,p.inventario.cantidad("jabon"));
        assertEquals(45,p.personaje.necesidades.higiene,0.001); assertEquals(5,p.experiencia); assertEquals(100,p.monedas);
    }
}
